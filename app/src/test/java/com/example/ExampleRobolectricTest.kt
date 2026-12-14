package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.SettingsRepository
import com.example.model.ShortcutApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Floating Clock", appName)
    }

    @Test
    fun `shortcut serialization round trip preserves order and fields`() {
        val original = listOf(
            ShortcutApp("com.android.chrome", "Chrome", "com.google.android.apps.chrome.Main"),
            ShortcutApp("com.whatsapp", "WhatsApp", "")
        )
        val json = SettingsRepository.encodeShortcuts(original)
        val decoded = SettingsRepository.decodeShortcuts(json)
        assertEquals(original, decoded)
    }

    @Test
    fun `invalid shortcut json returns empty list safely`() {
        val decoded = SettingsRepository.decodeShortcuts("{not-valid-json")
        assertTrue(decoded.isEmpty())
    }
}
