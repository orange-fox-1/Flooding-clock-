package com.example

import com.example.model.ClockFontStyle
import com.example.model.ClockSettings
import com.example.model.ClockShape
import com.example.model.ClockVisualTheme
import com.example.model.CrosshairStyle
import com.example.model.FloatingWidgetMode
import com.example.model.FreeformWindowSize
import com.example.data.CapturedMessage
import com.example.data.MessageNotificationStore
import com.example.data.SettingsRepository
import com.example.model.MiniAppType
import com.example.model.QuickControlAction
import com.example.model.UserCustomTheme
import com.example.util.PrayerTimeCalculator
import com.example.util.PrayerType
import com.example.util.formatNetSpeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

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
    fun settings_freeformAndNewFeatureDefaults_areValid() {
        val defaults = ClockSettings()
        assertTrue(defaults.launchInFreeformMode)
        assertEquals(FreeformWindowSize.MEDIUM, defaults.freeformWindowSize)
        assertEquals(25, defaults.focusTimerMinutes)
        assertFalse(defaults.ghostModeEnabled)
        assertFalse(defaults.hourlyChimeEnabled)
        assertFalse(defaults.pulseColonEnabled)
        assertFalse(defaults.showFps)
        assertFalse(defaults.showNetSpeed)
        assertTrue(defaults.dynamicIslandEnabled)
        assertFalse(defaults.crosshairEnabled)
        assertEquals(CrosshairStyle.CIRCLE_CROSS, defaults.crosshairStyle)
        assertFalse(defaults.prayerReminderEnabled)
        assertEquals(20, defaults.prayerLeadMinutes)
        assertFalse(defaults.prayerAlwaysShowNext)
        assertTrue(defaults.hapticFeedbackEnabled)
        assertFalse(defaults.autoHideInLandscape)
        assertEquals(33, defaults.miniCounterTarget)
        assertFalse(defaults.gradientEnabled)
        assertFalse(defaults.glowEnabled)
        assertTrue(defaults.showBluetoothBadge)
        assertFalse(defaults.messageDndEnabled)
        assertTrue(defaults.blockedMessagePackages.isEmpty())
        assertEquals(15, MiniAppType.entries.size)
        assertTrue(MiniAppType.entries.contains(MiniAppType.FREEFORM_APPS))
        assertTrue(MiniAppType.entries.contains(MiniAppType.WHATSAPP))
        assertTrue(MiniAppType.entries.contains(MiniAppType.TIKTOK))
        assertTrue(MiniAppType.entries.contains(MiniAppType.MUSIC_PLAYER))
        assertTrue(MiniAppType.entries.contains(MiniAppType.PDF_READER))
        assertTrue(MiniAppType.entries.contains(MiniAppType.GOOGLE_TRANSLATE))
        assertTrue(MiniAppType.entries.contains(MiniAppType.MESSAGE_READER))
        assertTrue(MiniAppType.entries.contains(MiniAppType.FPS_METER))
        assertTrue(MiniAppType.entries.contains(MiniAppType.CROSSHAIR))
        assertTrue(MiniAppType.entries.contains(MiniAppType.CLIPBOARD))
        assertEquals(5, CrosshairStyle.entries.size)
        assertEquals(3, FloatingWidgetMode.entries.size)
        assertEquals(9, ClockVisualTheme.entries.size)
    }

    @Test
    fun prayerCalculator_cairoDailyPrayers_areStrictlyOrderedAndValid() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Africa/Cairo")).apply {
            set(2026, Calendar.MARCH, 15, 11, 45, 0)
        }
        val prayers = PrayerTimeCalculator.computeDailyPrayers(
            date = cal,
            latitude = 30.0444,
            longitude = 31.2357,
            methodIndex = 0,
            is24Hour = true
        )
        assertEquals(5, prayers.size)
        assertEquals(PrayerType.FAJR, prayers[0].type)
        assertEquals(PrayerType.DHUHR, prayers[1].type)
        assertEquals(PrayerType.ASR, prayers[2].type)
        assertEquals(PrayerType.MAGHRIB, prayers[3].type)
        assertEquals(PrayerType.ISHA, prayers[4].type)

        for (i in 0 until prayers.lastIndex) {
            assertTrue(prayers[i].minutesSinceMidnight < prayers[i + 1].minutesSinceMidnight)
        }

        val next = PrayerTimeCalculator.findNextPrayer(
            now = cal,
            latitude = 30.0444,
            longitude = 31.2357,
            methodIndex = 0,
            is24Hour = true
        )
        assertEquals(PrayerType.DHUHR, next.type)
        assertTrue(next.remainingMinutes in 1..120)
    }

    @Test
    fun netSpeedFormatting_scalesCleanly() {
        assertEquals("512B/s", formatNetSpeed(512L))
        assertEquals("2.0K/s", formatNetSpeed(2048L))
        assertEquals("1.5M/s", formatNetSpeed(1_572_864L))
    }

    @Test
    fun quickControls_defaultsAndSerialization_preserveOrderAndEmptyState() {
        val defaults = ClockSettings().quickControls
        assertEquals(QuickControlAction.defaultControls, defaults)
        assertTrue(defaults.isNotEmpty())
        assertEquals(21, QuickControlAction.entries.size)

        // null key returns defaults; explicit empty string returns emptyList
        assertEquals(QuickControlAction.defaultControls, SettingsRepository.decodeQuickControls(null))
        assertTrue(SettingsRepository.decodeQuickControls("").isEmpty())

        val custom = listOf(
            QuickControlAction.PRAYER,
            QuickControlAction.MEDIA_PLAY_PAUSE,
            QuickControlAction.MESSAGE_DND,
            QuickControlAction.LOCK
        )
        val encoded = SettingsRepository.encodeQuickControls(custom + QuickControlAction.PRAYER)
        assertEquals(custom, SettingsRepository.decodeQuickControls(encoded))
    }

    @Test
    fun messageStore_dndAndBlockedPackages_filterIncomingMessages() {
        MessageNotificationStore.clearAll()
        MessageNotificationStore.syncDndAndBlocks(dnd = false, blocked = emptySet())

        MessageNotificationStore.addOrUpdate(
            CapturedMessage("1", "key1", "WhatsApp", "com.whatsapp", "Ali", "Hello", 100L)
        )
        MessageNotificationStore.addOrUpdate(
            CapturedMessage("1b", "key1b", "Telegram", "com.telegram", "Omar", "Hi", 150L)
        )
        assertEquals(2, MessageNotificationStore.messages.value.size)

        MessageNotificationStore.syncDndAndBlocks(dnd = false, blocked = setOf("com.whatsapp"))
        assertTrue(MessageNotificationStore.isBlockedFor("com.whatsapp"))
        MessageNotificationStore.addOrUpdate(
            CapturedMessage("2", "key2", "WhatsApp", "com.whatsapp", "Ali", "Blocked", 200L)
        )
        assertEquals(1, MessageNotificationStore.messages.value.size)

        MessageNotificationStore.syncDndAndBlocks(dnd = true, blocked = emptySet())
        assertTrue(MessageNotificationStore.isBlockedFor("com.telegram"))
        MessageNotificationStore.addOrUpdate(
            CapturedMessage("3", "key3", "Telegram", "com.telegram", "Sara", "Silenced", 300L)
        )
        assertEquals(1, MessageNotificationStore.messages.value.size)

        MessageNotificationStore.syncDndAndBlocks(dnd = false, blocked = emptySet())
        MessageNotificationStore.clearAll()
    }

    @Test
    fun customMiniApps_serialization_handlesEscapesAndDuplicates() {
        assertTrue(ClockSettings().customMiniApps.isEmpty())
        val items = listOf(
            com.example.model.ShortcutApp("com.example.one", "App | One", "Main"),
            com.example.model.ShortcutApp("com.example.two", "App \\ Two", "")
        )
        val encoded = SettingsRepository.encodeCustomMiniApps(items + items.first())
        val decoded = SettingsRepository.decodeCustomMiniApps(encoded)
        assertEquals(items, decoded)
    }
}
