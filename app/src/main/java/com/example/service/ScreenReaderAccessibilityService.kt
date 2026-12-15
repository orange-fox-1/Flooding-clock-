package com.example.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.lang.ref.WeakReference

class ScreenReaderAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instanceRef = WeakReference(this)
        _isConnected.value = true
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // On-demand screen text capture occurs when the user triggers Screen Translate
    }

    override fun onInterrupt() {
        // No-op
    }

    override fun onDestroy() {
        if (instanceRef?.get() === this) {
            instanceRef = null
        }
        _isConnected.value = false
        super.onDestroy()
    }

    fun captureVisibleTextSnippets(ownPackageName: String): List<String> {
        val collected = LinkedHashSet<String>()
        val targetRoots = mutableListOf<AccessibilityNodeInfo>()

        runCatching {
            windows?.forEach { window ->
                val isAppWindow = window.type == AccessibilityWindowInfo.TYPE_APPLICATION
                val root = window.root
                val pkg = root?.packageName?.toString()
                if (isAppWindow && root != null && pkg != ownPackageName) {
                    targetRoots.add(root)
                }
            }
        }

        if (targetRoots.isEmpty()) {
            rootInActiveWindow?.let { active ->
                if (active.packageName?.toString() != ownPackageName) {
                    targetRoots.add(active)
                }
            }
        }

        targetRoots.forEach { root ->
            collectNodeTexts(root, collected, depth = 0)
        }

        return collected.toList().take(36)
    }

    private fun collectNodeTexts(
        node: AccessibilityNodeInfo,
        out: MutableSet<String>,
        depth: Int
    ) {
        if (depth > 24 || out.size >= 40) return
        if (!node.isVisibleToUser) return

        val rawText = node.text?.toString()?.trim()
        val contentDesc = node.contentDescription?.toString()?.trim()

        val candidate = when {
            !rawText.isNullOrBlank() -> rawText
            !contentDesc.isNullOrBlank() && contentDesc.length in 3..240 -> contentDesc
            else -> null
        }

        if (candidate != null && candidate.length >= 2 && candidate.any { it.isLetterOrDigit() }) {
            out.add(candidate.replace(Regex("\\s+"), " ").take(450))
        }

        val count = node.childCount
        for (i in 0 until count) {
            val child = node.getChild(i) ?: continue
            collectNodeTexts(child, out, depth + 1)
        }
    }

    companion object {
        @Volatile
        private var instanceRef: WeakReference<ScreenReaderAccessibilityService>? = null

        private val _isConnected = MutableStateFlow(false)
        val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

        fun captureScreenTexts(ownPackageName: String): List<String> {
            return instanceRef?.get()?.captureVisibleTextSnippets(ownPackageName).orEmpty()
        }
    }
}
