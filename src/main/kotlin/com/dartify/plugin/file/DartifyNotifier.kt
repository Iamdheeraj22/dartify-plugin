package com.dartify.plugin.file

import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.notification.Notifications
import com.intellij.openapi.project.Project

/**
 * Handles notifications for the Dartify plugin.
 */
object DartifyNotifier {

    private const val NOTIFICATION_GROUP_ID = "Dartify Notifications"

    /**
     * Shows a success notification.
     */
    fun notifySuccess(project: Project, message: String, title: String = "Dartify") {
        showNotification(project, title, message, NotificationType.INFORMATION)
    }

    /**
     * Shows an error notification.
     */
    fun notifyError(project: Project, message: String, title: String = "Dartify Error") {
        showNotification(project, title, message, NotificationType.ERROR)
    }

    /**
     * Shows a warning notification.
     */
    fun notifyWarning(project: Project, message: String, title: String = "Dartify Warning") {
        showNotification(project, title, message, NotificationType.WARNING)
    }

    /**
     * Shows a notification with the specified type.
     */
    private fun showNotification(
        project: Project,
        title: String,
        content: String,
        type: NotificationType
    ) {
        val notification = NotificationGroupManager.getInstance()
            .getNotificationGroup(NOTIFICATION_GROUP_ID)
            .createNotification(title, content, type)

        Notifications.Bus.notify(notification, project)
    }

    /**
     * Shows a success notification for file creation.
     */
    fun notifyFileCreated(project: Project, fileName: String, directoryPath: String) {
        notifySuccess(
            project,
            "File '$fileName' created successfully in $directoryPath",
            "Dart Model Created"
        )
    }

    /**
     * Shows a success notification for file update.
     */
    fun notifyFileUpdated(project: Project, fileName: String) {
        notifySuccess(
            project,
            "File '$fileName' updated successfully",
            "Dart Model Updated"
        )
    }

    /**
     * Shows an error notification for file creation failure.
     */
    fun notifyFileCreationFailed(project: Project, fileName: String, reason: String) {
        notifyError(
            project,
            "Failed to create '$fileName': $reason",
            "File Creation Failed"
        )
    }
}
