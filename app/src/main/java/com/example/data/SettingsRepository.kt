package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppThemeMode
import com.example.model.ClockFontStyle
import com.example.model.ClockFontWeight
import com.example.model.ClockLayoutMode
import com.example.model.ClockSettings
import com.example.model.ClockShape
import com.example.model.ClockVisualTheme
import com.example.model.CrosshairStyle
import com.example.model.DateDisplayMode
import com.example.model.FreeformWindowSize
import com.example.model.MiniTaskItem
import com.example.model.QuickControlAction
import com.example.model.ShortcutApp
import com.example.model.ShortcutIconShape
import com.example.model.UserCustomTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private val Context.floatingClockDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "floating_clock_preferences"
)

class SettingsRepository private constructor(private val context: Context) {

    private object Keys {
        val IS_CLOCK_ENABLED = booleanPreferencesKey("is_clock_enabled")
        val IS_POSITION_LOCKED = booleanPreferencesKey("is_position_locked")
        val POSITION_X = intPreferencesKey("position_x")
        val POSITION_Y = intPreferencesKey("position_y")
        val CLOCK_SCALE = floatPreferencesKey("clock_scale")
        val CLOCK_PADDING_SCALE = floatPreferencesKey("clock_padding_scale")
        val COMPACT_MODE = booleanPreferencesKey("compact_mode")
        val CLOCK_VISUAL_THEME = stringPreferencesKey("clock_visual_theme")
        val ACTIVE_CUSTOM_THEME_ID = stringPreferencesKey("active_custom_theme_id")
        val CUSTOM_THEMES_JSON = stringPreferencesKey("custom_themes_json")
        val CLOCK_SHAPE = stringPreferencesKey("clock_shape")
        val CUSTOM_CORNER_RADIUS_DP = intPreferencesKey("custom_corner_radius_dp")
        val CLOCK_LAYOUT_MODE = stringPreferencesKey("clock_layout_mode")
        val CLOCK_FONT_STYLE = stringPreferencesKey("clock_font_style")
        val CLOCK_FONT_WEIGHT = stringPreferencesKey("clock_font_weight")
        val IS_24_HOUR = booleanPreferencesKey("is_24_hour")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val SHOW_AM_PM = booleanPreferencesKey("show_am_pm")
        val DATE_DISPLAY_MODE = stringPreferencesKey("date_display_mode")
        val SHOW_DATE_LEGACY = booleanPreferencesKey("show_date")
        val SHOW_BATTERY = booleanPreferencesKey("show_battery")
        val SHOW_FPS = booleanPreferencesKey("show_fps")
        val SHOW_DIVIDER = booleanPreferencesKey("show_divider")
        val SHOW_EXPAND_ARROW = booleanPreferencesKey("show_expand_arrow")
        val SHOW_BORDER = booleanPreferencesKey("show_border")
        val BORDER_WIDTH_DP = floatPreferencesKey("border_width_dp")
        val SHOW_SHADOW = booleanPreferencesKey("show_shadow")
        val CLOCK_TEXT_COLOR = longPreferencesKey("clock_text_color")
        val CLOCK_BG_COLOR = longPreferencesKey("clock_bg_color")
        val GRADIENT_ENABLED = booleanPreferencesKey("gradient_enabled")
        val CLOCK_GRADIENT_COLOR = longPreferencesKey("clock_gradient_color")
        val GLOW_ENABLED = booleanPreferencesKey("glow_enabled")
        val BADGE_EMOJI = stringPreferencesKey("badge_emoji")
        val CUSTOM_BORDER_COLOR = longPreferencesKey("custom_border_color")
        val USE_CUSTOM_BORDER_COLOR = booleanPreferencesKey("use_custom_border_color")
        val ACCENT_DOT_COLOR = longPreferencesKey("accent_dot_color")
        val SHOW_ACCENT_DOT = booleanPreferencesKey("show_accent_dot")
        val BACKGROUND_ALPHA = floatPreferencesKey("background_alpha")
        val TRANSPARENT_BG = booleanPreferencesKey("transparent_bg")
        val OVERALL_ALPHA = floatPreferencesKey("overall_alpha")
        val GHOST_MODE_ENABLED = booleanPreferencesKey("ghost_mode_enabled")
        val HOURLY_CHIME_ENABLED = booleanPreferencesKey("hourly_chime_enabled")
        val PULSE_COLON_ENABLED = booleanPreferencesKey("pulse_colon_enabled")
        val HAPTIC_FEEDBACK_ENABLED = booleanPreferencesKey("haptic_feedback_enabled")
        val AUTO_HIDE_LANDSCAPE = booleanPreferencesKey("auto_hide_landscape")
        val QUICK_NOTE_TEXT = stringPreferencesKey("quick_note_text")
        val MINI_COUNTER_VALUE = intPreferencesKey("mini_counter_value")
        val MINI_COUNTER_TARGET = intPreferencesKey("mini_counter_target")
        val MINI_TASKS_JSON = stringPreferencesKey("mini_tasks_json")
        val SHORTCUTS_ENABLED = booleanPreferencesKey("shortcuts_enabled")
        val LAUNCH_FREEFORM = booleanPreferencesKey("launch_freeform")
        val FREEFORM_WINDOW_SIZE = stringPreferencesKey("freeform_window_size")
        val FOCUS_TIMER_MINUTES = intPreferencesKey("focus_timer_minutes")
        val SHORTCUT_ICON_SHAPE = stringPreferencesKey("shortcut_icon_shape")
        val SHORTCUT_ICON_SIZE_DP = intPreferencesKey("shortcut_icon_size_dp")
        val TAP_CLOCK_TOGGLES_SHORTCUTS = booleanPreferencesKey("tap_clock_toggles_shortcuts")
        val AUTO_COLLAPSE_SHORTCUTS = booleanPreferencesKey("auto_collapse_shortcuts")
        val AUTO_START_ON_BOOT = booleanPreferencesKey("auto_start_on_boot")
        val SNAP_TO_EDGE = booleanPreferencesKey("snap_to_edge")
        val APP_THEME_MODE = stringPreferencesKey("app_theme_mode")
        val SHORTCUTS_JSON = stringPreferencesKey("shortcuts_json")
        val SHOW_NET_SPEED = booleanPreferencesKey("show_net_speed")
        val DYNAMIC_ISLAND_ENABLED = booleanPreferencesKey("dynamic_island_enabled")
        val DYNAMIC_ISLAND_TARGET_LANG = stringPreferencesKey("dynamic_island_target_lang")
        val CROSSHAIR_ENABLED = booleanPreferencesKey("crosshair_enabled")
        val CROSSHAIR_STYLE = stringPreferencesKey("crosshair_style")
        val CROSSHAIR_COLOR = longPreferencesKey("crosshair_color")
        val CROSSHAIR_SIZE_DP = intPreferencesKey("crosshair_size_dp")
        val CROSSHAIR_STROKE_DP = floatPreferencesKey("crosshair_stroke_dp")
        val CROSSHAIR_ALPHA = floatPreferencesKey("crosshair_alpha")
        val PRAYER_REMINDER_ENABLED = booleanPreferencesKey("prayer_reminder_enabled")
        val PRAYER_LEAD_MINUTES = intPreferencesKey("prayer_lead_minutes")
        val PRAYER_ALWAYS_SHOW_NEXT = booleanPreferencesKey("prayer_always_show_next")
        val PRAYER_LATITUDE = doublePreferencesKey("prayer_latitude")
        val PRAYER_LONGITUDE = doublePreferencesKey("prayer_longitude")
        val PRAYER_CITY_LABEL = stringPreferencesKey("prayer_city_label")
        val PRAYER_METHOD_INDEX = intPreferencesKey("prayer_method_index")
        val QUICK_CONTROLS_JSON = stringPreferencesKey("quick_controls_json")
        val CUSTOM_MINI_APPS = stringPreferencesKey("custom_mini_apps_v1")
        val SHOW_BLUETOOTH_BADGE = booleanPreferencesKey("show_bluetooth_badge")
        val MESSAGE_DND_ENABLED = booleanPreferencesKey("message_dnd_enabled")
        val BLOCKED_MESSAGE_PACKAGES = stringSetPreferencesKey("blocked_message_packages_v1")
    }

