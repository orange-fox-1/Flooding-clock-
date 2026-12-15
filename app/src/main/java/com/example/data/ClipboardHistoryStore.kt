package com.example.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

data class ClipboardEntry(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val timestampMs: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false
)

object ClipboardHistoryStore {

    private const val MAX_ITEMS = 25

    private val _entries = MutableStateFlow<List<ClipboardEntry>>(emptyList())
    val entries: StateFlow<List<ClipboardEntry>> = _entries.asStateFlow()

    private var registeredManager: ClipboardManager? = null
    private var clipListener: ClipboardManager.OnPrimaryClipChangedListener? = null

    fun startListening(context: Context) {
        val cm = context.applicationContext.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return
        if (clipListener != null && registeredManager === cm) {
            return
        }
        stopListening()
        val listener = ClipboardManager.OnPrimaryClipChangedListener {
            captureFromManager(cm, context.applicationContext)
        }
        cm.addPrimaryClipChangedListener(listener)
        registeredManager = cm
        clipListener = listener
        captureFromManager(cm, context.applicationContext)
    }

    fun stopListening() {
        val listener = clipListener
        val cm = registeredManager
        if (listener != null && cm != null) {
            runCatching { cm.removePrimaryClipChangedListener(listener) }
        }
        clipListener = null
        registeredManager = null
    }

    fun captureNow(context: Context): Boolean {
        val cm = context.applicationContext.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return false
        return captureFromManager(cm, context.applicationContext)
    }

    private fun captureFromManager(cm: ClipboardManager, appContext: Context): Boolean {
        val text = runCatching {
            val clip = cm.primaryClip ?: return@runCatching ""
            if (clip.itemCount == 0) return@runCatching ""
            clip.getItemAt(0).coerceToText(appContext)?.toString()?.trim().orEmpty()
        }.getOrDefault("")
        if (text.isBlank()) return false
        addClipText(text)
        return true
    }

    fun addClipText(rawText: String) {
        val clean = rawText.trim().take(2000)
        if (clean.isEmpty()) return

        val existing = _entries.value
        val matched = existing.firstOrNull { it.text == clean }
        val newEntry = ClipboardEntry(
            id = matched?.id ?: UUID.randomUUID().toString(),
            text = clean,
            timestampMs = System.currentTimeMillis(),
            isPinned = matched?.isPinned ?: false
        )
        val others = existing.filterNot { it.text == clean }
        val combined = listOf(newEntry) + others
        val pinned = combined.filter { it.isPinned }
        val unpinned = combined.filterNot { it.isPinned }.take((MAX_ITEMS - pinned.size).coerceAtLeast(0))
        _entries.value = (pinned + unpinned).take(MAX_ITEMS)
    }

    fun copyToClipboard(context: Context, text: String) {
        val cm = context.applicationContext.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return
        cm.setPrimaryClip(ClipData.newPlainText("ClipboardHistory", text))
        addClipText(text)
    }

    fun togglePin(id: String) {
        val updated = _entries.value.map {
            if (it.id == id) it.copy(isPinned = !it.isPinned) else it
        }
        val pinned = updated.filter { it.isPinned }
        val unpinned = updated.filterNot { it.isPinned }
        _entries.value = pinned + unpinned
    }

    fun remove(id: String) {
        _entries.value = _entries.value.filterNot { it.id == id }
    }

    fun clearUnpinned() {
        _entries.value = _entries.value.filter { it.isPinned }
    }
}
