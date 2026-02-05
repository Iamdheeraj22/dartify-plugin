package com.dartify.plugin.file

import com.intellij.openapi.application.WriteAction
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiDirectory
import com.intellij.psi.PsiFile
import java.io.IOException

/**
 * Result of file creation operation.
 */
sealed class FileCreationResult {
    data class Success(val file: VirtualFile) : FileCreationResult()
    data class Cancelled(val reason: String) : FileCreationResult()
    data class Error(val message: String, val exception: Exception? = null) : FileCreationResult()
}

/**
 * Handles creation of Dart files in the project.
 * Uses WriteCommandAction for safe file system operations.
 */
class DartFileCreator(private val project: Project) {

    /**
     * Creates a Dart file with the given content in the specified directory.
     *
     * @param directory Target directory for the file
     * @param fileName Name of the file (without .dart extension)
     * @param content Dart code content
     * @param openInEditor Whether to open the file in editor after creation
     * @return FileCreationResult indicating success or failure
     */
    fun createDartFile(
        directory: PsiDirectory,
        fileName: String,
        content: String,
        openInEditor: Boolean = true
    ): FileCreationResult {
        // Ensure .dart extension
        val fullFileName = if (fileName.endsWith(".dart")) fileName else "$fileName.dart"

        // Check if file already exists
        val existingFile = directory.findFile(fullFileName)
        if (existingFile != null) {
            val overwrite = confirmOverwrite(fullFileName)
            if (!overwrite) {
                return FileCreationResult.Cancelled("User cancelled overwrite")
            }
        }

        // Create or update file using WriteCommandAction
        return try {
            val createdFile = WriteCommandAction.runWriteCommandAction<VirtualFile>(project) {
                if (existingFile != null) {
                    // Overwrite existing file
                    updateFileContent(existingFile, content)
                    existingFile.virtualFile
                } else {
                    // Create new file
                    createNewFile(directory, fullFileName, content)
                }
            }

            // Open in editor if requested
            if (openInEditor && createdFile != null) {
                openFileInEditor(createdFile)
            }

            FileCreationResult.Success(createdFile)
        } catch (e: IOException) {
            FileCreationResult.Error("Failed to create file: ${e.message}", e)
        } catch (e: Exception) {
            FileCreationResult.Error("Unexpected error: ${e.message}", e)
        }
    }

    /**
     * Creates a new file with content.
     */
    private fun createNewFile(directory: PsiDirectory, fileName: String, content: String): VirtualFile {
        val file = directory.createFile(fileName)
        val virtualFile = file.virtualFile

        WriteAction.run<IOException> {
            virtualFile.setBinaryContent(content.toByteArray(Charsets.UTF_8))
        }

        return virtualFile
    }

    /**
     * Updates content of an existing file.
     */
    private fun updateFileContent(file: PsiFile, content: String) {
        val virtualFile = file.virtualFile
        WriteAction.run<IOException> {
            virtualFile.setBinaryContent(content.toByteArray(Charsets.UTF_8))
        }
    }

    /**
     * Shows confirmation dialog for file overwrite.
     */
    private fun confirmOverwrite(fileName: String): Boolean {
        val result = Messages.showYesNoDialog(
            project,
            "File '$fileName' already exists. Do you want to overwrite it?",
            "Confirm Overwrite",
            "Overwrite",
            "Cancel",
            Messages.getQuestionIcon()
        )
        return result == Messages.YES
    }

    /**
     * Opens the file in the editor.
     */
    private fun openFileInEditor(file: VirtualFile) {
        FileEditorManager.getInstance(project).openFile(file, true)
    }

    /**
     * Validates file name for Dart files.
     */
    fun isValidDartFileName(fileName: String): Boolean {
        val nameWithoutExtension = fileName.removeSuffix(".dart")

        // Must not be empty
        if (nameWithoutExtension.isEmpty()) return false

        // Must start with letter or underscore
        if (!nameWithoutExtension.first().isLetter() && nameWithoutExtension.first() != '_') {
            return false
        }

        // Must contain only letters, digits, underscores
        return nameWithoutExtension.all { it.isLetterOrDigit() || it == '_' }
    }

    /**
     * Converts PascalCase to snake_case for Dart file names.
     */
    fun toSnakeCase(className: String): String {
        return className
            .replace(Regex("([A-Z])"), "_$1")
            .lowercase()
            .removePrefix("_")
    }
}
