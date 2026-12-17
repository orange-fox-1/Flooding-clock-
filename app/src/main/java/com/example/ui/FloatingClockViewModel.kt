package com.example.ui

import android.app.Application
import android.graphics.drawable.Drawable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.InstalledAppsRepository
import com.example.data.MessageNotificationStore
import com.example.data.SettingsRepository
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
import com.example.model.InstalledAppInfo
import com.example.model.MiniAppType
import com.example.model.QuickControlAction
import com.example.model.ShortcutApp
import com.example.model.ShortcutIconShape
import com.example.model.UserCustomTheme
import com.example.service.FloatingClockService
import com.example.service.OverlayStateHolder
import com.example.util.PermissionUtils
import com.example.util.PrayerTimeCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FloatingClockViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val settingsRepository = SettingsRepository.getInstance(appContext)
    private val appsRepository = InstalledAppsRepository(appContext)

    val settings: StateFlow<ClockSettings> = settingsRepository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ClockSettings()
        )

    val isServiceRunning: StateFlow<Boolean> = OverlayStateHolder.isServiceRunning

    private val _hasOverlayPermission = MutableStateFlow(PermissionUtils.canDrawOverlays(appContext))
    val hasOverlayPermission: StateFlow<Boolean> = _hasOverlayPermission.asStateFlow()

    private val _hasNotificationPermission = MutableStateFlow(PermissionUtils.hasNotificationPermission(appContext))
    val hasNotificationPermission: StateFlow<Boolean> = _hasNotificationPermission.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()

    private val _isLoadingApps = MutableStateFlow(false)
    val isLoadingApps: StateFlow<Boolean> = _isLoadingApps.asStateFlow()

    private val _previewShortcutsExpanded = MutableStateFlow(false)
    val previewShortcutsExpanded: StateFlow<Boolean> = _previewShortcutsExpanded.asStateFlow()

    init {
        loadInstalledApps()
        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { current ->
                MessageNotificationStore.syncDndAndBlocks(
                    dnd = current.messageDndEnabled,
                    blocked = current.blockedMessagePackages
                )
            }
        }
    }

    fun refreshPermissionsAndSyncService() {
        val overlayGranted = PermissionUtils.canDrawOverlays(appContext)
        _hasOverlayPermission.value = overlayGranted
        _hasNotificationPermission.value = PermissionUtils.hasNotificationPermission(appContext)

        viewModelScope.launch {
            val current = settings.value
            if (current.isClockEnabled && overlayGranted && !OverlayStateHolder.isServiceRunning.value) {
                FloatingClockService.start(appContext)
            } else if (!overlayGranted && OverlayStateHolder.isServiceRunning.value) {
                FloatingClockService.stop(appContext)
                settingsRepository.setClockEnabled(false)
            }
        }
    }

    fun loadInstalledApps() {
        if (_isLoadingApps.value) return
        viewModelScope.launch {
            _isLoadingApps.value = true
            _installedApps.value = appsRepository.getLaunchableApps()
            _isLoadingApps.value = false
        }
    }

    fun toggleFloatingClock(enable: Boolean): Boolean {
        if (enable && !PermissionUtils.canDrawOverlays(appContext)) {
            _hasOverlayPermission.value = false
            return false
        }
        viewModelScope.launch {
            settingsRepository.setClockEnabled(enable)
            if (enable) {
                FloatingClockService.start(appContext)
            } else {
                FloatingClockService.stop(appContext)
            }
        }
        return true
    }

    fun togglePreviewShortcuts() {
        _previewShortcutsExpanded.value = !_previewShortcutsExpanded.value
    }

    fun setPositionLocked(locked: Boolean) {
        viewModelScope.launch { settingsRepository.setPositionLocked(locked) }
    }

    fun resetPosition() {
        viewModelScope.launch {
            settingsRepository.resetPosition()
            FloatingClockService.resetPosition(appContext)
        }
    }

    fun applyVisualTheme(theme: ClockVisualTheme) {
        viewModelScope.launch { settingsRepository.applyVisualTheme(theme) }
    }

    fun saveAndApplyCustomTheme(theme: UserCustomTheme) {
        viewModelScope.launch { settingsRepository.saveAndApplyCustomTheme(theme) }
    }

    fun applyCustomTheme(theme: UserCustomTheme) {
        viewModelScope.launch { settingsRepository.applyCustomTheme(theme) }
    }

    fun deleteCustomTheme(themeId: String) {
        viewModelScope.launch { settingsRepository.deleteCustomTheme(themeId) }
    }

    fun setClockScale(scale: Float) {
        viewModelScope.launch { settingsRepository.setClockScale(scale) }
    }

    fun setClockPaddingScale(paddingScale: Float) {
        viewModelScope.launch { settingsRepository.setClockPaddingScale(paddingScale) }
    }

    fun setCompactMode(compact: Boolean) {
        viewModelScope.launch { settingsRepository.setCompactMode(compact) }
    }

    fun setClockShape(shape: ClockShape) {
        viewModelScope.launch { settingsRepository.setClockShape(shape) }
    }

    fun setCustomCornerRadiusDp(radiusDp: Int) {
        viewModelScope.launch { settingsRepository.setCustomCornerRadiusDp(radiusDp) }
    }

    fun setClockLayoutMode(mode: ClockLayoutMode) {
        viewModelScope.launch { settingsRepository.setClockLayoutMode(mode) }
    }

    fun setClockFontStyle(fontStyle: ClockFontStyle) {
        viewModelScope.launch { settingsRepository.setClockFontStyle(fontStyle) }
    }

    fun setClockFontWeight(weight: ClockFontWeight) {
        viewModelScope.launch { settingsRepository.setClockFontWeight(weight) }
    }

    fun setIs24Hour(is24Hour: Boolean) {
        viewModelScope.launch { settingsRepository.setIs24Hour(is24Hour) }
    }

    fun setShowSeconds(show: Boolean) {
        viewModelScope.launch { settingsRepository.setShowSeconds(show) }
    }

    fun setShowAmPm(show: Boolean) {
        viewModelScope.launch { settingsRepository.setShowAmPm(show) }
    }

    fun setDateDisplayMode(mode: DateDisplayMode) {
        viewModelScope.launch { settingsRepository.setDateDisplayMode(mode) }
    }

    fun setShowBattery(show: Boolean) {
        viewModelScope.launch { settingsRepository.setShowBattery(show) }
    }

    fun setShowFps(show: Boolean) {
        viewModelScope.launch { settingsRepository.setShowFps(show) }
    }

    fun setShowNetSpeed(show: Boolean) {
        viewModelScope.launch { settingsRepository.setShowNetSpeed(show) }
    }

    fun setShowBluetoothBadge(show: Boolean) {
        viewModelScope.launch { settingsRepository.setShowBluetoothBadge(show) }
    }

    fun setMessageDndEnabled(enabled: Boolean) {
        MessageNotificationStore.syncDndAndBlocks(enabled, settings.value.blockedMessagePackages)
        viewModelScope.launch { settingsRepository.setMessageDndEnabled(enabled) }
    }

    fun toggleBlockedMessagePackage(packageName: String) {
        if (packageName.isBlank()) return
        val current = settings.value.blockedMessagePackages
        val next = if (packageName in current) current - packageName else current + packageName
        MessageNotificationStore.syncDndAndBlocks(settings.value.messageDndEnabled, next)
        if (packageName in next) {
            MessageNotificationStore.removeByPackage(packageName)
        }
        viewModelScope.launch { settingsRepository.setBlockedMessagePackages(next) }
    }

    fun clearBlockedMessagePackages() {
        MessageNotificationStore.syncDndAndBlocks(settings.value.messageDndEnabled, emptySet())
        viewModelScope.launch { settingsRepository.setBlockedMessagePackages(emptySet()) }
    }

    fun setDynamicIslandEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setDynamicIslandEnabled(enabled) }
    }

    fun setDynamicIslandTargetLang(langCode: String) {
        viewModelScope.launch { settingsRepository.setDynamicIslandTargetLang(langCode) }
    }

    fun setCrosshairEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setCrosshairEnabled(enabled) }
    }

    fun setCrosshairStyle(style: CrosshairStyle) {
        viewModelScope.launch { settingsRepository.setCrosshairStyle(style) }
    }

    fun setCrosshairColor(colorArgb: Long) {
        viewModelScope.launch { settingsRepository.setCrosshairColor(colorArgb) }
    }

    fun setCrosshairSizeDp(sizeDp: Int) {
        viewModelScope.launch { settingsRepository.setCrosshairSizeDp(sizeDp) }
    }

    fun setCrosshairStrokeDp(strokeDp: Float) {
        viewModelScope.launch { settingsRepository.setCrosshairStrokeDp(strokeDp) }
    }

    fun setCrosshairAlpha(alpha: Float) {
        viewModelScope.launch { settingsRepository.setCrosshairAlpha(alpha) }
    }

    fun setPrayerReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setPrayerReminderEnabled(enabled)
            if (enabled) {
                refreshPrayerLocationIfPermitted()
            }
        }
    }

    fun setPrayerLeadMinutes(minutes: Int) {
        viewModelScope.launch { settingsRepository.setPrayerLeadMinutes(minutes) }
    }

    fun setPrayerAlwaysShowNext(alwaysShow: Boolean) {
        viewModelScope.launch { settingsRepository.setPrayerAlwaysShowNext(alwaysShow) }
    }

    fun setPrayerMethodIndex(methodIndex: Int) {
        viewModelScope.launch { settingsRepository.setPrayerMethodIndex(methodIndex) }
    }

    fun refreshPrayerLocationIfPermitted(): Boolean {
        val detected = PrayerTimeCalculator.tryGetBestLocation(appContext) ?: return false
        viewModelScope.launch {
            settingsRepository.setPrayerLocation(
                latitude = detected.latitude,
                longitude = detected.longitude,
                cityLabel = detected.cityLabel
            )
        }
        return true
    }

    fun addQuickControl(action: QuickControlAction) {
        viewModelScope.launch {
            val current = settings.value.quickControls
            if (!current.contains(action)) {
                settingsRepository.setQuickControls(current + action)
            }
        }
    }

    fun removeQuickControl(action: QuickControlAction) {
        viewModelScope.launch {
            val updated = settings.value.quickControls.filterNot { it == action }
            settingsRepository.setQuickControls(updated)
        }
    }

    fun moveQuickControl(index: Int, delta: Int) {
        viewModelScope.launch {
            val list = settings.value.quickControls.toMutableList()
            val target = index + delta
            if (index !in list.indices || target !in list.indices) return@launch
            val item = list.removeAt(index)
            list.add(target, item)
            settingsRepository.setQuickControls(list)
        }
    }

    fun resetQuickControls() {
        viewModelScope.launch {
            settingsRepository.resetQuickControls()
        }
    }

    fun addCustomMiniApp(app: InstalledAppInfo) {
        viewModelScope.launch {
            settingsRepository.addCustomMiniApp(
                ShortcutApp(
                    packageName = app.packageName,
                    label = app.label,
                    activityName = app.activityName
                )
            )
        }
    }

    fun removeCustomMiniApp(packageName: String) {
        viewModelScope.launch {
            settingsRepository.removeCustomMiniApp(packageName)
        }
    }

    fun setShowDivider(show: Boolean) {
        viewModelScope.launch { settingsRepository.setShowDivider(show) }
    }

    fun setShowExpandArrow(show: Boolean) {
        viewModelScope.launch { settingsRepository.setShowExpandArrow(show) }
    }

    fun setShowBorder(show: Boolean) {
        viewModelScope.launch { settingsRepository.setShowBorder(show) }
    }

    fun setBorderWidthDp(widthDp: Float) {
        viewModelScope.launch { settingsRepository.setBorderWidthDp(widthDp) }
    }

    fun setShowShadow(show: Boolean) {
        viewModelScope.launch { settingsRepository.setShowShadow(show) }
    }

    fun setClockTextColor(colorArgb: Long) {
        viewModelScope.launch { settingsRepository.setClockTextColor(colorArgb) }
    }

    fun setBackgroundColor(colorArgb: Long) {
        viewModelScope.launch { settingsRepository.setBackgroundColor(colorArgb) }
    }

    fun setGradient(enabled: Boolean, colorArgb: Long? = null) {
        viewModelScope.launch { settingsRepository.setGradient(enabled, colorArgb) }
    }

    fun setGlowEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setGlowEnabled(enabled) }
    }

    fun setBadgeEmoji(emoji: String) {
        viewModelScope.launch { settingsRepository.setBadgeEmoji(emoji) }
    }

    fun setBackgroundAlpha(alpha: Float) {
        viewModelScope.launch { settingsRepository.setBackgroundAlpha(alpha) }
    }

    fun setTransparentBackground(transparent: Boolean) {
        viewModelScope.launch { settingsRepository.setTransparentBackground(transparent) }
    }

    fun setOverallAlpha(alpha: Float) {
        viewModelScope.launch { settingsRepository.setOverallAlpha(alpha) }
    }

    fun setGhostModeEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setGhostModeEnabled(enabled) }
    }

    fun setHourlyChimeEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setHourlyChimeEnabled(enabled) }
    }

    fun setPulseColonEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setPulseColonEnabled(enabled) }
    }

    fun setHapticFeedbackEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setHapticFeedbackEnabled(enabled) }
    }

    fun setAutoHideInLandscape(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoHideInLandscape(enabled) }
    }

    fun openMiniApp(appType: MiniAppType): Boolean {
        if (!PermissionUtils.canDrawOverlays(appContext)) {
            _hasOverlayPermission.value = false
            return false
        }
        FloatingClockService.openMiniApp(appContext, appType)
        return true
    }

    fun openCustomMiniApp(app: ShortcutApp): Boolean {
        if (!PermissionUtils.canDrawOverlays(appContext)) {
            _hasOverlayPermission.value = false
            return false
        }
        FloatingClockService.openCustomMiniApp(appContext, app.packageName)
        return true
    }

    fun setShortcutsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShortcutsEnabled(enabled) }
    }

    fun setLaunchInFreeformMode(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setLaunchInFreeformMode(enabled) }
    }

    fun setFreeformWindowSize(size: FreeformWindowSize) {
        viewModelScope.launch { settingsRepository.setFreeformWindowSize(size) }
    }

    fun setFocusTimerMinutes(minutes: Int) {
        viewModelScope.launch { settingsRepository.setFocusTimerMinutes(minutes) }
    }

    fun startFocusTimerOverlay(minutes: Int): Boolean {
        if (!PermissionUtils.canDrawOverlays(appContext)) {
            _hasOverlayPermission.value = false
            return false
        }
        viewModelScope.launch {
            settingsRepository.setFocusTimerMinutes(minutes)
            settingsRepository.setClockEnabled(true)
            FloatingClockService.startFocusTimer(appContext, minutes)
        }
        return true
    }

    fun setShortcutIconShape(shape: ShortcutIconShape) {
        viewModelScope.launch { settingsRepository.setShortcutIconShape(shape) }
    }

    fun setShortcutIconSizeDp(sizeDp: Int) {
        viewModelScope.launch { settingsRepository.setShortcutIconSizeDp(sizeDp) }
    }

    fun setTapClockTogglesShortcuts(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setTapClockTogglesShortcuts(enabled) }
    }

    fun setAutoCollapseShortcuts(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoCollapseShortcuts(enabled) }
    }

    fun setAutoStartOnBoot(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoStartOnBoot(enabled) }
    }

    fun setSnapToEdge(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setSnapToEdge(enabled) }
    }

    fun setAppThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { settingsRepository.setAppThemeMode(mode) }
    }

    fun toggleShortcutApp(app: InstalledAppInfo) {
        viewModelScope.launch {
            val current = settings.value.shortcuts.toMutableList()
            val existingIdx = current.indexOfFirst { it.packageName == app.packageName }
            if (existingIdx >= 0) {
                current.removeAt(existingIdx)
            } else {
                current.add(
                    ShortcutApp(
                        packageName = app.packageName,
                        label = app.label,
                        activityName = app.activityName
                    )
                )
            }
            settingsRepository.setShortcuts(current)
        }
    }

    fun removeShortcut(packageName: String) {
        viewModelScope.launch {
            val updated = settings.value.shortcuts.filterNot { it.packageName == packageName }
            settingsRepository.setShortcuts(updated)
        }
    }

    fun moveShortcut(index: Int, delta: Int) {
        viewModelScope.launch {
            val list = settings.value.shortcuts.toMutableList()
            val targetIndex = index + delta
            if (index !in list.indices || targetIndex !in list.indices) return@launch
            val item = list.removeAt(index)
            list.add(targetIndex, item)
            settingsRepository.setShortcuts(list)
        }
    }

    fun resetVisualSettings() {
        viewModelScope.launch {
            settingsRepository.resetVisualAndBehaviorSettings()
            FloatingClockService.resetPosition(appContext)
        }
    }

    fun resolveAppIcon(packageName: String): Drawable? {
        return appsRepository.loadAppIcon(packageName)
    }

    fun launchShortcut(shortcut: ShortcutApp, forceFreeform: Boolean = false): Boolean {
        val current = settings.value
        return appsRepository.launchShortcut(
            shortcut = shortcut,
            freeformMode = forceFreeform || current.launchInFreeformMode,
            windowSize = current.freeformWindowSize
        )
    }
}
