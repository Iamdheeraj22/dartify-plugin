package com.dartify.plugin.file

import com.intellij.openapi.fileChooser.FileChooserDescriptor
import com.intellij.openapi.fileChooser.FileChooserDialog
import com.intellij.openapi.fileChooser.FileChooserFactory
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.guessProjectDir
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiDirectory
import com.intellij.psi.PsiManager

/**
 * Handles directory selection for Dart file creation.
 */
class DirectoryChooser(private val project: Project) {

    /**
     * Shows a directory chooser dialog and returns the selected directory.
     *
     * @param title Dialog title
     * @param initialDirectory Initial directory to show (null for project root)
     * @return Selected PsiDirectory or null if cancelled
     */
    fun chooseDirectory(
        title: String = "Choose Target Directory",
        initialDirectory: VirtualFile? = null
    ): PsiDirectory? {
        val descriptor = FileChooserDescriptor(
            false, // chooseFiles
            true,  // chooseFolders
            false, // chooseJars
            false, // chooseJarsAsFiles
            false, // chooseJarContents
            false  // chooseMultiple
        ).withTitle(title)
            .withDescription("Select the directory where the Dart file will be created")
            .withShowHiddenFiles(false)

        val dialog: FileChooserDialog = FileChooserFactory.getInstance()
            .createFileChooser(descriptor, project, null)

        val toSelect = initialDirectory ?: getProjectBaseDir()
        val selectedFiles = dialog.choose(project, toSelect)

        return if (selectedFiles.isNotEmpty()) {
            PsiManager.getInstance(project).findDirectory(selectedFiles[0])
        } else {
            null
        }
    }

    /**
     * Gets the project base directory.
     */
    private fun getProjectBaseDir(): VirtualFile? {
        return project.guessProjectDir()
    }

    /**
     * Attempts to find a suitable default directory for Dart files.
     * Looks for common Flutter/Dart directory structures.
     */
    fun findDefaultDartDirectory(): VirtualFile? {
        val baseDir = getProjectBaseDir() ?: return null

        // Common Dart/Flutter directories in order of preference
        val commonPaths = listOf(
            "lib/models",
            "lib/model",
            "lib/data/models",
            "lib",
            "."
        )

        for (path in commonPaths) {
            val dir = baseDir.findFileByRelativePath(path)
            if (dir != null && dir.isDirectory) {
                return dir
            }
        }

        return baseDir
    }

    /**
     * Creates a directory if it doesn't exist.
     * Returns null if creation fails or user cancels.
     */
    fun ensureDirectoryExists(parent: VirtualFile, directoryName: String): VirtualFile? {
        val existing = parent.findChild(directoryName)
        if (existing != null && existing.isDirectory) {
            return existing
        }

        return try {
            parent.createChildDirectory(this, directoryName)
        } catch (_: Exception) {
            null
        }
    }
}
