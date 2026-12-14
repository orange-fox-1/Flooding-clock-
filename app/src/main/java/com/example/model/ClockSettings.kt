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

enum class DateDisplayMode {
    DAY_AND_DATE,
    DATE_ONLY,
    DAY_ONLY,
    HIDDEN
}

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

data class ShortcutApp(
    val packageName: String,
    val label: String,
    val activityName: String = ""
)

data class ClockSettings(
    val isClockEnabled: Boolean = false,
    val positionX: Int = -1,
    val positionY: Int = 180,
    val clockScale: Float = 1.0f,
    val clockPaddingScale: Float = 1.0f,
    val clockShape: ClockShape = ClockShape.ROUNDED,
    val customCornerRadiusDp: Int = 18,
    val clockLayoutMode: ClockLayoutMode = ClockLayoutMode.HORIZONTAL,
    val is24Hour: Boolean = true,
    val showSeconds: Boolean = false,
    val showAmPm: Boolean = true,
    val dateDisplayMode: DateDisplayMode = DateDisplayMode.DAY_AND_DATE,
    val showDivider: Boolean = true,
    val showExpandArrow: Boolean = true,
    val showBorder: Boolean = true,
    val borderWidthDp: Float = 1.0f,
    val showShadow: Boolean = true,
    val clockTextColorArgb: Long = 0xFFFFFFFFL,
    val clockBackgroundColorArgb: Long = 0xFF0F172A,
    val backgroundAlpha: Float = 0.84f,
    val transparentBackground: Boolean = false,
    val overallAlpha: Float = 1.0f,
    val shortcutsEnabled: Boolean = true,
    val shortcutIconShape: ShortcutIconShape = ShortcutIconShape.SQUIRCLE,
    val shortcutIconSizeDp: Int = 40,
    val tapClockTogglesShortcuts: Boolean = true,
    val autoCollapseShortcuts: Boolean = true,
    val autoStartOnBoot: Boolean = false,
    val snapToEdge: Boolean = false,
    val appThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val shortcuts: List<ShortcutApp> = emptyList()
) {
    val showDate: Boolean
        get() = dateDisplayMode != DateDisplayMode.HIDDEN
}