    val settingsFlow: Flow<ClockSettings> = context.floatingClockDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val legacyShowDate = prefs[Keys.SHOW_DATE_LEGACY]
            val dateMode = prefs[Keys.DATE_DISPLAY_MODE]?.let { raw ->
                DateDisplayMode.entries.firstOrNull { it.name == raw }
            } ?: when (legacyShowDate) {
                false -> DateDisplayMode.HIDDEN
                else -> DateDisplayMode.DAY_AND_DATE
            }

            ClockSettings(
                isClockEnabled = prefs[Keys.IS_CLOCK_ENABLED] ?: false,
                isPositionLocked = prefs[Keys.IS_POSITION_LOCKED] ?: false,
                positionX = prefs[Keys.POSITION_X] ?: -1,
                positionY = prefs[Keys.POSITION_Y] ?: 180,
                clockScale = (prefs[Keys.CLOCK_SCALE] ?: 1.0f).coerceIn(0.45f, 2.40f),
                clockPaddingScale = (prefs[Keys.CLOCK_PADDING_SCALE] ?: 0.85f).coerceIn(0.30f, 1.80f),
                compactMode = prefs[Keys.COMPACT_MODE] ?: false,
                clockVisualTheme = parseEnum(prefs[Keys.CLOCK_VISUAL_THEME], ClockVisualTheme.HYPER_OS),
                activeCustomThemeId = prefs[Keys.ACTIVE_CUSTOM_THEME_ID]?.takeIf { it.isNotBlank() },
                customThemes = decodeCustomThemes(prefs[Keys.CUSTOM_THEMES_JSON]),
                clockShape = parseEnum(prefs[Keys.CLOCK_SHAPE], ClockShape.SQUIRCLE),
                customCornerRadiusDp = (prefs[Keys.CUSTOM_CORNER_RADIUS_DP] ?: 18).coerceIn(0, 36),
                clockLayoutMode = parseEnum(prefs[Keys.CLOCK_LAYOUT_MODE], ClockLayoutMode.HORIZONTAL),
                clockFontStyle = parseEnum(prefs[Keys.CLOCK_FONT_STYLE], ClockFontStyle.OUTFIT),
                clockFontWeight = parseEnum(prefs[Keys.CLOCK_FONT_WEIGHT], ClockFontWeight.BOLD),
                is24Hour = prefs[Keys.IS_24_HOUR] ?: true,
                showSeconds = prefs[Keys.SHOW_SECONDS] ?: false,
                pulseColonEnabled = prefs[Keys.PULSE_COLON_ENABLED] ?: false,
                showAmPm = prefs[Keys.SHOW_AM_PM] ?: true,
                dateDisplayMode = dateMode,
                showBattery = prefs[Keys.SHOW_BATTERY] ?: true,
                showFps = prefs[Keys.SHOW_FPS] ?: false,
                showNetSpeed = prefs[Keys.SHOW_NET_SPEED] ?: false,
                showBluetoothBadge = prefs[Keys.SHOW_BLUETOOTH_BADGE] ?: true,
                dynamicIslandEnabled = prefs[Keys.DYNAMIC_ISLAND_ENABLED] ?: true,
                dynamicIslandTargetLang = prefs[Keys.DYNAMIC_ISLAND_TARGET_LANG] ?: "ar",
                messageDndEnabled = prefs[Keys.MESSAGE_DND_ENABLED] ?: false,
                blockedMessagePackages = prefs[Keys.BLOCKED_MESSAGE_PACKAGES] ?: emptySet(),
                showDivider = prefs[Keys.SHOW_DIVIDER] ?: true,
                showExpandArrow = prefs[Keys.SHOW_EXPAND_ARROW] ?: true,
                showBorder = prefs[Keys.SHOW_BORDER] ?: true,
                borderWidthDp = (prefs[Keys.BORDER_WIDTH_DP] ?: 1.0f).coerceIn(0.5f, 3.5f),
                showShadow = prefs[Keys.SHOW_SHADOW] ?: true,
                clockTextColorArgb = prefs[Keys.CLOCK_TEXT_COLOR] ?: 0xFFFFFFFFL,
                clockBackgroundColorArgb = prefs[Keys.CLOCK_BG_COLOR] ?: 0xFF0F172AL,
                gradientEnabled = prefs[Keys.GRADIENT_ENABLED] ?: false,
                clockGradientColorArgb = prefs[Keys.CLOCK_GRADIENT_COLOR] ?: 0xFF1E3A8AL,
                glowEnabled = prefs[Keys.GLOW_ENABLED] ?: false,
                badgeEmoji = prefs[Keys.BADGE_EMOJI] ?: "",
                customBorderColorArgb = prefs[Keys.CUSTOM_BORDER_COLOR] ?: 0xFF38BDF8L,
                useCustomBorderColor = prefs[Keys.USE_CUSTOM_BORDER_COLOR] ?: false,
                accentDotColorArgb = prefs[Keys.ACCENT_DOT_COLOR] ?: 0xFF38BDF8L,
                showAccentDot = prefs[Keys.SHOW_ACCENT_DOT] ?: false,
                backgroundAlpha = (prefs[Keys.BACKGROUND_ALPHA] ?: 0.84f).coerceIn(0f, 1f),
                transparentBackground = prefs[Keys.TRANSPARENT_BG] ?: false,
                overallAlpha = (prefs[Keys.OVERALL_ALPHA] ?: 1.0f).coerceIn(0.25f, 1.0f),
                ghostModeEnabled = prefs[Keys.GHOST_MODE_ENABLED] ?: false,
                hourlyChimeEnabled = prefs[Keys.HOURLY_CHIME_ENABLED] ?: false,
                hapticFeedbackEnabled = prefs[Keys.HAPTIC_FEEDBACK_ENABLED] ?: true,
                autoHideInLandscape = prefs[Keys.AUTO_HIDE_LANDSCAPE] ?: false,
                quickNoteText = prefs[Keys.QUICK_NOTE_TEXT] ?: "",
                miniCounterValue = (prefs[Keys.MINI_COUNTER_VALUE] ?: 0).coerceAtLeast(0),
                miniCounterTarget = (prefs[Keys.MINI_COUNTER_TARGET] ?: 33).coerceAtLeast(0),
                miniTasks = decodeMiniTasks(prefs[Keys.MINI_TASKS_JSON]),
                shortcutsEnabled = prefs[Keys.SHORTCUTS_ENABLED] ?: true,
                launchInFreeformMode = prefs[Keys.LAUNCH_FREEFORM] ?: true,
                freeformWindowSize = parseEnum(prefs[Keys.FREEFORM_WINDOW_SIZE], FreeformWindowSize.MEDIUM),
                focusTimerMinutes = (prefs[Keys.FOCUS_TIMER_MINUTES] ?: 25).coerceIn(1, 120),
                shortcutIconShape = parseEnum(prefs[Keys.SHORTCUT_ICON_SHAPE], ShortcutIconShape.SQUIRCLE),
                shortcutIconSizeDp = (prefs[Keys.SHORTCUT_ICON_SIZE_DP] ?: 38).coerceIn(28, 60),
                tapClockTogglesShortcuts = prefs[Keys.TAP_CLOCK_TOGGLES_SHORTCUTS] ?: true,
                autoCollapseShortcuts = prefs[Keys.AUTO_COLLAPSE_SHORTCUTS] ?: true,
                autoStartOnBoot = prefs[Keys.AUTO_START_ON_BOOT] ?: false,
                snapToEdge = prefs[Keys.SNAP_TO_EDGE] ?: false,
                appThemeMode = parseEnum(prefs[Keys.APP_THEME_MODE], AppThemeMode.SYSTEM),
                shortcuts = decodeShortcuts(prefs[Keys.SHORTCUTS_JSON]),
                crosshairEnabled = prefs[Keys.CROSSHAIR_ENABLED] ?: false,
                crosshairStyle = parseEnum(prefs[Keys.CROSSHAIR_STYLE], CrosshairStyle.CIRCLE_CROSS),
                crosshairColorArgb = prefs[Keys.CROSSHAIR_COLOR] ?: 0xFF34D399L,
                crosshairSizeDp = (prefs[Keys.CROSSHAIR_SIZE_DP] ?: 26).coerceIn(12, 64),
                crosshairStrokeDp = (prefs[Keys.CROSSHAIR_STROKE_DP] ?: 2.0f).coerceIn(1.0f, 5.0f),
                crosshairAlpha = (prefs[Keys.CROSSHAIR_ALPHA] ?: 0.90f).coerceIn(0.20f, 1.0f),
                prayerReminderEnabled = prefs[Keys.PRAYER_REMINDER_ENABLED] ?: false,
                prayerLeadMinutes = (prefs[Keys.PRAYER_LEAD_MINUTES] ?: 20).coerceIn(1, 120),
                prayerAlwaysShowNext = prefs[Keys.PRAYER_ALWAYS_SHOW_NEXT] ?: false,
                prayerLatitude = prefs[Keys.PRAYER_LATITUDE] ?: Double.NaN,
                prayerLongitude = prefs[Keys.PRAYER_LONGITUDE] ?: Double.NaN,
                prayerCityLabel = prefs[Keys.PRAYER_CITY_LABEL] ?: "",
                prayerMethodIndex = (prefs[Keys.PRAYER_METHOD_INDEX] ?: 0).coerceIn(0, 3),
                quickControls = decodeQuickControls(prefs[Keys.QUICK_CONTROLS_JSON]),
                customMiniApps = decodeCustomMiniApps(prefs[Keys.CUSTOM_MINI_APPS])
            )
        }

    suspend fun setClockEnabled(enabled: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.IS_CLOCK_ENABLED] = enabled }
    }

    suspend fun setPositionLocked(locked: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.IS_POSITION_LOCKED] = locked }
    }

    suspend fun updatePosition(x: Int, y: Int) {
        context.floatingClockDataStore.edit {
            it[Keys.POSITION_X] = x
            it[Keys.POSITION_Y] = y
        }
    }

    suspend fun resetPosition() {
        context.floatingClockDataStore.edit {
            it[Keys.POSITION_X] = -1
            it[Keys.POSITION_Y] = 180
        }
    }

    suspend fun setClockScale(scale: Float) {
        context.floatingClockDataStore.edit {
            it[Keys.CLOCK_SCALE] = scale.coerceIn(0.45f, 2.40f)
        }
    }

    suspend fun setClockPaddingScale(paddingScale: Float) {
        context.floatingClockDataStore.edit {
            it[Keys.CLOCK_PADDING_SCALE] = paddingScale.coerceIn(0.30f, 1.80f)
        }
    }

    suspend fun setCompactMode(compact: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.COMPACT_MODE] = compact }
    }

    suspend fun setClockShape(shape: ClockShape) {
        context.floatingClockDataStore.edit {
            it[Keys.CLOCK_SHAPE] = shape.name
            it[Keys.CLOCK_VISUAL_THEME] = ClockVisualTheme.CUSTOM.name
            it[Keys.ACTIVE_CUSTOM_THEME_ID] = ""
        }
    }

    suspend fun setCustomCornerRadiusDp(radiusDp: Int) {
        context.floatingClockDataStore.edit {
            it[Keys.CUSTOM_CORNER_RADIUS_DP] = radiusDp.coerceIn(0, 36)
        }
    }

    suspend fun setClockLayoutMode(mode: ClockLayoutMode) {
        context.floatingClockDataStore.edit { it[Keys.CLOCK_LAYOUT_MODE] = mode.name }
    }

    suspend fun setClockFontStyle(fontStyle: ClockFontStyle) {
        context.floatingClockDataStore.edit { it[Keys.CLOCK_FONT_STYLE] = fontStyle.name }
    }

    suspend fun setClockFontWeight(weight: ClockFontWeight) {
        context.floatingClockDataStore.edit { it[Keys.CLOCK_FONT_WEIGHT] = weight.name }
    }

    suspend fun setIs24Hour(is24Hour: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.IS_24_HOUR] = is24Hour }
    }

    suspend fun setShowSeconds(showSeconds: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.SHOW_SECONDS] = showSeconds }
    }

    suspend fun setShowAmPm(showAmPm: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.SHOW_AM_PM] = showAmPm }
    }

    suspend fun setDateDisplayMode(mode: DateDisplayMode) {
        context.floatingClockDataStore.edit {
            it[Keys.DATE_DISPLAY_MODE] = mode.name
            it[Keys.SHOW_DATE_LEGACY] = mode != DateDisplayMode.HIDDEN
        }
    }

    suspend fun setShowBattery(showBattery: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.SHOW_BATTERY] = showBattery }
    }

    suspend fun setShowFps(showFps: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.SHOW_FPS] = showFps }
    }

    suspend fun setShowNetSpeed(showNetSpeed: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.SHOW_NET_SPEED] = showNetSpeed }
    }

    suspend fun setDynamicIslandEnabled(enabled: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.DYNAMIC_ISLAND_ENABLED] = enabled }
    }

    suspend fun setDynamicIslandTargetLang(langCode: String) {
        context.floatingClockDataStore.edit { it[Keys.DYNAMIC_ISLAND_TARGET_LANG] = langCode.ifBlank { "ar" } }
    }

    suspend fun setShowBluetoothBadge(enabled: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.SHOW_BLUETOOTH_BADGE] = enabled }
    }

    suspend fun setMessageDndEnabled(enabled: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.MESSAGE_DND_ENABLED] = enabled }
    }

    suspend fun setBlockedMessagePackages(packages: Set<String>) {
        context.floatingClockDataStore.edit {
            it[Keys.BLOCKED_MESSAGE_PACKAGES] = packages.filter { pkg -> pkg.isNotBlank() }.toSet()
        }
    }

    suspend fun toggleBlockedMessagePackage(packageName: String) {
        if (packageName.isBlank()) return
        context.floatingClockDataStore.edit { prefs ->
            val current = prefs[Keys.BLOCKED_MESSAGE_PACKAGES] ?: emptySet()
            prefs[Keys.BLOCKED_MESSAGE_PACKAGES] = if (current.contains(packageName)) {
                current - packageName
            } else {
                current + packageName
            }
        }
    }

    suspend fun setCrosshairEnabled(enabled: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.CROSSHAIR_ENABLED] = enabled }
    }

    suspend fun setCrosshairStyle(style: CrosshairStyle) {
        context.floatingClockDataStore.edit { it[Keys.CROSSHAIR_STYLE] = style.name }
    }

    suspend fun setCrosshairColor(colorArgb: Long) {
        context.floatingClockDataStore.edit { it[Keys.CROSSHAIR_COLOR] = colorArgb }
    }

    suspend fun setCrosshairSizeDp(sizeDp: Int) {
        context.floatingClockDataStore.edit { it[Keys.CROSSHAIR_SIZE_DP] = sizeDp.coerceIn(12, 64) }
    }

    suspend fun setCrosshairStrokeDp(strokeDp: Float) {
        context.floatingClockDataStore.edit { it[Keys.CROSSHAIR_STROKE_DP] = strokeDp.coerceIn(1.0f, 5.0f) }
    }

    suspend fun setCrosshairAlpha(alpha: Float) {
        context.floatingClockDataStore.edit { it[Keys.CROSSHAIR_ALPHA] = alpha.coerceIn(0.20f, 1.0f) }
    }

    suspend fun setPrayerReminderEnabled(enabled: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.PRAYER_REMINDER_ENABLED] = enabled }
    }

    suspend fun setPrayerLeadMinutes(minutes: Int) {
        context.floatingClockDataStore.edit { it[Keys.PRAYER_LEAD_MINUTES] = minutes.coerceIn(1, 120) }
    }

    suspend fun setPrayerAlwaysShowNext(alwaysShow: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.PRAYER_ALWAYS_SHOW_NEXT] = alwaysShow }
    }

    suspend fun setPrayerMethodIndex(methodIndex: Int) {
        context.floatingClockDataStore.edit { it[Keys.PRAYER_METHOD_INDEX] = methodIndex.coerceIn(0, 3) }
    }

    suspend fun setPrayerLocation(latitude: Double, longitude: Double, cityLabel: String) {
        context.floatingClockDataStore.edit {
            it[Keys.PRAYER_LATITUDE] = latitude
            it[Keys.PRAYER_LONGITUDE] = longitude
            it[Keys.PRAYER_CITY_LABEL] = cityLabel.take(60)
        }
    }

    suspend fun setQuickControls(actions: List<QuickControlAction>) {
        context.floatingClockDataStore.edit {
            it[Keys.QUICK_CONTROLS_JSON] = encodeQuickControls(actions.distinct())
        }
    }

    suspend fun resetQuickControls() {
        context.floatingClockDataStore.edit {
            it[Keys.QUICK_CONTROLS_JSON] = encodeQuickControls(QuickControlAction.defaultControls)
        }
    }

    suspend fun setCustomMiniApps(apps: List<ShortcutApp>) {
        context.floatingClockDataStore.edit {
            it[Keys.CUSTOM_MINI_APPS] = encodeCustomMiniApps(apps.distinctBy { item -> item.packageName })
        }
    }

    suspend fun addCustomMiniApp(app: ShortcutApp) {
        context.floatingClockDataStore.edit { prefs ->
            val current = decodeCustomMiniApps(prefs[Keys.CUSTOM_MINI_APPS])
            if (current.none { it.packageName == app.packageName }) {
                prefs[Keys.CUSTOM_MINI_APPS] = encodeCustomMiniApps(current + app)
            }
        }
    }

    suspend fun removeCustomMiniApp(packageName: String) {
        context.floatingClockDataStore.edit { prefs ->
            val updated = decodeCustomMiniApps(prefs[Keys.CUSTOM_MINI_APPS])
                .filterNot { it.packageName == packageName }
            prefs[Keys.CUSTOM_MINI_APPS] = encodeCustomMiniApps(updated)
        }
    }

    suspend fun setShowDivider(showDivider: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.SHOW_DIVIDER] = showDivider }
    }

    suspend fun setShowExpandArrow(showExpandArrow: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.SHOW_EXPAND_ARROW] = showExpandArrow }
    }

    suspend fun setShowBorder(showBorder: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.SHOW_BORDER] = showBorder }
    }

    suspend fun setBorderWidthDp(widthDp: Float) {
        context.floatingClockDataStore.edit {
            it[Keys.BORDER_WIDTH_DP] = widthDp.coerceIn(0.5f, 3.5f)
        }
    }

    suspend fun setShowShadow(showShadow: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.SHOW_SHADOW] = showShadow }
    }

    suspend fun setClockTextColor(colorArgb: Long) {
        context.floatingClockDataStore.edit {
            it[Keys.CLOCK_TEXT_COLOR] = colorArgb
            it[Keys.CLOCK_VISUAL_THEME] = ClockVisualTheme.CUSTOM.name
            it[Keys.ACTIVE_CUSTOM_THEME_ID] = ""
        }
    }

    suspend fun setBackgroundColor(colorArgb: Long) {
        context.floatingClockDataStore.edit {
            it[Keys.CLOCK_BG_COLOR] = colorArgb
            it[Keys.CLOCK_VISUAL_THEME] = ClockVisualTheme.CUSTOM.name
            it[Keys.ACTIVE_CUSTOM_THEME_ID] = ""
        }
    }

    suspend fun setGradient(enabled: Boolean, colorArgb: Long? = null) {
        context.floatingClockDataStore.edit {
            it[Keys.GRADIENT_ENABLED] = enabled
            if (colorArgb != null) it[Keys.CLOCK_GRADIENT_COLOR] = colorArgb
        }
    }

    suspend fun setGlowEnabled(enabled: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.GLOW_ENABLED] = enabled }
    }

    suspend fun setBadgeEmoji(emoji: String) {
        context.floatingClockDataStore.edit { it[Keys.BADGE_EMOJI] = emoji }
    }

    suspend fun setBackgroundAlpha(alpha: Float) {
        context.floatingClockDataStore.edit {
            it[Keys.BACKGROUND_ALPHA] = alpha.coerceIn(0f, 1f)
            if (alpha > 0.01f) {
                it[Keys.TRANSPARENT_BG] = false
            }
        }
    }

    suspend fun setTransparentBackground(transparent: Boolean) {
        context.floatingClockDataStore.edit {
            it[Keys.TRANSPARENT_BG] = transparent
        }
    }

    suspend fun setOverallAlpha(alpha: Float) {
        context.floatingClockDataStore.edit {
            it[Keys.OVERALL_ALPHA] = alpha.coerceIn(0.25f, 1.0f)
        }
    }

    suspend fun setGhostModeEnabled(enabled: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.GHOST_MODE_ENABLED] = enabled }
    }

    suspend fun setHourlyChimeEnabled(enabled: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.HOURLY_CHIME_ENABLED] = enabled }
    }

    suspend fun setPulseColonEnabled(enabled: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.PULSE_COLON_ENABLED] = enabled }
    }

    suspend fun setHapticFeedbackEnabled(enabled: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.HAPTIC_FEEDBACK_ENABLED] = enabled }
    }

    suspend fun setAutoHideInLandscape(enabled: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.AUTO_HIDE_LANDSCAPE] = enabled }
    }

    suspend fun setQuickNoteText(text: String) {
        context.floatingClockDataStore.edit { it[Keys.QUICK_NOTE_TEXT] = text.take(2000) }
    }

    suspend fun setMiniCounterValue(value: Int) {
        context.floatingClockDataStore.edit { it[Keys.MINI_COUNTER_VALUE] = value.coerceAtLeast(0) }
    }

    suspend fun setMiniCounterTarget(target: Int) {
        context.floatingClockDataStore.edit { it[Keys.MINI_COUNTER_TARGET] = target.coerceAtLeast(0) }
    }

    suspend fun setMiniTasks(tasks: List<MiniTaskItem>) {
        context.floatingClockDataStore.edit { it[Keys.MINI_TASKS_JSON] = encodeMiniTasks(tasks) }
    }

    suspend fun setShortcutsEnabled(enabled: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.SHORTCUTS_ENABLED] = enabled }
    }

    suspend fun setLaunchInFreeformMode(enabled: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.LAUNCH_FREEFORM] = enabled }
    }

    suspend fun setFreeformWindowSize(size: FreeformWindowSize) {
        context.floatingClockDataStore.edit { it[Keys.FREEFORM_WINDOW_SIZE] = size.name }
    }

    suspend fun setFocusTimerMinutes(minutes: Int) {
        context.floatingClockDataStore.edit {
            it[Keys.FOCUS_TIMER_MINUTES] = minutes.coerceIn(1, 120)
        }
    }

    suspend fun setShortcutIconShape(shape: ShortcutIconShape) {
        context.floatingClockDataStore.edit { it[Keys.SHORTCUT_ICON_SHAPE] = shape.name }
    }

    suspend fun setShortcutIconSizeDp(sizeDp: Int) {
        context.floatingClockDataStore.edit {
            it[Keys.SHORTCUT_ICON_SIZE_DP] = sizeDp.coerceIn(28, 60)
        }
    }

    suspend fun setTapClockTogglesShortcuts(enabled: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.TAP_CLOCK_TOGGLES_SHORTCUTS] = enabled }
    }

    suspend fun setAutoCollapseShortcuts(enabled: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.AUTO_COLLAPSE_SHORTCUTS] = enabled }
    }

    suspend fun setAutoStartOnBoot(enabled: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.AUTO_START_ON_BOOT] = enabled }
    }

    suspend fun setSnapToEdge(enabled: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.SNAP_TO_EDGE] = enabled }
    }

    suspend fun setAppThemeMode(mode: AppThemeMode) {
        context.floatingClockDataStore.edit { it[Keys.APP_THEME_MODE] = mode.name }
    }

    suspend fun setShortcuts(shortcuts: List<ShortcutApp>) {
        context.floatingClockDataStore.edit {
            it[Keys.SHORTCUTS_JSON] = encodeShortcuts(shortcuts)
        }
    }

    suspend fun saveAndApplyCustomTheme(theme: UserCustomTheme) {
        context.floatingClockDataStore.edit { prefs ->
            val current = decodeCustomThemes(prefs[Keys.CUSTOM_THEMES_JSON]).toMutableList()
            val existingIdx = current.indexOfFirst { it.id == theme.id }
            if (existingIdx >= 0) {
                current[existingIdx] = theme
            } else {
                current.add(0, theme)
            }
            prefs[Keys.CUSTOM_THEMES_JSON] = encodeCustomThemes(current)
            applyCustomThemeToPrefs(prefs, theme)
        }
    }

    suspend fun applyCustomTheme(theme: UserCustomTheme) {
        context.floatingClockDataStore.edit { prefs ->
            applyCustomThemeToPrefs(prefs, theme)
        }
    }

    suspend fun deleteCustomTheme(themeId: String) {
        context.floatingClockDataStore.edit { prefs ->
            val updated = decodeCustomThemes(prefs[Keys.CUSTOM_THEMES_JSON]).filterNot { it.id == themeId }
            prefs[Keys.CUSTOM_THEMES_JSON] = encodeCustomThemes(updated)
            if (prefs[Keys.ACTIVE_CUSTOM_THEME_ID] == themeId) {
                prefs[Keys.ACTIVE_CUSTOM_THEME_ID] = ""
            }
        }
    }

    private fun applyCustomThemeToPrefs(
        prefs: androidx.datastore.preferences.core.MutablePreferences,
        theme: UserCustomTheme
    ) {
        prefs[Keys.CLOCK_VISUAL_THEME] = ClockVisualTheme.CUSTOM.name
        prefs[Keys.ACTIVE_CUSTOM_THEME_ID] = theme.id
        prefs[Keys.CLOCK_SHAPE] = theme.clockShape.name
        prefs[Keys.CUSTOM_CORNER_RADIUS_DP] = theme.customCornerRadiusDp.coerceIn(0, 36)
        prefs[Keys.CLOCK_LAYOUT_MODE] = theme.clockLayoutMode.name
        prefs[Keys.CLOCK_FONT_STYLE] = theme.clockFontStyle.name
        prefs[Keys.CLOCK_FONT_WEIGHT] = theme.clockFontWeight.name
        prefs[Keys.CLOCK_SCALE] = theme.clockScale.coerceIn(0.45f, 2.40f)
        prefs[Keys.CLOCK_PADDING_SCALE] = theme.clockPaddingScale.coerceIn(0.30f, 1.80f)
        prefs[Keys.COMPACT_MODE] = theme.compactMode
        prefs[Keys.CLOCK_TEXT_COLOR] = theme.clockTextColorArgb
        prefs[Keys.CLOCK_BG_COLOR] = theme.clockBackgroundColorArgb
        prefs[Keys.GRADIENT_ENABLED] = theme.gradientEnabled
        prefs[Keys.CLOCK_GRADIENT_COLOR] = theme.clockGradientColorArgb
        prefs[Keys.GLOW_ENABLED] = theme.glowEnabled
        prefs[Keys.BADGE_EMOJI] = theme.badgeEmoji
        prefs[Keys.CUSTOM_BORDER_COLOR] = theme.customBorderColorArgb
        prefs[Keys.USE_CUSTOM_BORDER_COLOR] = theme.useCustomBorderColor
        prefs[Keys.ACCENT_DOT_COLOR] = theme.accentDotColorArgb
        prefs[Keys.SHOW_ACCENT_DOT] = theme.showAccentDot
        prefs[Keys.BACKGROUND_ALPHA] = theme.backgroundAlpha.coerceIn(0f, 1f)
        prefs[Keys.TRANSPARENT_BG] = theme.transparentBackground
        prefs[Keys.SHOW_BORDER] = theme.showBorder
        prefs[Keys.BORDER_WIDTH_DP] = theme.borderWidthDp.coerceIn(0.5f, 3.5f)
        prefs[Keys.SHOW_SHADOW] = theme.showShadow
        prefs[Keys.SHOW_DIVIDER] = theme.showDivider
        prefs[Keys.SHOW_SECONDS] = theme.showSeconds
        prefs[Keys.SHOW_BATTERY] = theme.showBattery
        prefs[Keys.DATE_DISPLAY_MODE] = theme.dateDisplayMode.name
        prefs[Keys.SHOW_DATE_LEGACY] = theme.dateDisplayMode != DateDisplayMode.HIDDEN
    }

    suspend fun applyVisualTheme(theme: ClockVisualTheme) {
        context.floatingClockDataStore.edit { prefs ->
            prefs[Keys.CLOCK_VISUAL_THEME] = theme.name
            prefs[Keys.ACTIVE_CUSTOM_THEME_ID] = ""
            prefs[Keys.USE_CUSTOM_BORDER_COLOR] = false
            prefs[Keys.SHOW_ACCENT_DOT] = false
            prefs[Keys.GRADIENT_ENABLED] = false
            prefs[Keys.GLOW_ENABLED] = false
            prefs[Keys.BADGE_EMOJI] = ""
            when (theme) {
                ClockVisualTheme.HYPER_OS -> {
                    prefs[Keys.CLOCK_SHAPE] = ClockShape.SQUIRCLE.name
                    prefs[Keys.CLOCK_LAYOUT_MODE] = ClockLayoutMode.HORIZONTAL.name
                    prefs[Keys.CLOCK_FONT_STYLE] = ClockFontStyle.OUTFIT.name
                    prefs[Keys.CLOCK_FONT_WEIGHT] = ClockFontWeight.BOLD.name
                    prefs[Keys.CLOCK_SCALE] = 0.95f
                    prefs[Keys.CLOCK_PADDING_SCALE] = 0.80f
                    prefs[Keys.COMPACT_MODE] = false
                    prefs[Keys.CLOCK_TEXT_COLOR] = 0xFFFFFFFFL
                    prefs[Keys.CLOCK_BG_COLOR] = 0xFF0F172AL
                    prefs[Keys.GRADIENT_ENABLED] = true
                    prefs[Keys.CLOCK_GRADIENT_COLOR] = 0xFF1E293BL
                    prefs[Keys.BACKGROUND_ALPHA] = 0.86f
                    prefs[Keys.TRANSPARENT_BG] = false
                    prefs[Keys.SHOW_BORDER] = true
                    prefs[Keys.BORDER_WIDTH_DP] = 1.0f
                    prefs[Keys.SHOW_SHADOW] = true
                    prefs[Keys.SHOW_DIVIDER] = true
                    prefs[Keys.DATE_DISPLAY_MODE] = DateDisplayMode.DAY_AND_DATE.name
                    prefs[Keys.SHOW_BATTERY] = true
                    prefs[Keys.SHOW_ACCENT_DOT] = true
                    prefs[Keys.ACCENT_DOT_COLOR] = 0xFF38BDF8L
                }
                ClockVisualTheme.DYNAMIC_ISLAND -> {
                    prefs[Keys.CLOCK_SHAPE] = ClockShape.PILL.name
                    prefs[Keys.CLOCK_LAYOUT_MODE] = ClockLayoutMode.HORIZONTAL.name
                    prefs[Keys.CLOCK_FONT_STYLE] = ClockFontStyle.CONDENSED.name
                    prefs[Keys.CLOCK_FONT_WEIGHT] = ClockFontWeight.BOLD.name
                    prefs[Keys.CLOCK_SCALE] = 0.82f
                    prefs[Keys.CLOCK_PADDING_SCALE] = 0.55f
                    prefs[Keys.COMPACT_MODE] = true
                    prefs[Keys.CLOCK_TEXT_COLOR] = 0xFFFFFFFFL
                    prefs[Keys.CLOCK_BG_COLOR] = 0xFF000000L
                    prefs[Keys.BACKGROUND_ALPHA] = 0.96f
                    prefs[Keys.TRANSPARENT_BG] = false
                    prefs[Keys.SHOW_BORDER] = true
                    prefs[Keys.BORDER_WIDTH_DP] = 0.75f
                    prefs[Keys.SHOW_SHADOW] = true
                    prefs[Keys.SHOW_DIVIDER] = false
                    prefs[Keys.DATE_DISPLAY_MODE] = DateDisplayMode.SHORT_NUMERIC.name
                    prefs[Keys.SHOW_BATTERY] = true
                }
                ClockVisualTheme.NOTHING_DOT -> {
                    prefs[Keys.CLOCK_SHAPE] = ClockShape.SHARP.name
                    prefs[Keys.CLOCK_LAYOUT_MODE] = ClockLayoutMode.HORIZONTAL.name
                    prefs[Keys.CLOCK_FONT_STYLE] = ClockFontStyle.MONO.name
                    prefs[Keys.CLOCK_FONT_WEIGHT] = ClockFontWeight.MEDIUM.name
                    prefs[Keys.CLOCK_SCALE] = 0.88f
                    prefs[Keys.CLOCK_PADDING_SCALE] = 0.68f
                    prefs[Keys.COMPACT_MODE] = true
                    prefs[Keys.CLOCK_TEXT_COLOR] = 0xFFFFFFFFL
                    prefs[Keys.CLOCK_BG_COLOR] = 0xFF111111L
                    prefs[Keys.BACKGROUND_ALPHA] = 0.92f
                    prefs[Keys.TRANSPARENT_BG] = false
                    prefs[Keys.SHOW_BORDER] = true
                    prefs[Keys.BORDER_WIDTH_DP] = 1.0f
                    prefs[Keys.SHOW_SHADOW] = false
                    prefs[Keys.SHOW_DIVIDER] = true
                    prefs[Keys.DATE_DISPLAY_MODE] = DateDisplayMode.DATE_ONLY.name
                    prefs[Keys.SHOW_BATTERY] = true
                    prefs[Keys.SHOW_ACCENT_DOT] = true
                    prefs[Keys.ACCENT_DOT_COLOR] = 0xFFEF4444L
                }
                ClockVisualTheme.ONE_UI_FROST -> {
                    prefs[Keys.CLOCK_SHAPE] = ClockShape.ROUNDED.name
                    prefs[Keys.CUSTOM_CORNER_RADIUS_DP] = 22
                    prefs[Keys.CLOCK_LAYOUT_MODE] = ClockLayoutMode.STACKED.name
                    prefs[Keys.CLOCK_FONT_STYLE] = ClockFontStyle.ROUNDED_SANS.name
                    prefs[Keys.CLOCK_FONT_WEIGHT] = ClockFontWeight.BOLD.name
                    prefs[Keys.CLOCK_SCALE] = 0.95f
                    prefs[Keys.CLOCK_PADDING_SCALE] = 0.78f
                    prefs[Keys.COMPACT_MODE] = false
                    prefs[Keys.CLOCK_TEXT_COLOR] = 0xFF0F172AL
                    prefs[Keys.CLOCK_BG_COLOR] = 0xFFFFFFFFL
                    prefs[Keys.BACKGROUND_ALPHA] = 0.88f
                    prefs[Keys.TRANSPARENT_BG] = false
                    prefs[Keys.SHOW_BORDER] = true
                    prefs[Keys.BORDER_WIDTH_DP] = 1.0f
                    prefs[Keys.SHOW_SHADOW] = true
                    prefs[Keys.SHOW_DIVIDER] = false
                    prefs[Keys.DATE_DISPLAY_MODE] = DateDisplayMode.DAY_AND_DATE.name
                    prefs[Keys.SHOW_BATTERY] = true
                }
                ClockVisualTheme.RETRO_CASIO -> {
                    prefs[Keys.CLOCK_SHAPE] = ClockShape.SHARP.name
                    prefs[Keys.CLOCK_LAYOUT_MODE] = ClockLayoutMode.HORIZONTAL.name
                    prefs[Keys.CLOCK_FONT_STYLE] = ClockFontStyle.CYBER.name
                    prefs[Keys.CLOCK_FONT_WEIGHT] = ClockFontWeight.BOLD.name
                    prefs[Keys.CLOCK_SCALE] = 0.85f
                    prefs[Keys.CLOCK_PADDING_SCALE] = 0.62f
                    prefs[Keys.COMPACT_MODE] = true
                    prefs[Keys.CLOCK_TEXT_COLOR] = 0xFF34D399L
                    prefs[Keys.CLOCK_BG_COLOR] = 0xFF0F2922L
                    prefs[Keys.BACKGROUND_ALPHA] = 0.92f
                    prefs[Keys.TRANSPARENT_BG] = false
                    prefs[Keys.SHOW_BORDER] = true
                    prefs[Keys.BORDER_WIDTH_DP] = 1.5f
                    prefs[Keys.USE_CUSTOM_BORDER_COLOR] = true
                    prefs[Keys.CUSTOM_BORDER_COLOR] = 0xFF34D399L
                    prefs[Keys.GLOW_ENABLED] = true
                    prefs[Keys.SHOW_SHADOW] = false
                    prefs[Keys.SHOW_SECONDS] = true
                    prefs[Keys.SHOW_DIVIDER] = true
                    prefs[Keys.DATE_DISPLAY_MODE] = DateDisplayMode.SHORT_NUMERIC.name
                    prefs[Keys.SHOW_BATTERY] = true
                }
                ClockVisualTheme.PIXEL_PASTEL -> {
                    prefs[Keys.CLOCK_SHAPE] = ClockShape.CIRCLE.name
                    prefs[Keys.CLOCK_LAYOUT_MODE] = ClockLayoutMode.STACKED.name
                    prefs[Keys.CLOCK_FONT_STYLE] = ClockFontStyle.DISPLAY.name
                    prefs[Keys.CLOCK_FONT_WEIGHT] = ClockFontWeight.BOLD.name
                    prefs[Keys.CLOCK_SCALE] = 0.90f
                    prefs[Keys.CLOCK_PADDING_SCALE] = 0.72f
                    prefs[Keys.COMPACT_MODE] = true
                    prefs[Keys.CLOCK_TEXT_COLOR] = 0xFF60A5FAL
                    prefs[Keys.CLOCK_BG_COLOR] = 0xFF0C2340L
                    prefs[Keys.BACKGROUND_ALPHA] = 0.90f
                    prefs[Keys.TRANSPARENT_BG] = false
                    prefs[Keys.SHOW_BORDER] = true
                    prefs[Keys.BORDER_WIDTH_DP] = 1.25f
                    prefs[Keys.SHOW_SHADOW] = true
                    prefs[Keys.SHOW_DIVIDER] = true
                    prefs[Keys.DATE_DISPLAY_MODE] = DateDisplayMode.DAY_ONLY.name
                    prefs[Keys.SHOW_BATTERY] = true
                }
                ClockVisualTheme.CYBER_NEON -> {
                    prefs[Keys.CLOCK_SHAPE] = ClockShape.CUT.name
                    prefs[Keys.CUSTOM_CORNER_RADIUS_DP] = 14
                    prefs[Keys.CLOCK_LAYOUT_MODE] = ClockLayoutMode.HORIZONTAL.name
                    prefs[Keys.CLOCK_FONT_STYLE] = ClockFontStyle.CYBER.name
                    prefs[Keys.CLOCK_FONT_WEIGHT] = ClockFontWeight.BOLD.name
                    prefs[Keys.CLOCK_SCALE] = 0.92f
                    prefs[Keys.CLOCK_PADDING_SCALE] = 0.68f
                    prefs[Keys.COMPACT_MODE] = true
                    prefs[Keys.CLOCK_TEXT_COLOR] = 0xFF38BDF8L
                    prefs[Keys.CLOCK_BG_COLOR] = 0xFF000000L
                    prefs[Keys.GRADIENT_ENABLED] = true
                    prefs[Keys.CLOCK_GRADIENT_COLOR] = 0xFF0C2340L
                    prefs[Keys.GLOW_ENABLED] = true
                    prefs[Keys.BACKGROUND_ALPHA] = 0.92f
                    prefs[Keys.TRANSPARENT_BG] = false
                    prefs[Keys.SHOW_BORDER] = true
                    prefs[Keys.BORDER_WIDTH_DP] = 1.5f
                    prefs[Keys.USE_CUSTOM_BORDER_COLOR] = true
                    prefs[Keys.CUSTOM_BORDER_COLOR] = 0xFF38BDF8L
                    prefs[Keys.SHOW_SHADOW] = true
                    prefs[Keys.SHOW_DIVIDER] = true
                    prefs[Keys.DATE_DISPLAY_MODE] = DateDisplayMode.SHORT_NUMERIC.name
                    prefs[Keys.SHOW_BATTERY] = true
                }
                ClockVisualTheme.BLACK_GLASS -> {
                    prefs[Keys.CLOCK_SHAPE] = ClockShape.PILL.name
                    prefs[Keys.CLOCK_LAYOUT_MODE] = ClockLayoutMode.HORIZONTAL.name
                    prefs[Keys.CLOCK_FONT_STYLE] = ClockFontStyle.OUTFIT.name
                    prefs[Keys.CLOCK_FONT_WEIGHT] = ClockFontWeight.MEDIUM.name
                    prefs[Keys.CLOCK_SCALE] = 0.92f
                    prefs[Keys.CLOCK_PADDING_SCALE] = 0.65f
                    prefs[Keys.COMPACT_MODE] = true
                    prefs[Keys.CLOCK_TEXT_COLOR] = 0xFFFFFFFFL
                    prefs[Keys.CLOCK_BG_COLOR] = 0xFF000000L
                    prefs[Keys.BACKGROUND_ALPHA] = 0.42f
                    prefs[Keys.TRANSPARENT_BG] = false
                    prefs[Keys.SHOW_BORDER] = true
                    prefs[Keys.BORDER_WIDTH_DP] = 0.75f
                    prefs[Keys.SHOW_SHADOW] = true
                    prefs[Keys.SHOW_SECONDS] = true
                    prefs[Keys.SHOW_DIVIDER] = false
                    prefs[Keys.DATE_DISPLAY_MODE] = DateDisplayMode.HIDDEN.name
                    prefs[Keys.SHOW_DATE_LEGACY] = false
                    prefs[Keys.SHOW_BATTERY] = false
                }
                ClockVisualTheme.CUSTOM -> Unit
            }
        }
    }

    suspend fun resetVisualAndBehaviorSettings() {
        context.floatingClockDataStore.edit { prefs ->
            prefs[Keys.IS_POSITION_LOCKED] = false
            prefs[Keys.POSITION_X] = -1
            prefs[Keys.POSITION_Y] = 180
            prefs[Keys.CLOCK_SCALE] = 1.0f
            prefs[Keys.CLOCK_PADDING_SCALE] = 0.85f
            prefs[Keys.COMPACT_MODE] = false
            prefs[Keys.CLOCK_VISUAL_THEME] = ClockVisualTheme.HYPER_OS.name
            prefs[Keys.ACTIVE_CUSTOM_THEME_ID] = ""
            prefs[Keys.CLOCK_SHAPE] = ClockShape.SQUIRCLE.name
            prefs[Keys.CUSTOM_CORNER_RADIUS_DP] = 18
            prefs[Keys.CLOCK_LAYOUT_MODE] = ClockLayoutMode.HORIZONTAL.name
            prefs[Keys.CLOCK_FONT_STYLE] = ClockFontStyle.OUTFIT.name
            prefs[Keys.CLOCK_FONT_WEIGHT] = ClockFontWeight.BOLD.name
            prefs[Keys.IS_24_HOUR] = true
            prefs[Keys.SHOW_SECONDS] = false
            prefs[Keys.SHOW_AM_PM] = true
            prefs[Keys.DATE_DISPLAY_MODE] = DateDisplayMode.DAY_AND_DATE.name
            prefs[Keys.SHOW_DATE_LEGACY] = true
            prefs[Keys.SHOW_BATTERY] = true
            prefs[Keys.SHOW_DIVIDER] = true
            prefs[Keys.SHOW_EXPAND_ARROW] = true
            prefs[Keys.SHOW_BORDER] = true
            prefs[Keys.BORDER_WIDTH_DP] = 1.0f
            prefs[Keys.SHOW_SHADOW] = true
            prefs[Keys.CLOCK_TEXT_COLOR] = 0xFFFFFFFFL
            prefs[Keys.CLOCK_BG_COLOR] = 0xFF0F172AL
            prefs[Keys.GRADIENT_ENABLED] = true
            prefs[Keys.CLOCK_GRADIENT_COLOR] = 0xFF1E293BL
            prefs[Keys.GLOW_ENABLED] = false
            prefs[Keys.BADGE_EMOJI] = ""
            prefs[Keys.CUSTOM_BORDER_COLOR] = 0xFF38BDF8L
            prefs[Keys.USE_CUSTOM_BORDER_COLOR] = false
            prefs[Keys.ACCENT_DOT_COLOR] = 0xFF38BDF8L
            prefs[Keys.SHOW_ACCENT_DOT] = true
            prefs[Keys.BACKGROUND_ALPHA] = 0.84f
            prefs[Keys.TRANSPARENT_BG] = false
            prefs[Keys.OVERALL_ALPHA] = 1.0f
            prefs[Keys.GHOST_MODE_ENABLED] = false
            prefs[Keys.HOURLY_CHIME_ENABLED] = false
            prefs[Keys.PULSE_COLON_ENABLED] = false
            prefs[Keys.HAPTIC_FEEDBACK_ENABLED] = true
            prefs[Keys.AUTO_HIDE_LANDSCAPE] = false
            prefs[Keys.SHORTCUTS_ENABLED] = true
            prefs[Keys.LAUNCH_FREEFORM] = true
            prefs[Keys.FREEFORM_WINDOW_SIZE] = FreeformWindowSize.MEDIUM.name
            prefs[Keys.FOCUS_TIMER_MINUTES] = 25
            prefs[Keys.SHORTCUT_ICON_SHAPE] = ShortcutIconShape.SQUIRCLE.name
            prefs[Keys.SHORTCUT_ICON_SIZE_DP] = 38
            prefs[Keys.TAP_CLOCK_TOGGLES_SHORTCUTS] = true
            prefs[Keys.AUTO_COLLAPSE_SHORTCUTS] = true
            prefs[Keys.SNAP_TO_EDGE] = false
            prefs[Keys.QUICK_CONTROLS_JSON] = encodeQuickControls(QuickControlAction.defaultControls)
        }
    }

    private inline fun <reified T : Enum<T>> parseEnum(value: String?, defaultValue: T): T {
        return enumValues<T>().firstOrNull { it.name == value } ?: defaultValue
    }

    companion object {
        @Volatile
        private var INSTANCE: SettingsRepository? = null

        fun getInstance(context: Context): SettingsRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SettingsRepository(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }

        internal fun encodeShortcuts(shortcuts: List<ShortcutApp>): String {
            val array = JSONArray()
            shortcuts.forEach { shortcut ->
                val obj = JSONObject()
                obj.put("pkg", shortcut.packageName)
                obj.put("lbl", shortcut.label)
                obj.put("act", shortcut.activityName)
                array.put(obj)
            }
            return array.toString()
        }

        internal fun decodeShortcuts(raw: String?): List<ShortcutApp> {
            if (raw.isNullOrBlank()) return emptyList()
            return try {
                val array = JSONArray(raw)
                buildList(array.length()) {
                    for (i in 0 until array.length()) {
                        val obj = array.optJSONObject(i) ?: continue
                        val pkg = obj.optString("pkg")
                        val lbl = obj.optString("lbl")
                        val act = obj.optString("act")
                        if (pkg.isNotBlank()) {
                            add(
                                ShortcutApp(
                                    packageName = pkg,
                                    label = lbl.ifBlank { pkg },
                                    activityName = act
                                )
                            )
                        }
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }

        internal fun encodeCustomThemes(themes: List<UserCustomTheme>): String {
            val array = JSONArray()
            themes.forEach { theme ->
                val obj = JSONObject().apply {
                    put("id", theme.id)
                    put("name", theme.name)
                    put("shape", theme.clockShape.name)
                    put("radius", theme.customCornerRadiusDp)
                    put("layout", theme.clockLayoutMode.name)
                    put("font", theme.clockFontStyle.name)
                    put("weight", theme.clockFontWeight.name)
                    put("scale", theme.clockScale.toDouble())
                    put("pad", theme.clockPaddingScale.toDouble())
                    put("compact", theme.compactMode)
                    put("textColor", theme.clockTextColorArgb)
                    put("bgColor", theme.clockBackgroundColorArgb)
                    put("gradientOn", theme.gradientEnabled)
                    put("gradientColor", theme.clockGradientColorArgb)
                    put("glowOn", theme.glowEnabled)
                    put("badge", theme.badgeEmoji)
                    put("borderColor", theme.customBorderColorArgb)
                    put("useBorderColor", theme.useCustomBorderColor)
                    put("dotColor", theme.accentDotColorArgb)
                    put("showDot", theme.showAccentDot)
                    put("bgAlpha", theme.backgroundAlpha.toDouble())
                    put("transparent", theme.transparentBackground)
                    put("showBorder", theme.showBorder)
                    put("borderWidth", theme.borderWidthDp.toDouble())
                    put("showShadow", theme.showShadow)
                    put("showDivider", theme.showDivider)
                    put("showSeconds", theme.showSeconds)
                    put("showBattery", theme.showBattery)
                    put("dateMode", theme.dateDisplayMode.name)
                }
                array.put(obj)
            }
            return array.toString()
        }

        internal fun decodeCustomThemes(raw: String?): List<UserCustomTheme> {
            if (raw.isNullOrBlank()) return emptyList()
            return try {
                val array = JSONArray(raw)
                buildList(array.length()) {
                    for (i in 0 until array.length()) {
                        val obj = array.optJSONObject(i) ?: continue
                        val id = obj.optString("id")
                        val name = obj.optString("name")
                        if (id.isBlank() || name.isBlank()) continue
                        add(
                            UserCustomTheme(
                                id = id,
                                name = name,
                                clockShape = ClockShape.entries.firstOrNull {
                                    it.name == obj.optString("shape")
                                } ?: ClockShape.SQUIRCLE,
                                customCornerRadiusDp = obj.optInt("radius", 18).coerceIn(0, 36),
                                clockLayoutMode = ClockLayoutMode.entries.firstOrNull {
                                    it.name == obj.optString("layout")
                                } ?: ClockLayoutMode.HORIZONTAL,
                                clockFontStyle = ClockFontStyle.entries.firstOrNull {
                                    it.name == obj.optString("font")
                                } ?: ClockFontStyle.OUTFIT,
                                clockFontWeight = ClockFontWeight.entries.firstOrNull {
                                    it.name == obj.optString("weight")
                                } ?: ClockFontWeight.BOLD,
                                clockScale = obj.optDouble("scale", 0.95).toFloat().coerceIn(0.45f, 2.40f),
                                clockPaddingScale = obj.optDouble("pad", 0.80).toFloat().coerceIn(0.30f, 1.80f),
                                compactMode = obj.optBoolean("compact", false),
                                clockTextColorArgb = obj.optLong("textColor", 0xFFFFFFFFL),
                                clockBackgroundColorArgb = obj.optLong("bgColor", 0xFF0F172AL),
                                gradientEnabled = obj.optBoolean("gradientOn", false),
                                clockGradientColorArgb = obj.optLong("gradientColor", 0xFF1E3A8AL),
                                glowEnabled = obj.optBoolean("glowOn", false),
                                badgeEmoji = obj.optString("badge", ""),
                                customBorderColorArgb = obj.optLong("borderColor", 0xFF38BDF8L),
                                useCustomBorderColor = obj.optBoolean("useBorderColor", false),
                                accentDotColorArgb = obj.optLong("dotColor", 0xFF38BDF8L),
                                showAccentDot = obj.optBoolean("showDot", false),
                                backgroundAlpha = obj.optDouble("bgAlpha", 0.88).toFloat().coerceIn(0f, 1f),
                                transparentBackground = obj.optBoolean("transparent", false),
                                showBorder = obj.optBoolean("showBorder", true),
                                borderWidthDp = obj.optDouble("borderWidth", 1.2).toFloat().coerceIn(0.5f, 3.5f),
                                showShadow = obj.optBoolean("showShadow", true),
                                showDivider = obj.optBoolean("showDivider", true),
                                showSeconds = obj.optBoolean("showSeconds", false),
                                showBattery = obj.optBoolean("showBattery", true),
                                dateDisplayMode = DateDisplayMode.entries.firstOrNull {
                                    it.name == obj.optString("dateMode")
                                } ?: DateDisplayMode.DAY_AND_DATE
                            )
                        )
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }

        internal fun encodeMiniTasks(tasks: List<MiniTaskItem>): String {
            val array = JSONArray()
            tasks.forEach { task ->
                val obj = JSONObject().apply {
                    put("id", task.id)
                    put("text", task.text)
                    put("done", task.done)
                }
                array.put(obj)
            }
            return array.toString()
        }

        internal fun decodeMiniTasks(raw: String?): List<MiniTaskItem> {
            if (raw.isNullOrBlank()) return emptyList()
            return try {
                val array = JSONArray(raw)
                buildList(array.length()) {
                    for (i in 0 until array.length()) {
                        val obj = array.optJSONObject(i) ?: continue
                        val id = obj.optString("id")
                        val text = obj.optString("text")
                        if (id.isNotBlank() && text.isNotBlank()) {
                            add(MiniTaskItem(id = id, text = text, done = obj.optBoolean("done", false)))
                        }
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }

        internal fun encodeQuickControls(actions: List<QuickControlAction>): String {
            return actions.distinct().joinToString(",") { it.name }
        }

        internal fun decodeQuickControls(raw: String?): List<QuickControlAction> {
            if (raw == null) return QuickControlAction.defaultControls
            if (raw.isBlank()) return emptyList()
            return raw.split(",")
                .asSequence()
                .mapNotNull { token ->
                    val trimmed = token.trim()
                    QuickControlAction.entries.firstOrNull { it.name == trimmed }
                }
                .distinct()
                .toList()
        }

        private fun escapeField(value: String): String {
            return buildString(value.length) {
                value.forEach { ch ->
                    when (ch) {
                        '\\' -> append("\\\\")
                        '|' -> append("\\p")
                        '\n' -> append("\\n")
                        '\r' -> append("")
                        else -> append(ch)
                    }
                }
            }
        }

        private fun unescapeField(value: String): String {
            val out = StringBuilder(value.length)
            var i = 0
            while (i < value.length) {
                val ch = value[i]
                if (ch == '\\' && i + 1 < value.length) {
                    when (value[i + 1]) {
                        '\\' -> { out.append('\\'); i += 2; continue }
                        'p' -> { out.append('|'); i += 2; continue }
                        'n' -> { out.append('\n'); i += 2; continue }
                    }
                }
                out.append(ch)
                i++
            }
            return out.toString()
        }

        internal fun encodeCustomMiniApps(apps: List<ShortcutApp>): String {
            return apps.distinctBy { it.packageName }.joinToString("\n") { app ->
                listOf(
                    escapeField(app.packageName),
                    escapeField(app.label),
                    escapeField(app.activityName)
                ).joinToString("|")
            }
        }

        internal fun decodeCustomMiniApps(raw: String?): List<ShortcutApp> {
            if (raw.isNullOrBlank()) return emptyList()
            return raw.split("\n")
                .asSequence()
                .filter { it.isNotBlank() }
                .mapNotNull { line ->
                    val parts = line.split("|")
                    if (parts.isEmpty()) return@mapNotNull null
                    val pkg = unescapeField(parts[0]).trim()
                    if (pkg.isBlank()) return@mapNotNull null
                    val lbl = unescapeField(parts.getOrElse(1) { "" }).trim().ifBlank { pkg }
                    val act = unescapeField(parts.getOrElse(2) { "" }).trim()
                    ShortcutApp(packageName = pkg, label = lbl, activityName = act)
                }
                .distinctBy { it.packageName }
                .toList()
        }
    }
}
