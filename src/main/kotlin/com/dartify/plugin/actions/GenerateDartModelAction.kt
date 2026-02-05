package com.dartify.plugin.actions

import com.dartify.plugin.file.DartFileCreator
import com.dartify.plugin.file.DartifyNotifier
import com.dartify.plugin.file.DirectoryChooser
import com.dartify.plugin.file.FileCreationResult
import com.dartify.plugin.generator.DartCodeGenerator
import com.dartify.plugin.parser.JsonToDartParser
import com.dartify.plugin.parser.ParseResult
import com.dartify.plugin.ui.GenerateDartModelDialog
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.ide.CopyPasteManager
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import java.awt.datatransfer.StringSelection

/**
 * Main action for generating Dart model classes from JSON.
 *
 * Flow:
 * 1. Menu action → Show dialog
 * 2. Dialog → Validate JSON input
 * 3. Parse JSON → Generate Dart code
 * 4. Copy to clipboard (always)
 * 5. Optionally save to file with directory selection
 *
 * Uses background tasks to avoid blocking UI thread.
 */
class GenerateDartModelAction : AnAction() {

    override fun getActionUpdateThread(): ActionUpdateThread {
        return ActionUpdateThread.EDT
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return

        // Step 1: Show dialog on EDT (required for UI)
        val dialog = GenerateDartModelDialog(project)
        if (!dialog.showAndGet()) {
            return // User cancelled
        }

        // Step 2-4: Process in background to avoid blocking UI
        processJsonAndGenerate(project, dialog.jsonInput, dialog.modelName, dialog.nullSafety)
    }

    /**
     * Processes JSON and generates Dart code in background task.
     */
    private fun processJsonAndGenerate(
        project: Project,
        jsonInput: String,
        modelName: String,
        nullSafety: Boolean
    ) {
        ProgressManager.getInstance().run(object : Task.Backgroundable(project, "Generating Dart model", false) {
            private var dartCode: String? = null
            private var errorMessage: String? = null

            override fun run(indicator: ProgressIndicator) {
                indicator.text = "Parsing JSON..."

                // Step 2: Parse JSON (CPU-bound, run in background)
                // Pass nullSafety flag to parser to treat all fields as nullable when enabled
                val parser = JsonToDartParser()
                when (val parseResult = parser.parse(jsonInput, modelName, treatAllAsNullable = nullSafety)) {
                    is ParseResult.Success -> {
                        indicator.text = "Generating Dart code..."
                        indicator.fraction = 0.5

                        // Step 3: Generate Dart code (CPU-bound, run in background)
                        val dartClass = parseResult.value
                        val generator = DartCodeGenerator(enableNullSafety = nullSafety)
                        dartCode = generator.generate(dartClass)
                    }

                    is ParseResult.Failure -> {
                        errorMessage = parseResult.toString()
                    }
                }

                indicator.fraction = 1.0
            }

            override fun onSuccess() {
                // Step 4: Handle results on EDT
                if (errorMessage != null) {
                    showParseError(project, errorMessage!!)
                } else if (dartCode != null) {
                    handleGeneratedCode(project, modelName, dartCode!!)
                }
            }

            override fun onThrowable(error: Throwable) {
                // Handle unexpected errors
                ApplicationManager.getApplication().invokeLater {
                    Messages.showErrorDialog(
                        project,
                        "Unexpected error: ${error.message}",
                        "Dartify - Error"
                    )
                }
            }
        })
    }

    /**
     * Shows parse error dialog on EDT.
     */
    private fun showParseError(project: Project, errorMessage: String) {
        Messages.showErrorDialog(
            project,
            errorMessage,
            "Dartify - Parse Error"
        )
    }

    /**
     * Handles generated code: clipboard + optional file save.
     */
    private fun handleGeneratedCode(project: Project, className: String, dartCode: String) {
        // Step 4a: Copy to clipboard (always)
        val selection = StringSelection(dartCode)
        CopyPasteManager.getInstance().setContents(selection)

        // Step 4b: Ask if user wants to save to file
        val createFile = Messages.showYesNoDialog(
            project,
            "Dart code has been copied to clipboard.\n\nWould you like to save it as a file?",
            "Save as File?",
            "Save to File",
            "Clipboard Only",
            Messages.getQuestionIcon()
        )

        if (createFile == Messages.YES) {
            // Step 5: Save to file with directory selection
            saveToFile(project, className, dartCode)
        } else {
            // Show success notification
            DartifyNotifier.notifySuccess(
                project,
                "Dart code copied to clipboard successfully"
            )
        }
    }

    /**
     * Saves the generated Dart code to a file.
     * Runs file operations on EDT as required by IntelliJ Platform.
     */
    private fun saveToFile(project: Project, className: String, dartCode: String) {
        // Step 5a: Choose directory (must be on EDT for UI)
        val directoryChooser = DirectoryChooser(project)
        val defaultDir = directoryChooser.findDefaultDartDirectory()
        val targetDirectory = directoryChooser.chooseDirectory(
            title = "Choose Directory for $className.dart",
            initialDirectory = defaultDir
        )

        if (targetDirectory == null) {
            // User cancelled directory selection
            DartifyNotifier.notifyWarning(
                project,
                "File creation cancelled. Code is still in clipboard.",
                "Cancelled"
            )
            return
        }

        // Step 5b: Create file (uses WriteCommandAction internally)
        val fileCreator = DartFileCreator(project)
        val fileName = fileCreator.toSnakeCase(className)

        when (val result = fileCreator.createDartFile(targetDirectory, fileName, dartCode, openInEditor = true)) {
            is FileCreationResult.Success -> {
                val directoryPath = targetDirectory.virtualFile.path
                DartifyNotifier.notifyFileCreated(project, "$fileName.dart", directoryPath)
            }

            is FileCreationResult.Cancelled -> {
                DartifyNotifier.notifyWarning(
                    project,
                    result.reason + " Code is still in clipboard.",
                    "Cancelled"
                )
            }

            is FileCreationResult.Error -> {
                DartifyNotifier.notifyFileCreationFailed(
                    project,
                    "$fileName.dart",
                    result.message
                )
            }
        }
    }

    override fun update(e: AnActionEvent) {
        // Enable action only when project is available
        e.presentation.isEnabledAndVisible = e.project != null
    }
}
