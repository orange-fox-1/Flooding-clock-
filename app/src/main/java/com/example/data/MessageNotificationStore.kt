package com.example.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

data class CapturedMessage(
    val id: String = UUID.randomUUID().toString(),
    val notificationKey: String,
    val appName: String,
    val packageName: String,
    val sender: String,
    val body: String,
    val timestampMs: Long
)

object MessageNotificationStore {

    private const val MAX_MESSAGES = 45

    private val _messages = MutableStateFlow<List<CapturedMessage>>(emptyList())
    val messages: StateFlow<List<CapturedMessage>> = _messages.asStateFlow()

    private val _autoSpeakEnabled = MutableStateFlow(false)
    val autoSpeakEnabled: StateFlow<Boolean> = _autoSpeakEnabled.asStateFlow()

    private val _pendingTranslateText = MutableStateFlow<String?>(null)
    val pendingTranslateText: StateFlow<String?> = _pendingTranslateText.asStateFlow()

    private val _dndEnabled = MutableStateFlow(false)
    val dndEnabled: StateFlow<Boolean> = _dndEnabled.asStateFlow()

    private val _blockedPackages = MutableStateFlow<Set<String>>(emptySet())
    val blockedPackages: StateFlow<Set<String>> = _blockedPackages.asStateFlow()

    fun syncDndAndBlocks(dnd: Boolean, blocked: Set<String>) {
        _dndEnabled.value = dnd
        _blockedPackages.value = blocked
        if (blocked.isNotEmpty()) {
            _messages.value = _messages.value.filterNot { it.packageName in blocked }
        }
    }

    fun isBlockedFor(packageName: String): Boolean {
        return _dndEnabled.value || packageName in _blockedPackages.value
    }

    fun addOrUpdate(message: CapturedMessage) {
        if (isBlockedFor(message.packageName)) return
        val current = _messages.value
        val duplicate = current.firstOrNull()?.let { latest ->
            latest.notificationKey == message.notificationKey &&
                latest.sender == message.sender &&
                latest.body == message.body
        } == true
        if (duplicate) return

        val filtered = current.filterNot {
            it.notificationKey == message.notificationKey && it.body == message.body
        }
        _messages.value = (listOf(message) + filtered).take(MAX_MESSAGES)
    }

    fun removeById(id: String) {
        _messages.value = _messages.value.filterNot { it.id == id }
    }

    fun removeByPackage(packageName: String) {
        _messages.value = _messages.value.filterNot { it.packageName == packageName }
    }

    fun clearAll() {
        _messages.value = emptyList()
    }

    fun setAutoSpeak(enabled: Boolean) {
        _autoSpeakEnabled.value = enabled
    }

    fun queueTextForTranslation(text: String) {
        _pendingTranslateText.value = text.trim().take(1500)
    }

    fun consumePendingTranslation(): String? {
        val value = _pendingTranslateText.value
        _pendingTranslateText.value = null
        return value
    }
}
