package com.example

import com.example.model.ClockFontStyle
import com.example.model.ClockSettings
import com.example.model.ClockShape
import com.example.model.ClockVisualTheme
import com.example.model.FloatingWidgetMode
import com.example.model.FreeformWindowSize
import com.example.model.MiniAppType
import com.example.model.UserCustomTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun customTheme_defaultsAndFields_preserveValues() {
        val custom = UserCustomTheme(
            id = "custom_1",
            name = "Midnight Gold",
            clockShape = ClockShape.CUT,
            clockFontStyle = ClockFontStyle.CYBER,
            clockTextColorArgb = 0xFFFACC15L,
            clockBackgroundColorArgb = 0xFF0F172AL,
            gradientEnabled = true,
            clockGradientColorArgb = 0xFF1E3A8AL,
            glowEnabled = true,
            badgeEmoji = "⚡",
            customBorderColorArgb = 0xFFFACC15L,
            useCustomBorderColor = true,
            showAccentDot = true
        )
        assertEquals("Midnight Gold", custom.name)
        assertEquals(ClockShape.CUT, custom.clockShape)
        assertEquals(ClockFontStyle.CYBER, custom.clockFontStyle)
        assertTrue(custom.gradientEnabled)
        assertTrue(custom.glowEnabled)
        assertEquals("⚡", custom.badgeEmoji)
        assertTrue(custom.useCustomBorderColor)
        assertTrue(custom.showAccentDot)
    }

    @Test
    fun settings_freeformAndFocusDefaults_areValid() {
        val defaults = ClockSettings()
        assertTrue(defaults.launchInFreeformMode)
        assertEquals(FreeformWindowSize.MEDIUM, defaults.freeformWindowSize)
        assertEquals(25, defaults.focusTimerMinutes)
        assertFalse(defaults.ghostModeEnabled)
        assertFalse(defaults.hourlyChimeEnabled)
        assertFalse(defaults.pulseColonEnabled)
        assertTrue(defaults.hapticFeedbackEnabled)
        assertFalse(defaults.autoHideInLandscape)
        assertEquals(33, defaults.miniCounterTarget)
        assertFalse(defaults.gradientEnabled)
        assertFalse(defaults.glowEnabled)
        assertEquals(6, MiniAppType.entries.size)
        assertEquals(3, FloatingWidgetMode.entries.size)
        assertEquals(9, ClockVisualTheme.entries.size)
    }
}
