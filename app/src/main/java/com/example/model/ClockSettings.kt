package com.example.model

enum class ShortcutIconShape {
    SQUIRCLE,
    CIRCLE,
    ROUNDED,
    PILL
}

enum class ClockShape {
    PILL,
    SQUIRCLE,
    ROUNDED,
    CIRCLE,
    SHARP,
    CUT
}

enum class ClockLayoutMode {
    HORIZONTAL,
    STACKED
}

enum class ClockFontStyle {
    MONO,
    DISPLAY,
    OUTFIT,
    CONDENSED,
    CYBER,
    ROUNDED_SANS
}

enum class ClockFontWeight {
    BOLD,
    MEDIUM,
    LIGHT
}

enum class ClockVisualTheme {
    HYPER_OS,
    DYNAMIC_ISLAND,
    NOTHING_DOT,
    ONE_UI_FROST,
    RETRO_CASIO,
    PIXEL_PASTEL,
    CYBER_NEON,
    BLACK_GLASS,
    CUSTOM
}

enum class DateDisplayMode {
    DAY_AND_DATE,
    DATE_ONLY,
    SHORT_NUMERIC,
    DAY_ONLY,
    HIDDEN
}

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class FreeformWindowSize {
    SMALL,
    MEDIUM,
    LARGE
}

enum class FloatingWidgetMode {
    CLOCK,
    STOPWATCH,
    FOCUS_TIMER
}

enum class CrosshairStyle {
    DOT,
    CROSS,
    CIRCLE_CROSS,
    T_CROSS,
    DIAMOND
}

enum class QuickControlAction {
    SIZE_DOWN,
    SIZE_UP,
    SHAPE,
    FONT,
    GLASS,
    GLOW,
    OPACITY,
    GHOST,
    SECONDS,
    MINI_APP,
    STOPWATCH,
    FOCUS,
    FREEFORM,
    FPS,
    NET_SPEED,
    CROSSHAIR,
    PRAYER,
    MEDIA_PLAY_PAUSE,
    MESSAGE_DND,
    LOCK,
    HIDE;

    companion object {
        val defaultControls: List<QuickControlAction> = listOf(
            SIZE_DOWN,
            SIZE_UP,
            MINI_APP,
            FREEFORM,
            SECONDS,
            FPS,
            LOCK,
            HIDE
        )
    }
}

enum class MiniAppType {
    FREEFORM_APPS,
    WHATSAPP,
    TIKTOK,
    MUSIC_PLAYER,
    PDF_READER,
    CALCULATOR,
    STICKY_NOTE,
    MINI_BROWSER,
    UNIT_CONVERTER,
    CHECKLIST,
    GOOGLE_TRANSLATE,
    MESSAGE_READER,
    FPS_METER,
    CROSSHAIR,
    CLIPBOARD
}

data class MiniTaskItem(
    val id: String,
    val text: String,
    val done: Boolean = false
)

data class UserCustomTheme(
    val id: String,
    val name: String,
    val clockShape: ClockShape = ClockShape.SQUIRCLE,
    val customCornerRadiusDp: Int = 18,
    val clockLayoutMode: ClockLayoutMode = ClockLayoutMode.HORIZONTAL,
    val clockFontStyle: ClockFontStyle = ClockFontStyle.OUTFIT,
    val clockFontWeight: ClockFontWeight = ClockFontWeight.BOLD,
    val clockScale: Float = 0.95f,
    val clockPaddingScale: Float = 0.80f,
    val compactMode: Boolean = false,
    val clockTextColorArgb: Long = 0xFFFFFFFFL,
    val clockBackgroundColorArgb: Long = 0xFF0F172AL,
    val gradientEnabled: Boolean = false,
    val clockGradientColorArgb: Long = 0xFF1E3A8AL,
    val glowEnabled: Boolean = false,
    val badgeEmoji: String = "",
    val customBorderColorArgb: Long = 0xFF38BDF8L,
    val useCustomBorderColor: Boolean = false,
    val accentDotColorArgb: Long = 0xFF38BDF8L,
    val showAccentDot: Boolean = false,
    val backgroundAlpha: Float = 0.88f,
    val transparentBackground: Boolean = false,
    val showBorder: Boolean = true,
    val borderWidthDp: Float = 1.2f,
    val showShadow: Boolean = true,
    val showDivider: Boolean = true,
    val showSeconds: Boolean = false,
    val showBattery: Boolean = true,
    val dateDisplayMode: DateDisplayMode = DateDisplayMode.DAY_AND_DATE
)

data class ShortcutApp(
    val packageName: String,
    val label: String,
    val activityName: String = ""
)

