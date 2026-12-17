package com.example.service

import android.app.Notification
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.data.CapturedMessage
import com.example.data.MessageNotificationStore

class MessageNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        runCatching {
            activeNotifications
                ?.sortedBy { it.postTime }
                ?.forEach { sbn -> processNotification(sbn) }
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn?.let { processNotification(it) }
    }

    private fun processNotification(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName) return
        if (MessageNotificationStore.isBlockedFor(sbn.packageName)) return
        val notification = sbn.notification ?: return

        // Skip ongoing background service or progress notifications
        if ((notification.flags and Notification.FLAG_ONGOING_EVENT) != 0) return
        if (notification.category == Notification.CATEGORY_PROGRESS ||
            notification.category == Notification.CATEGORY_SERVICE ||
            notification.category == Notification.CATEGORY_TRANSPORT
        ) {
            return
        }

        val extras = notification.extras ?: return
        val isGroupSummary = (notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0

        val conversationTitle = extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)?.toString()?.trim()
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim()
        val regularText = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim()

        val messagingLines = extractMessagingLines(extras)
        val sender = when {
            !conversationTitle.isNullOrBlank() && title.isNotBlank() && conversationTitle != title ->
                "$conversationTitle • $title"
            title.isNotBlank() -> title
            !conversationTitle.isNullOrBlank() -> conversationTitle
            else -> resolveAppLabel(sbn.packageName)
        }

        val body = when {
            messagingLines.isNotBlank() -> messagingLines
            !bigText.isNullOrBlank() -> bigText
            !regularText.isNullOrBlank() -> regularText
            else -> ""
        }

        if (body.isBlank()) return
        if (isGroupSummary && messagingLines.isBlank() && bigText.isNullOrBlank()) return

        MessageNotificationStore.addOrUpdate(
            CapturedMessage(
                notificationKey = sbn.key,
                appName = resolveAppLabel(sbn.packageName),
                packageName = sbn.packageName,
                sender = sender,
                body = body,
                timestampMs = sbn.postTime
            )
        )
    }

    private fun extractMessagingLines(extras: Bundle): String {
        val rawMessages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            extras.getParcelableArray(Notification.EXTRA_MESSAGES, Bundle::class.java)
        } else {
            @Suppress("DEPRECATION")
            extras.getParcelableArray(Notification.EXTRA_MESSAGES)
                ?.mapNotNull { it as? Bundle }
                ?.toTypedArray()
        }
        if (rawMessages.isNullOrEmpty()) return ""
        return rawMessages.takeLast(3).mapNotNull { bundle ->
            val msgText = bundle.getCharSequence("text")?.toString()?.trim().orEmpty()
            val msgSender = bundle.getCharSequence("sender")?.toString()?.trim().orEmpty()
            when {
                msgText.isBlank() -> null
                msgSender.isNotBlank() -> "$msgSender: $msgText"
                else -> msgText
            }
        }.joinToString("\n")
    }

    private fun resolveAppLabel(pkg: String): String {
        return runCatching {
            val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                packageManager.getApplicationInfo(pkg, 0)
            }
            packageManager.getApplicationLabel(appInfo).toString()
        }.getOrElse { pkg.substringAfterLast('.') }
    }
}
