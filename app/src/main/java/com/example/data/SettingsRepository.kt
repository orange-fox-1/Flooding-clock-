package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppThemeMode
import com.example.model.ClockLayoutMode
import com.example.model.ClockSettings
import com.example.model.ClockShape
import com.example.model.DateDisplayMode
import com.example.model.ShortcutApp
import com.example.model.ShortcutIconShape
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
        val POSITION_X = intPreferencesKey("position_x")
        val POSITION_Y = intPreferencesKey("position_y")
        val CLOCK_SCALE = floatPreferencesKey("clock_scale")
        val CLOCK_PADDING_SCALE = floatPreferencesKey("clock_padding_scale")
        val CLOCK_SHAPE = stringPreferencesKey("clock_shape")
        val CUSTOM_CORNER_RADIUS_DP = intPreferencesKey("custom_corner_radius_dp")
        val CLOCK_LAYOUT_MODE = stringPreferencesKey("clock_layout_mode")
        val IS_24_HOUR = booleanPreferencesKey("is_24_hour")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val SHOW_AM_PM = booleanPreferencesKey("show_am_pm")
        val DATE_DISPLAY_MODE = stringPreferencesKey("date_display_mode")
        val SHOW_DATE_LEGACY = booleanPreferencesKey("show_date")
        val SHOW_DIVIDER = booleanPreferencesKey("show_divider")
        val SHOW_EXPAND_ARROW = booleanPreferencesKey("show_expand_arrow")
        val SHOW_BORDER = booleanPreferencesKey("show_border")
        val BORDER_WIDTH_DP = floatPreferencesKey("border_width_dp")
        val SHOW_SHADOW = booleanPreferencesKey("show_shadow")
        val CLOCK_TEXT_COLOR = longPreferencesKey("clock_text_color")
        val CLOCK_BG_COLOR = longPreferencesKey("clock_bg_color")
        val BACKGROUND_ALPHA = floatPreferencesKey("background_alpha")
        val TRANSPARENT_BG = booleanPreferencesKey("transparent_bg")
        val OVERALL_ALPHA = floatPreferencesKey("overall_alpha")
        val SHORTCUTS_ENABLED = booleanPreferencesKey("shortcuts_enabled")
        val SHORTCUT_ICON_SHAPE = stringPreferencesKey("shortcut_icon_shape")
        val SHORTCUT_ICON_SIZE_DP = intPreferencesKey("shortcut_icon_size_dp")
        val TAP_CLOCK_TOGGLES_SHORTCUTS = booleanPreferencesKey("tap_clock_toggles_shortcuts")
        val AUTO_COLLAPSE_SHORTCUTS = booleanPreferencesKey("auto_collapse_shortcuts")
        val AUTO_START_ON_BOOT = booleanPreferencesKey("auto_start_on_boot")
        val SNAP_TO_EDGE = booleanPreferencesKey("snap_to_edge")
        val APP_THEME_MODE = stringPreferencesKey("app_theme_mode")
        val SHORTCUTS_JSON = stringPreferencesKey("shortcuts_json")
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
                positionX = prefs[Keys.POSITION_X] ?: -1,
                positionY = prefs[Keys.POSITION_Y] ?: 180,
                clockScale = (prefs[Keys.CLOCK_SCALE] ?: 1.0f).coerceIn(0.50f, 2.40f),
                clockPaddingScale = (prefs[Keys.CLOCK_PADDING_SCALE] ?: 1.0f).coerceIn(0.45f, 1.80f),
                clockShape = parseEnum(prefs[Keys.CLOCK_SHAPE], ClockShape.ROUNDED),
                customCornerRadiusDp = (prefs[Keys.CUSTOM_CORNER_RADIUS_DP] ?: 18).coerceIn(0, 36),
                clockLayoutMode = parseEnum(prefs[Keys.CLOCK_LAYOUT_MODE], ClockLayoutMode.HORIZONTAL),
                is24Hour = prefs[Keys.IS_24_HOUR] ?: true,
                showSeconds = prefs[Keys.SHOW_SECONDS] ?: false,
                showAmPm = prefs[Keys.SHOW_AM_PM] ?: true,
                dateDisplayMode = dateMode,
                showDivider = prefs[Keys.SHOW_DIVIDER] ?: true,
                showExpandArrow = prefs[Keys.SHOW_EXPAND_ARROW] ?: true,
                showBorder = prefs[Keys.SHOW_BORDER] ?: true,
                borderWidthDp = (prefs[Keys.BORDER_WIDTH_DP] ?: 1.0f).coerceIn(0.5f, 3.5f),
                showShadow = prefs[Keys.SHOW_SHADOW] ?: true,
                clockTextColorArgb = prefs[Keys.CLOCK_TEXT_COLOR] ?: 0xFFFFFFFFL,
                clockBackgroundColorArgb = prefs[Keys.CLOCK_BG_COLOR] ?: 0xFF0F172A,
                backgroundAlpha = (prefs[Keys.BACKGROUND_ALPHA] ?: 0.84f).coerceIn(0f, 1f),
                transparentBackground = prefs[Keys.TRANSPARENT_BG] ?: false,
                overallAlpha = (prefs[Keys.OVERALL_ALPHA] ?: 1.0f).coerceIn(0.25f, 1.0f),
                shortcutsEnabled = prefs[Keys.SHORTCUTS_ENABLED] ?: true,
                shortcutIconShape = parseEnum(prefs[Keys.SHORTCUT_ICON_SHAPE], ShortcutIconShape.SQUIRCLE),
                shortcutIconSizeDp = (prefs[Keys.SHORTCUT_ICON_SIZE_DP] ?: 40).coerceIn(28, 60),
                tapClockTogglesShortcuts = prefs[Keys.TAP_CLOCK_TOGGLES_SHORTCUTS] ?: true,
                autoCollapseShortcuts = prefs[Keys.AUTO_COLLAPSE_SHORTCUTS] ?: true,
                autoStartOnBoot = prefs[Keys.AUTO_START_ON_BOOT] ?: false,
                snapToEdge = prefs[Keys.SNAP_TO_EDGE] ?: false,
                appThemeMode = parseEnum(prefs[Keys.APP_THEME_MODE], AppThemeMode.SYSTEM),
                shortcuts = decodeShortcuts(prefs[Keys.SHORTCUTS_JSON])
            )
        }

    suspend fun setClockEnabled(enabled: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.IS_CLOCK_ENABLED] = enabled }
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
            it[Keys.CLOCK_SCALE] = scale.coerceIn(0.50f, 2.40f)
        }
    }

    suspend fun setClockPaddingScale(paddingScale: Float) {
        context.floatingClockDataStore.edit {
            it[Keys.CLOCK_PADDING_SCALE] = paddingScale.coerceIn(0.45f, 1.80f)
        }
    }

    suspend fun setClockShape(shape: ClockShape) {
        context.floatingClockDataStore.edit { it[Keys.CLOCK_SHAPE] = shape.name }
    }

    suspend fun setCustomCornerRadiusDp(radiusDp: Int) {
        context.floatingClockDataStore.edit {
            it[Keys.CUSTOM_CORNER_RADIUS_DP] = radiusDp.coerceIn(0, 36)
        }
    }

    suspend fun setClockLayoutMode(mode: ClockLayoutMode) {
        context.floatingClockDataStore.edit { it[Keys.CLOCK_LAYOUT_MODE] = mode.name }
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
        context.floatingClockDataStore.edit { it[Keys.CLOCK_TEXT_COLOR] = colorArgb }
    }

    suspend fun setBackgroundColor(colorArgb: Long) {
        context.floatingClockDataStore.edit { it[Keys.CLOCK_BG_COLOR] = colorArgb }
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

    suspend fun setShortcutsEnabled(enabled: Boolean) {
        context.floatingClockDataStore.edit { it[Keys.SHORTCUTS_ENABLED] = enabled }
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

    suspend fun resetVisualAndBehaviorSettings() {
        context.floatingClockDataStore.edit { prefs ->
            prefs[Keys.POSITION_X] = -1
            prefs[Keys.POSITION_Y] = 180
            prefs[Keys.CLOCK_SCALE] = 1.0f
            prefs[Keys.CLOCK_PADDING_SCALE] = 1.0f
            prefs[Keys.CLOCK_SHAPE] = ClockShape.ROUNDED.name
            prefs[Keys.CUSTOM_CORNER_RADIUS_DP] = 18
            prefs[Keys.CLOCK_LAYOUT_MODE] = ClockLayoutMode.HORIZONTAL.name
            prefs[Keys.IS_24_HOUR] = true
            prefs[Keys.SHOW_SECONDS] = false
            prefs[Keys.SHOW_AM_PM] = true
            prefs[Keys.DATE_DISPLAY_MODE] = DateDisplayMode.DAY_AND_DATE.name
            prefs[Keys.SHOW_DATE_LEGACY] = true
            prefs[Keys.SHOW_DIVIDER] = true
            prefs[Keys.SHOW_EXPAND_ARROW] = true
            prefs[Keys.SHOW_BORDER] = true
            prefs[Keys.BORDER_WIDTH_DP] = 1.0f
            prefs[Keys.SHOW_SHADOW] = true
            prefs[Keys.CLOCK_TEXT_COLOR] = 0xFFFFFFFFL
            prefs[Keys.CLOCK_BG_COLOR] = 0xFF0F172A
            prefs[Keys.BACKGROUND_ALPHA] = 0.84f
            prefs[Keys.TRANSPARENT_BG] = false
            prefs[Keys.OVERALL_ALPHA] = 1.0f
            prefs[Keys.SHORTCUTS_ENABLED] = true
            prefs[Keys.SHORTCUT_ICON_SHAPE] = ShortcutIconShape.SQUIRCLE.name
            prefs[Keys.SHORTCUT_ICON_SIZE_DP] = 40
            prefs[Keys.TAP_CLOCK_TOGGLES_SHORTCUTS] = true
            prefs[Keys.AUTO_COLLAPSE_SHORTCUTS] = true
            prefs[Keys.SNAP_TO_EDGE] = false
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
    }
}