data class BatteryStatus(
    val levelPercent: Int = 100,
    val isCharging: Boolean = false
)

data class ClockSettings(
    val isClockEnabled: Boolean = false,
    val isPositionLocked: Boolean = false,
    val positionX: Int = -1,
    val positionY: Int = 180,
    val clockScale: Float = 1.0f,
    val clockPaddingScale: Float = 0.85f,
    val compactMode: Boolean = false,
    val clockVisualTheme: ClockVisualTheme = ClockVisualTheme.HYPER_OS,
    val activeCustomThemeId: String? = null,
    val customThemes: List<UserCustomTheme> = emptyList(),
    val clockShape: ClockShape = ClockShape.SQUIRCLE,
    val customCornerRadiusDp: Int = 18,
    val clockLayoutMode: ClockLayoutMode = ClockLayoutMode.HORIZONTAL,
    val clockFontStyle: ClockFontStyle = ClockFontStyle.OUTFIT,
    val clockFontWeight: ClockFontWeight = ClockFontWeight.BOLD,
    val is24Hour: Boolean = true,
    val showSeconds: Boolean = false,
    val pulseColonEnabled: Boolean = false,
    val showAmPm: Boolean = true,
    val dateDisplayMode: DateDisplayMode = DateDisplayMode.DAY_AND_DATE,
    val showBattery: Boolean = true,
    val showFps: Boolean = false,
    val showNetSpeed: Boolean = false,
    val showBluetoothBadge: Boolean = true,
    val dynamicIslandEnabled: Boolean = true,
    val dynamicIslandTargetLang: String = "ar",
    val messageDndEnabled: Boolean = false,
    val blockedMessagePackages: Set<String> = emptySet(),
    val showDivider: Boolean = true,
    val showExpandArrow: Boolean = true,
    val showBorder: Boolean = true,
    val borderWidthDp: Float = 1.0f,
    val showShadow: Boolean = true,
    val clockTextColorArgb: Long = 0xFFFFFFFFL,
    val clockBackgroundColorArgb: Long = 0xFF0F172AL,
    val gradientEnabled: Boolean = false,
    val clockGradientColorArgb: Long = 0xFF1E3A8AL,
    val glowEnabled: Boolean = false,
    val badgeEmoji: String = "",
    val customBorderColorArgb: Long = 0xFF38BDF8L,
    val useCustomBorderColor: Boolean = false,
    val accentDotColorArgb: Long = 0xFF38BDF8L,
    val showAccentDot: Boolean = false,
    val backgroundAlpha: Float = 0.84f,
    val transparentBackground: Boolean = false,
    val overallAlpha: Float = 1.0f,
    val ghostModeEnabled: Boolean = false,
    val hourlyChimeEnabled: Boolean = false,
    val hapticFeedbackEnabled: Boolean = true,
    val autoHideInLandscape: Boolean = false,
    val quickNoteText: String = "",
    val miniCounterValue: Int = 0,
    val miniCounterTarget: Int = 33,
    val miniTasks: List<MiniTaskItem> = emptyList(),
    val shortcutsEnabled: Boolean = true,
    val launchInFreeformMode: Boolean = true,
    val freeformWindowSize: FreeformWindowSize = FreeformWindowSize.MEDIUM,
    val focusTimerMinutes: Int = 25,
    val shortcutIconShape: ShortcutIconShape = ShortcutIconShape.SQUIRCLE,
    val shortcutIconSizeDp: Int = 38,
    val tapClockTogglesShortcuts: Boolean = true,
    val autoCollapseShortcuts: Boolean = true,
    val autoStartOnBoot: Boolean = false,
    val snapToEdge: Boolean = false,
    val appThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val shortcuts: List<ShortcutApp> = emptyList(),
    val crosshairEnabled: Boolean = false,
    val crosshairStyle: CrosshairStyle = CrosshairStyle.CIRCLE_CROSS,
    val crosshairColorArgb: Long = 0xFF34D399L,
    val crosshairSizeDp: Int = 26,
    val crosshairStrokeDp: Float = 2.0f,
    val crosshairAlpha: Float = 0.90f,
    val prayerReminderEnabled: Boolean = false,
    val prayerLeadMinutes: Int = 20,
    val prayerAlwaysShowNext: Boolean = false,
    val prayerLatitude: Double = Double.NaN,
    val prayerLongitude: Double = Double.NaN,
    val prayerCityLabel: String = "",
    val prayerMethodIndex: Int = 0,
    val quickControls: List<QuickControlAction> = QuickControlAction.defaultControls,
    val customMiniApps: List<ShortcutApp> = emptyList()
) {
    val showDate: Boolean
        get() = dateDisplayMode != DateDisplayMode.HIDDEN
}
