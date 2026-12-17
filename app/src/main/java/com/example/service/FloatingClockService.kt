package com.example.service

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.view.inputmethod.InputMethodManager
import android.widget.FrameLayout
import android.widget.Toast
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.R
import com.example.data.ClipboardHistoryStore
import com.example.data.InstalledAppsRepository
import com.example.data.MessageNotificationStore
import com.example.data.SettingsRepository
import com.example.model.ClockFontStyle
import com.example.model.ClockSettings
import com.example.model.ClockShape
import com.example.model.FloatingWidgetMode
import com.example.model.MiniAppType
import com.example.model.ShortcutApp
import com.example.ui.components.CrosshairCanvasOverlay
import com.example.ui.components.DynamicIslandNotification
import com.example.ui.components.FloatingClockPill
import com.example.ui.components.FloatingMiniWindow
import com.example.ui.components.rememberTtsHelper
import com.example.ui.components.speakText
import com.example.util.GoogleTranslateClient
import com.example.util.MediaBluetoothHelper
import com.example.util.PermissionUtils
import com.example.util.rememberLiveBatteryStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.hypot
import kotlin.math.roundToInt

class FloatingClockService : Service(), LifecycleOwner, SavedStateRegistryOwner, ViewModelStoreOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry
    override val viewModelStore: ViewModelStore get() = store

    private lateinit var windowManager: WindowManager
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var appsRepository: InstalledAppsRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var overlayRoot: OverlayDragFrameLayout? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var miniWindowRoot: FrameLayout? = null
    private var miniWindowParams: WindowManager.LayoutParams? = null
    private var crosshairRoot: FrameLayout? = null
    private var latestSettings: ClockSettings = ClockSettings()
    private val timeRefreshSignal = MutableStateFlow(System.currentTimeMillis())
    private val focusLaunchSignal = MutableStateFlow<Pair<Int, Long>?>(null)
    private val miniAppSignal = MutableStateFlow(MiniAppType.CALCULATOR)
    private val customMiniAppPkgSignal = MutableStateFlow<String?>(null)
    private val miniWindowRestoreSignal = MutableStateFlow(0L)
    private var lastSavedExpandedWidth = 0
    private var lastSavedExpandedHeight = 0

    private val timeBroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            timeRefreshSignal.value = System.currentTimeMillis()
        }
    }

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        settingsRepository = SettingsRepository.getInstance(this)
        appsRepository = InstalledAppsRepository(this)

        createNotificationChannel()
        startForegroundCompat(isLocked = false)

        registerTimeReceivers()
        ClipboardHistoryStore.startListening(this)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        OverlayStateHolder.setServiceRunning(true)

        serviceScope.launch {
            settingsRepository.settingsFlow.collect { settings ->
                val lockChanged = latestSettings.isPositionLocked != settings.isPositionLocked
                val wasUnsetX = latestSettings.positionX != settings.positionX && settings.positionX == -1
                latestSettings = settings
                MessageNotificationStore.syncDndAndBlocks(
                    dnd = settings.messageDndEnabled,
                    blocked = settings.blockedMessagePackages
                )

                if (lockChanged) {
                    updateNotification(settings.isPositionLocked)
                }

                if (settings.crosshairEnabled && PermissionUtils.canDrawOverlays(this@FloatingClockService)) {
                    if (crosshairRoot == null) {
                        attachCrosshairOverlay()
                    }
                } else if (crosshairRoot != null) {
                    detachCrosshairOverlay()
                }

                if (settings.isClockEnabled) {
                    if (overlayRoot == null && PermissionUtils.canDrawOverlays(this@FloatingClockService)) {
                        attachOverlayWindow(settings)
                    } else if (wasUnsetX) {
                        centerOverlayPosition()
                    }
                    updateOverlayOrientationVisibility(settings, resources.configuration.orientation)
                } else {
                    if (overlayRoot != null) {
                        detachOverlayWindow()
                    }
                    if (miniWindowRoot == null && crosshairRoot == null) {
                        stopSelf()
                    }
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                serviceScope.launch {
                    settingsRepository.setClockEnabled(false)
                    detachMiniWindow()
                    stopSelf()
                }
                return START_NOT_STICKY
            }
            ACTION_TOGGLE_LOCK -> {
                serviceScope.launch {
                    val nextLocked = !latestSettings.isPositionLocked
                    settingsRepository.setPositionLocked(nextLocked)
                }
            }
            ACTION_RESET_POSITION -> {
                serviceScope.launch {
                    settingsRepository.resetPosition()
                    centerOverlayPosition()
                }
            }
            ACTION_START_FOCUS_TIMER -> {
                if (!PermissionUtils.canDrawOverlays(this)) {
                    serviceScope.launch {
                        settingsRepository.setClockEnabled(false)
                        stopSelf()
                    }
                    return START_NOT_STICKY
                }
                val mins = intent.getIntExtra(EXTRA_FOCUS_MINUTES, 25).coerceIn(1, 120)
                focusLaunchSignal.value = mins to System.currentTimeMillis()
            }
            ACTION_OPEN_MINI_APP -> {
                if (!PermissionUtils.canDrawOverlays(this)) {
                    return START_NOT_STICKY
                }
                val typeName = intent.getStringExtra(EXTRA_MINI_APP_TYPE)
                val appType = MiniAppType.entries.firstOrNull { it.name == typeName } ?: MiniAppType.CALCULATOR
                openOrSwitchMiniWindow(appType, customPackage = null)
            }
            ACTION_OPEN_CUSTOM_MINI_APP -> {
                if (!PermissionUtils.canDrawOverlays(this)) {
                    return START_NOT_STICKY
                }
                val pkg = intent.getStringExtra(EXTRA_CUSTOM_MINI_PACKAGE)?.takeIf { it.isNotBlank() }
                openOrSwitchMiniWindow(MiniAppType.FREEFORM_APPS, customPackage = pkg)
            }
            else -> {
                if (!PermissionUtils.canDrawOverlays(this)) {
                    serviceScope.launch {
                        settingsRepository.setClockEnabled(false)
                        stopSelf()
                    }
                    return START_NOT_STICKY
                }
            }
        }
        return START_STICKY
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        updateOverlayOrientationVisibility(latestSettings, newConfig.orientation)
        clampOverlayWithinBounds()
        clampMiniWindowWithinBounds()
    }

    override fun onDestroy() {
        OverlayStateHolder.setServiceRunning(false)
        ClipboardHistoryStore.stopListening()
        runCatching { unregisterReceiver(timeBroadcastReceiver) }
        detachOverlayWindow()
        detachMiniWindow()
        detachCrosshairOverlay()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun attachOverlayWindow(initialSettings: ClockSettings) {
        if (!PermissionUtils.canDrawOverlays(this) || overlayRoot != null) return

        val screenWidth = resources.displayMetrics.widthPixels
        val screenHeight = resources.displayMetrics.heightPixels

        val initialX = if (initialSettings.positionX < 0) {
            (screenWidth / 2 - 140).coerceAtLeast(16)
        } else {
            initialSettings.positionX.coerceIn(0, (screenWidth - 120).coerceAtLeast(0))
        }
        val initialY = initialSettings.positionY.coerceIn(0, (screenHeight - 120).coerceAtLeast(0))

        val windowType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            windowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = initialX
            y = initialY
        }

        val container = OverlayDragFrameLayout(
            context = this,
            isLockedProvider = { latestSettings.isPositionLocked },
            onDragMove = { newX, newY ->
                params.x = newX
                params.y = newY
                runCatching {
                    windowManager.updateViewLayout(overlayRoot, params)
                }
            },
            onDragFinish = { currentX, currentY ->
                val targetX = if (latestSettings.snapToEdge) {
                    val width = overlayRoot?.width?.takeIf { it > 0 } ?: 240
                    val maxX = (resources.displayMetrics.widthPixels - width).coerceAtLeast(0)
                    val margin = (12 * resources.displayMetrics.density).roundToInt()
                    val center = currentX + width / 2
                    if (center < resources.displayMetrics.widthPixels / 2) {
                        margin.coerceAtMost(maxX)
                    } else {
                        (maxX - margin).coerceAtLeast(0)
                    }
                } else {
                    currentX
                }

                if (targetX != currentX) {
                    animateHorizontalSnap(params, currentX, targetX)
                }
                serviceScope.launch {
                    settingsRepository.updatePosition(targetX, currentY)
                }
            },
            paramsProvider = { params },
            maxBoundsProvider = {
                val w = overlayRoot?.width?.takeIf { it > 0 } ?: 200
                val h = overlayRoot?.height?.takeIf { it > 0 } ?: 100
                val maxX = (resources.displayMetrics.widthPixels - w).coerceAtLeast(0)
                val maxY = (resources.displayMetrics.heightPixels - h).coerceAtLeast(0)
                maxX to maxY
            }
        )

        val composeView = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setViewTreeLifecycleOwner(this@FloatingClockService)
            setViewTreeSavedStateRegistryOwner(this@FloatingClockService)
            setViewTreeViewModelStoreOwner(this@FloatingClockService)
            setContent {
                val settings by settingsRepository.settingsFlow.collectAsState(initial = initialSettings)
                val externalTick by timeRefreshSignal.collectAsState()
                val externalFocusLaunch by focusLaunchSignal.collectAsState()
                val batteryStatus = rememberLiveBatteryStatus()
                val incomingMessages by MessageNotificationStore.messages.collectAsState()
                val (ttsReady, tts) = rememberTtsHelper()
                val serviceStartMs = remember { System.currentTimeMillis() }
                var lastIslandMsgId by remember { mutableStateOf<String?>(null) }
                var activeIslandMsg by remember { mutableStateOf<DynamicIslandNotification?>(null) }

                var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
                var shortcutsExpanded by remember { mutableStateOf(false) }
                var quickEditExpanded by remember { mutableStateOf(false) }
                var widgetMode by remember { mutableStateOf(FloatingWidgetMode.CLOCK) }
                var stopwatchRunning by remember { mutableStateOf(false) }
                var stopwatchAccumulatedMs by remember { mutableLongStateOf(0L) }
                var stopwatchStartAtMs by remember { mutableLongStateOf(0L) }
                var stopwatchDisplayMs by remember { mutableLongStateOf(0L) }
                var focusRunning by remember { mutableStateOf(false) }
                var focusFinished by remember { mutableStateOf(false) }
                var focusRemainingMs by remember {
                    mutableLongStateOf(initialSettings.focusTimerMinutes * 60_000L)
                }
                var focusEndAtMs by remember { mutableLongStateOf(0L) }

                LaunchedEffect(
                    incomingMessages,
                    settings.dynamicIslandEnabled,
                    settings.dynamicIslandTargetLang,
                    settings.messageDndEnabled,
                    settings.blockedMessagePackages
                ) {
                    if (!settings.dynamicIslandEnabled || settings.messageDndEnabled) {
                        activeIslandMsg = null
                        return@LaunchedEffect
                    }
                    val newest = incomingMessages.firstOrNull {
                        it.packageName !in settings.blockedMessagePackages
                    } ?: return@LaunchedEffect
                    if (newest.timestampMs >= serviceStartMs - 1_500L && newest.id != lastIslandMsgId) {
                        lastIslandMsgId = newest.id
                        activeIslandMsg = DynamicIslandNotification(
                            id = newest.id,
                            appLabel = newest.appName,
                            packageName = newest.packageName,
                            sender = newest.sender,
                            originalText = newest.body,
                            translatedText = null
                        )
                        val translated = GoogleTranslateClient.translate(
                            text = newest.body,
                            sourceLang = "auto",
                            targetLang = settings.dynamicIslandTargetLang
                        ).getOrNull()?.translatedText
                        if (activeIslandMsg?.id == newest.id && !translated.isNullOrBlank()) {
                            activeIslandMsg = activeIslandMsg?.copy(translatedText = translated)
                        }
                    }
                }

                LaunchedEffect(activeIslandMsg?.id) {
                    val currentId = activeIslandMsg?.id ?: return@LaunchedEffect
                    delay(8_000L)
                    if (activeIslandMsg?.id == currentId) {
                        activeIslandMsg = null
                    }
                }

                LaunchedEffect(externalTick) {
                    currentTimeMillis = System.currentTimeMillis()
                }

                LaunchedEffect(externalFocusLaunch) {
                    externalFocusLaunch?.let { (mins, _) ->
                        val totalMs = mins.coerceIn(1, 120) * 60_000L
                        widgetMode = FloatingWidgetMode.FOCUS_TIMER
                        stopwatchRunning = false
                        shortcutsExpanded = false
                        quickEditExpanded = false
                        focusFinished = false
                        focusRemainingMs = totalMs
                        focusEndAtMs = System.currentTimeMillis() + totalMs
                        focusRunning = true
                    }
                }

                LaunchedEffect(settings.showSeconds, settings.pulseColonEnabled, settings.hourlyChimeEnabled) {
                    var lastHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                    while (true) {
                        val now = System.currentTimeMillis()
                        currentTimeMillis = now
                        val cal = Calendar.getInstance().apply { timeInMillis = now }
                        val hour = cal.get(Calendar.HOUR_OF_DAY)
                        val minute = cal.get(Calendar.MINUTE)
                        if (settings.hourlyChimeEnabled && hour != lastHour && minute == 0) {
                            lastHour = hour
                            triggerHourlyChimePulse()
                        } else if (minute > 0) {
                            lastHour = hour
                        }
                        val needsSecondTick = settings.showSeconds || settings.pulseColonEnabled
                        val interval = if (needsSecondTick) 1_000L else 60_000L
                        val delayMs = interval - (now % interval) + 15L
                        delay(delayMs)
                    }
                }

                LaunchedEffect(stopwatchRunning) {
                    while (stopwatchRunning) {
                        val now = System.currentTimeMillis()
                        stopwatchDisplayMs = stopwatchAccumulatedMs + (now - stopwatchStartAtMs)
                        delay(100L)
                    }
                }

                LaunchedEffect(focusRunning) {
                    while (focusRunning) {
                        val remaining = (focusEndAtMs - System.currentTimeMillis()).coerceAtLeast(0L)
                        focusRemainingMs = remaining
                        if (remaining <= 0L) {
                            focusRunning = false
                            focusFinished = true
                            triggerTimerCompletionFeedback()
                            break
                        }
                        delay(250L)
                    }
                }

                LaunchedEffect(settings.shortcuts.isEmpty(), settings.shortcutsEnabled) {
                    if (settings.shortcuts.isEmpty() || !settings.shortcutsEnabled) {
                        shortcutsExpanded = false
                    }
                }

                FloatingClockPill(
                    settings = settings,
                    currentTimeMillis = currentTimeMillis,
                    batteryStatus = batteryStatus,
                    shortcutsExpanded = shortcutsExpanded,
                    quickEditExpanded = quickEditExpanded,
                    widgetMode = widgetMode,
                    stopwatchRunning = stopwatchRunning,
                    stopwatchElapsedMs = stopwatchDisplayMs,
                    focusRunning = focusRunning,
                    focusRemainingMs = focusRemainingMs,
                    focusFinished = focusFinished,
                    dynamicIslandMessage = activeIslandMsg,
                    onDismissDynamicIsland = { activeIslandMsg = null },
                    onSpeakDynamicIsland = { text -> speakText(tts, ttsReady, text) },
                    onOpenDynamicIslandApp = { pkg ->
                        activeIslandMsg = null
                        if (pkg.isNotBlank()) {
                            appsRepository.launchPackageFreeform(
                                packageName = pkg,
                                windowSize = settings.freeformWindowSize
                            )
                        }
                    },
                    onToggleStopwatchMode = {
                        widgetMode = if (widgetMode == FloatingWidgetMode.STOPWATCH) {
                            stopwatchRunning = false
                            FloatingWidgetMode.CLOCK
                        } else {
                            focusRunning = false
                            shortcutsExpanded = false
                            quickEditExpanded = false
                            FloatingWidgetMode.STOPWATCH
                        }
                    },
                    onResetStopwatch = {
                        stopwatchRunning = false
                        stopwatchAccumulatedMs = 0L
                        stopwatchDisplayMs = 0L
                    },
                    onToggleFocusMode = {
                        if (widgetMode == FloatingWidgetMode.FOCUS_TIMER) {
                            focusRunning = false
                            widgetMode = FloatingWidgetMode.CLOCK
                        } else {
                            stopwatchRunning = false
                            shortcutsExpanded = false
                            quickEditExpanded = false
                            focusFinished = false
                            val totalMs = settings.focusTimerMinutes.coerceIn(1, 120) * 60_000L
                            focusRemainingMs = totalMs
                            focusEndAtMs = System.currentTimeMillis() + totalMs
                            focusRunning = true
                            widgetMode = FloatingWidgetMode.FOCUS_TIMER
                        }
                    },
                    onResetFocusTimer = {
                        focusRunning = false
                        focusFinished = false
                        focusRemainingMs = settings.focusTimerMinutes.coerceIn(1, 120) * 60_000L
                    },
                    onClockClick = {
                        if (quickEditExpanded) {
                            quickEditExpanded = false
                        } else if (widgetMode == FloatingWidgetMode.STOPWATCH) {
                            if (stopwatchRunning) {
                                stopwatchAccumulatedMs += System.currentTimeMillis() - stopwatchStartAtMs
                                stopwatchDisplayMs = stopwatchAccumulatedMs
                                stopwatchRunning = false
                            } else {
                                stopwatchStartAtMs = System.currentTimeMillis()
                                stopwatchRunning = true
                            }
                        } else if (widgetMode == FloatingWidgetMode.FOCUS_TIMER) {
                            if (focusFinished) {
                                focusFinished = false
                                val totalMs = settings.focusTimerMinutes.coerceIn(1, 120) * 60_000L
                                focusRemainingMs = totalMs
                                focusEndAtMs = System.currentTimeMillis() + totalMs
                                focusRunning = true
                            } else if (focusRunning) {
                                focusRemainingMs = (focusEndAtMs - System.currentTimeMillis()).coerceAtLeast(0L)
                                focusRunning = false
                            } else {
                                focusEndAtMs = System.currentTimeMillis() + focusRemainingMs
                                focusRunning = true
                            }
                        } else if (settings.shortcutsEnabled &&
                            settings.tapClockTogglesShortcuts &&
                            settings.shortcuts.isNotEmpty()
                        ) {
                            shortcutsExpanded = !shortcutsExpanded
                        }
                    },
                    onClockLongClick = {
                        quickEditExpanded = !quickEditExpanded
                        if (quickEditExpanded) shortcutsExpanded = false
                    },
                    onQuickScaleDelta = { delta ->
                        serviceScope.launch {
                            settingsRepository.setClockScale(settings.clockScale + delta)
                        }
                    },
                    onQuickCycleShape = {
                        val shapes = ClockShape.entries
                        val next = shapes[(shapes.indexOf(settings.clockShape) + 1) % shapes.size]
                        serviceScope.launch {
                            settingsRepository.setClockShape(next)
                        }
                    },
                    onQuickCycleFont = {
                        val fonts = ClockFontStyle.entries
                        val next = fonts[(fonts.indexOf(settings.clockFontStyle) + 1) % fonts.size]
                        serviceScope.launch {
                            settingsRepository.setClockFontStyle(next)
                        }
                    },
                    onQuickToggleGlow = {
                        serviceScope.launch {
                            settingsRepository.setGlowEnabled(!settings.glowEnabled)
                        }
                    },
                    onQuickToggleSeconds = {
                        serviceScope.launch {
                            settingsRepository.setShowSeconds(!settings.showSeconds)
                        }
                    },
                    onQuickToggleTransparentBg = {
                        serviceScope.launch {
                            settingsRepository.setTransparentBackground(!settings.transparentBackground)
                        }
                    },
                    onQuickCycleOpacity = {
                        val nextAlpha = when {
                            settings.overallAlpha >= 0.90f -> 0.72f
                            settings.overallAlpha >= 0.65f -> 0.45f
                            else -> 1.0f
                        }
                        serviceScope.launch {
                            settingsRepository.setGhostModeEnabled(false)
                            settingsRepository.setOverallAlpha(nextAlpha)
                        }
                    },
                    onQuickToggleGhost = {
                        serviceScope.launch {
                            settingsRepository.setGhostModeEnabled(!settings.ghostModeEnabled)
                        }
                    },
                    onQuickOpenMiniApp = {
                        quickEditExpanded = false
                        openOrSwitchMiniWindow(miniAppSignal.value)
                    },
                    onQuickOpenFreeform = {
                        quickEditExpanded = false
                        openOrSwitchMiniWindow(MiniAppType.FREEFORM_APPS)
                    },
                    onQuickOpenApp = {
                        quickEditExpanded = false
                        val openIntent = Intent(this@FloatingClockService, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        }
                        runCatching { startActivity(openIntent) }
                    },
                    onQuickToggleLock = {
                        val nextLocked = !settings.isPositionLocked
                        serviceScope.launch {
                            settingsRepository.setPositionLocked(nextLocked)
                        }
                        Toast.makeText(
                            this@FloatingClockService,
                            getString(if (nextLocked) R.string.msg_clock_locked else R.string.msg_clock_unlocked),
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onQuickToggleFps = {
                        serviceScope.launch {
                            settingsRepository.setShowFps(!settings.showFps)
                        }
                    },
                    onQuickToggleNetSpeed = {
                        serviceScope.launch {
                            settingsRepository.setShowNetSpeed(!settings.showNetSpeed)
                        }
                    },
                    onQuickToggleCrosshair = {
                        serviceScope.launch {
                            settingsRepository.setCrosshairEnabled(!settings.crosshairEnabled)
                        }
                    },
                    onQuickTogglePrayer = {
                        serviceScope.launch {
                            settingsRepository.setPrayerReminderEnabled(!settings.prayerReminderEnabled)
                        }
                    },
                    onQuickToggleMediaPlayPause = {
                        MediaBluetoothHelper.togglePlayPause(this@FloatingClockService)
                    },
                    onQuickToggleMessageDnd = {
                        val nextDnd = !settings.messageDndEnabled
                        MessageNotificationStore.syncDndAndBlocks(nextDnd, settings.blockedMessagePackages)
                        serviceScope.launch {
                            settingsRepository.setMessageDndEnabled(nextDnd)
                        }
                    },
                    onQuickHideClock = {
                        serviceScope.launch {
                            settingsRepository.setClockEnabled(false)
                            if (miniWindowRoot == null && crosshairRoot == null) stopSelf()
                        }
                    },
                    onQuickCloseEdit = {
                        quickEditExpanded = false
                    },
                    onAddQuickControl = { action ->
                        serviceScope.launch {
                            val current = settings.quickControls
                            if (!current.contains(action)) {
                                settingsRepository.setQuickControls(current + action)
                            }
                        }
                    },
                    onRemoveQuickControl = { action ->
                        serviceScope.launch {
                            settingsRepository.setQuickControls(
                                settings.quickControls.filterNot { it == action }
                            )
                        }
                    },
                    onResetQuickControls = {
                        serviceScope.launch {
                            settingsRepository.resetQuickControls()
                        }
                    },
                    onShortcutClick = { shortcut ->
                        val launched = appsRepository.launchShortcut(
                            shortcut = shortcut,
                            freeformMode = settings.launchInFreeformMode,
                            windowSize = settings.freeformWindowSize
                        )
                        if (!launched) {
                            Toast.makeText(
                                this@FloatingClockService,
                                getString(R.string.msg_launch_failed, shortcut.label),
                                Toast.LENGTH_SHORT
                            ).show()
                        } else if (settings.autoCollapseShortcuts) {
                            shortcutsExpanded = false
                        }
                    },
                    resolveAppIcon = { pkg -> appsRepository.loadAppIcon(pkg) }
                )
            }
        }

        container.setViewTreeLifecycleOwner(this)
        container.setViewTreeSavedStateRegistryOwner(this)
        container.setViewTreeViewModelStoreOwner(this)
        container.addView(composeView)

        layoutParams = params
        overlayRoot = container

        runCatching {
            windowManager.addView(container, params)
            updateOverlayOrientationVisibility(initialSettings, resources.configuration.orientation)
            if (initialSettings.positionX < 0) {
                container.post { centerOverlayPosition() }
            }
        }.onFailure {
            overlayRoot = null
            layoutParams = null
            stopSelf()
        }
    }

    private fun updateOverlayOrientationVisibility(settings: ClockSettings, orientation: Int) {
        val root = overlayRoot ?: return
        val shouldHide = settings.autoHideInLandscape && orientation == Configuration.ORIENTATION_LANDSCAPE
        val targetVisibility = if (shouldHide) View.GONE else View.VISIBLE
        if (root.visibility != targetVisibility) {
            root.visibility = targetVisibility
        }
    }

    private fun animateHorizontalSnap(
        params: WindowManager.LayoutParams,
        fromX: Int,
        toX: Int
    ) {
        ValueAnimator.ofInt(fromX, toX).apply {
            duration = 180L
            interpolator = DecelerateInterpolator()
            addUpdateListener { animator ->
                val value = animator.animatedValue as Int
                params.x = value
                overlayRoot?.let { view ->
                    if (view.isAttachedToWindow) {
                        runCatching { windowManager.updateViewLayout(view, params) }
                    }
                }
            }
            start()
        }
    }

    private fun centerOverlayPosition() {
        val view = overlayRoot ?: return
        val params = layoutParams ?: return
        val viewW = view.width.takeIf { it > 0 } ?: 260
        val screenW = resources.displayMetrics.widthPixels
        params.x = ((screenW - viewW) / 2).coerceAtLeast(0)
        params.y = (resources.displayMetrics.density * 68).roundToInt()
        if (view.isAttachedToWindow) {
            runCatching { windowManager.updateViewLayout(view, params) }
        }
    }

    private fun clampOverlayWithinBounds() {
        val view = overlayRoot ?: return
        val params = layoutParams ?: return
        val viewW = view.width.takeIf { it > 0 } ?: 200
        val viewH = view.height.takeIf { it > 0 } ?: 100
        val maxX = (resources.displayMetrics.widthPixels - viewW).coerceAtLeast(0)
        val maxY = (resources.displayMetrics.heightPixels - viewH).coerceAtLeast(0)
        params.x = params.x.coerceIn(0, maxX)
        params.y = params.y.coerceIn(0, maxY)
        if (view.isAttachedToWindow) {
            runCatching { windowManager.updateViewLayout(view, params) }
        }
    }

    private fun detachOverlayWindow() {
        val view = overlayRoot
        overlayRoot = null
        layoutParams = null
        if (view != null && view.isAttachedToWindow) {
            runCatching { windowManager.removeViewImmediate(view) }
        }
    }

    private fun registerTimeReceivers() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_SCREEN_ON)
        }
        ContextCompat.registerReceiver(
            this,
            timeBroadcastReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notif_channel_desc)
                setShowBadge(false)
            }
            manager.createNotificationChannel(channel)
        }
    }

    private fun startForegroundCompat(isLocked: Boolean) {
        val notification = buildNotification(isLocked)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun updateNotification(isLocked: Boolean) {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        manager.notify(NOTIFICATION_ID, buildNotification(isLocked))
    }

    private fun buildNotification(isLocked: Boolean): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            this,
            100,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val lockIntent = Intent(this, FloatingClockService::class.java).apply {
            action = ACTION_TOGGLE_LOCK
        }
        val lockPendingIntent = PendingIntent.getService(
            this,
            102,
            lockIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, FloatingClockService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            101,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_clock_notif)
            .setContentTitle(getString(R.string.notif_title))
            .setContentText(getString(R.string.notif_text))
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setContentIntent(openPendingIntent)
            .addAction(
                0,
                getString(if (isLocked) R.string.notif_action_unlock else R.string.notif_action_lock),
                lockPendingIntent
            )
            .addAction(0, getString(R.string.notif_action_settings), openPendingIntent)
            .addAction(0, getString(R.string.notif_action_stop), stopPendingIntent)
            .build()
    }

    private class OverlayDragFrameLayout(
        context: Context,
        private val isLockedProvider: () -> Boolean,
        private val onDragMove: (Int, Int) -> Unit,
        private val onDragFinish: (Int, Int) -> Unit,
        private val paramsProvider: () -> WindowManager.LayoutParams,
        private val maxBoundsProvider: () -> Pair<Int, Int>
    ) : FrameLayout(context) {

        private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop.toFloat()
        private var downRawX = 0f
        private var downRawY = 0f
        private var startX = 0
        private var startY = 0
        private var isDragging = false

        override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
            if (isLockedProvider()) {
                isDragging = false
                return false
            }
            when (ev.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downRawX = ev.rawX
                    downRawY = ev.rawY
                    val params = paramsProvider()
                    startX = params.x
                    startY = params.y
                    isDragging = false
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = ev.rawX - downRawX
                    val dy = ev.rawY - downRawY
                    if (!isDragging && hypot(dx.toDouble(), dy.toDouble()) > touchSlop) {
                        isDragging = true
                        return true
                    }
                }
            }
            return false
        }

        @SuppressLint("ClickableViewAccessibility")
        override fun onTouchEvent(event: MotionEvent): Boolean {
            if (isLockedProvider()) {
                isDragging = false
                return super.onTouchEvent(event)
            }
            when (event.actionMasked) {
                MotionEvent.ACTION_MOVE -> {
                    if (isDragging) {
                        val (maxX, maxY) = maxBoundsProvider()
                        val nextX = (startX + (event.rawX - downRawX)).roundToInt().coerceIn(0, maxX)
                        val nextY = (startY + (event.rawY - downRawY)).roundToInt().coerceIn(0, maxY)
                        onDragMove(nextX, nextY)
                        return true
                    }
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (isDragging) {
                        isDragging = false
                        val params = paramsProvider()
                        onDragFinish(params.x, params.y)
                        return true
                    }
                }
            }
            return super.onTouchEvent(event)
        }
    }

    private fun triggerTimerCompletionFeedback() {
        if (latestSettings.hapticFeedbackEnabled) {
            runCatching {
                val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vm = getSystemService(VibratorManager::class.java)
                    vm?.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    getSystemService(VIBRATOR_SERVICE) as? Vibrator
                }
                if (vibrator?.hasVibrator() == true) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        vibrator.vibrate(
                            VibrationEffect.createWaveform(longArrayOf(0, 180, 120, 260), -1)
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(350L)
                    }
                }
            }
        }
        Toast.makeText(this, getString(R.string.msg_focus_finished), Toast.LENGTH_SHORT).show()
    }

    private fun triggerHourlyChimePulse() {
        if (!latestSettings.hapticFeedbackEnabled) return
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(110L, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(110L)
                }
            }
        }
    }

    private fun openOrSwitchMiniWindow(appType: MiniAppType, customPackage: String? = null) {
        if (!PermissionUtils.canDrawOverlays(this)) return
        miniAppSignal.value = appType
        customMiniAppPkgSignal.value = customPackage
        if (miniWindowRoot != null) {
            miniWindowRestoreSignal.value = System.currentTimeMillis()
            return
        }

        val density = resources.displayMetrics.density
        val screenW = resources.displayMetrics.widthPixels
        val screenH = resources.displayMetrics.heightPixels

        val defaultW = (280 * density).roundToInt().coerceIn(220, (screenW * 0.90f).roundToInt())
        val defaultH = (360 * density).roundToInt().coerceIn(260, (screenH * 0.78f).roundToInt())
        lastSavedExpandedWidth = defaultW
        lastSavedExpandedHeight = defaultH

        val windowType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            defaultW,
            defaultH,
            windowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = ((screenW - defaultW) / 2).coerceAtLeast(16)
            y = ((screenH - defaultH) / 3).coerceAtLeast(80)
        }

        val rootFrame = FrameLayout(this)
        var moveStartX = params.x
        var moveStartY = params.y
        var resizeStartW = params.width
        var resizeStartH = params.height
        var pendingResizeW = params.width
        var pendingResizeH = params.height
        var lastResizeLayoutAtMs = 0L

        val composeView = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setViewTreeLifecycleOwner(this@FloatingClockService)
            setViewTreeSavedStateRegistryOwner(this@FloatingClockService)
            setViewTreeViewModelStoreOwner(this@FloatingClockService)
            setContent {
                val activeApp by miniAppSignal.collectAsState()
                val activeCustomPkg by customMiniAppPkgSignal.collectAsState()
                val restoreTick by miniWindowRestoreSignal.collectAsState()
                val settings by settingsRepository.settingsFlow.collectAsState(initial = latestSettings)
                var isKeyboardFocusable by remember { mutableStateOf(false) }
                var isMinimized by remember { mutableStateOf(false) }
                var windowOpacity by remember { mutableFloatStateOf(1.0f) }

                fun setMiniWindowMinimized(minimize: Boolean) {
                    isMinimized = minimize
                    if (minimize) {
                        isKeyboardFocusable = false
                        updateMiniWindowFocusability(false)
                        if (params.width > 0) lastSavedExpandedWidth = params.width
                        if (params.height > 0) lastSavedExpandedHeight = params.height
                        params.width = WindowManager.LayoutParams.WRAP_CONTENT
                        params.height = WindowManager.LayoutParams.WRAP_CONTENT
                    } else {
                        params.width = lastSavedExpandedWidth.coerceAtLeast((220 * density).roundToInt())
                        params.height = lastSavedExpandedHeight.coerceAtLeast((250 * density).roundToInt())
                    }
                    miniWindowRoot?.let { v ->
                        if (v.isAttachedToWindow) {
                            runCatching { windowManager.updateViewLayout(v, params) }
                        }
                    }
                }

                LaunchedEffect(restoreTick) {
                    if (restoreTick > 0L && isMinimized) {
                        setMiniWindowMinimized(false)
                    }
                }

                FloatingMiniWindow(
                    activeApp = activeApp,
                    activeCustomPackage = activeCustomPkg,
                    settings = settings,
                    noteText = settings.quickNoteText,
                    tasks = settings.miniTasks,
                    showFpsOnClock = settings.showFps,
                    freeformWindowSize = settings.freeformWindowSize,
                    isKeyboardFocusable = isKeyboardFocusable,
                    isMinimized = isMinimized,
                    opacity = windowOpacity,
                    onSelectApp = { nextApp ->
                        miniAppSignal.value = nextApp
                    },
                    onSelectCustomPackage = { nextPkg ->
                        customMiniAppPkgSignal.value = nextPkg
                    },
                    onAddCustomMiniApp = { info ->
                        serviceScope.launch {
                            settingsRepository.addCustomMiniApp(
                                ShortcutApp(
                                    packageName = info.packageName,
                                    label = info.label,
                                    activityName = info.activityName
                                )
                            )
                        }
                    },
                    onRemoveCustomMiniApp = { pkg ->
                        serviceScope.launch {
                            settingsRepository.removeCustomMiniApp(pkg)
                        }
                    },
                    onNoteChange = { text ->
                        serviceScope.launch {
                            settingsRepository.setQuickNoteText(text)
                        }
                    },
                    onTasksChange = { updatedTasks ->
                        serviceScope.launch {
                            settingsRepository.setMiniTasks(updatedTasks)
                        }
                    },
                    onToggleShowFpsOnClock = { show ->
                        serviceScope.launch {
                            settingsRepository.setShowFps(show)
                        }
                    },
                    onCrosshairToggle = { enabled ->
                        serviceScope.launch { settingsRepository.setCrosshairEnabled(enabled) }
                    },
                    onCrosshairStyle = { style ->
                        serviceScope.launch { settingsRepository.setCrosshairStyle(style) }
                    },
                    onCrosshairColor = { color ->
                        serviceScope.launch { settingsRepository.setCrosshairColor(color) }
                    },
                    onCrosshairSize = { sizeDp ->
                        serviceScope.launch { settingsRepository.setCrosshairSizeDp(sizeDp) }
                    },
                    onCrosshairStroke = { strokeDp ->
                        serviceScope.launch { settingsRepository.setCrosshairStrokeDp(strokeDp) }
                    },
                    onCrosshairAlpha = { alpha ->
                        serviceScope.launch { settingsRepository.setCrosshairAlpha(alpha) }
                    },
                    onSelectFreeformWindowSize = { size ->
                        serviceScope.launch {
                            settingsRepository.setFreeformWindowSize(size)
                        }
                    },
                    onLaunchAppFreeform = { app ->
                        val launched = appsRepository.launchPackageFreeform(
                            packageName = app.packageName,
                            activityName = app.activityName,
                            windowSize = settings.freeformWindowSize
                        )
                        if (!launched) {
                            Toast.makeText(
                                this@FloatingClockService,
                                getString(R.string.msg_launch_failed, app.label),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    onLaunchShortcut = { shortcut, forceFreeform ->
                        val launched = appsRepository.launchShortcut(
                            shortcut = shortcut,
                            freeformMode = forceFreeform,
                            windowSize = settings.freeformWindowSize
                        )
                        if (!launched) {
                            Toast.makeText(
                                this@FloatingClockService,
                                getString(R.string.msg_launch_failed, shortcut.label),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    resolveAppIcon = { pkg -> appsRepository.loadAppIcon(pkg) },
                    onToggleMessageDnd = { enabled ->
                        MessageNotificationStore.syncDndAndBlocks(enabled, settings.blockedMessagePackages)
                        serviceScope.launch {
                            settingsRepository.setMessageDndEnabled(enabled)
                        }
                    },
                    onBlockMessagePackage = { pkg ->
                        if (pkg.isNotBlank()) {
                            val nextSet = settings.blockedMessagePackages + pkg
                            MessageNotificationStore.syncDndAndBlocks(settings.messageDndEnabled, nextSet)
                            MessageNotificationStore.removeByPackage(pkg)
                            serviceScope.launch {
                                settingsRepository.setBlockedMessagePackages(nextSet)
                            }
                        }
                    },
                    onUnblockMessagePackage = { pkg ->
                        val nextSet = settings.blockedMessagePackages - pkg
                        MessageNotificationStore.syncDndAndBlocks(settings.messageDndEnabled, nextSet)
                        serviceScope.launch {
                            settingsRepository.setBlockedMessagePackages(nextSet)
                        }
                    },
                    onOpenBlockedAppsSettings = {
                        setMiniWindowMinimized(true)
                        val intent = Intent(this@FloatingClockService, MainActivity::class.java).apply {
                            action = MainActivity.ACTION_OPEN_SETTINGS
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        }
                        runCatching { startActivity(intent) }
                    },
                    onRequestPickPdf = {
                        setMiniWindowMinimized(true)
                        val intent = Intent(this@FloatingClockService, MainActivity::class.java).apply {
                            action = MainActivity.ACTION_PICK_PDF
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        }
                        runCatching { startActivity(intent) }
                    },
                    onOpenBluetoothSettings = {
                        runCatching {
                            startActivity(MediaBluetoothHelper.buildBluetoothSettingsIntent())
                        }
                    },
                    onToggleKeyboardFocus = { focusable ->
                        isKeyboardFocusable = focusable
                        updateMiniWindowFocusability(focusable)
                    },
                    onToggleMinimized = { minimize ->
                        setMiniWindowMinimized(minimize)
                    },
                    onCycleOpacity = {
                        windowOpacity = when {
                            windowOpacity >= 0.95f -> 0.80f
                            windowOpacity >= 0.72f -> 0.56f
                            else -> 1.0f
                        }
                    },
                    onMoveStart = {
                        moveStartX = params.x
                        moveStartY = params.y
                    },
                    onMoveBy = { dx, dy ->
                        val maxW = resources.displayMetrics.widthPixels
                        val maxH = resources.displayMetrics.heightPixels
                        val viewW = miniWindowRoot?.width?.takeIf { it > 0 } ?: 150
                        val viewH = miniWindowRoot?.height?.takeIf { it > 0 } ?: 150
                        val nextX = (moveStartX + dx).coerceIn(0, (maxW - viewW).coerceAtLeast(0))
                        val nextY = (moveStartY + dy).coerceIn(0, (maxH - viewH).coerceAtLeast(0))
                        if (params.x != nextX || params.y != nextY) {
                            params.x = nextX
                            params.y = nextY
                            miniWindowRoot?.let { v ->
                                if (v.isAttachedToWindow) {
                                    runCatching { windowManager.updateViewLayout(v, params) }
                                }
                            }
                        }
                    },
                    onResizeStart = {
                        resizeStartW = params.width
                        resizeStartH = params.height
                        pendingResizeW = params.width
                        pendingResizeH = params.height
                        lastResizeLayoutAtMs = 0L
                    },
                    onResizeBy = { dw, dh ->
                        val minW = (210 * density).roundToInt()
                        val minH = (230 * density).roundToInt()
                        val maxW = (resources.displayMetrics.widthPixels - params.x - 16).coerceAtLeast(minW)
                        val maxH = (resources.displayMetrics.heightPixels - params.y - 24).coerceAtLeast(minH)
                        val newW = (resizeStartW + dw).coerceIn(minW, maxW)
                        val newH = (resizeStartH + dh).coerceIn(minH, maxH)
                        pendingResizeW = newW
                        pendingResizeH = newH
                        val nowMs = android.os.SystemClock.uptimeMillis()
                        val deltaW = kotlin.math.abs(newW - params.width)
                        val deltaH = kotlin.math.abs(newH - params.height)
                        if ((deltaW >= 4 || deltaH >= 4) && (nowMs - lastResizeLayoutAtMs >= 32L)) {
                            lastResizeLayoutAtMs = nowMs
                            params.width = newW
                            params.height = newH
                            lastSavedExpandedWidth = newW
                            lastSavedExpandedHeight = newH
                            miniWindowRoot?.let { v ->
                                if (v.isAttachedToWindow) {
                                    runCatching { windowManager.updateViewLayout(v, params) }
                                }
                            }
                        }
                    },
                    onResizeEnd = {
                        if (params.width != pendingResizeW || params.height != pendingResizeH) {
                            params.width = pendingResizeW
                            params.height = pendingResizeH
                            lastSavedExpandedWidth = pendingResizeW
                            lastSavedExpandedHeight = pendingResizeH
                            miniWindowRoot?.let { v ->
                                if (v.isAttachedToWindow) {
                                    runCatching { windowManager.updateViewLayout(v, params) }
                                }
                            }
                        }
                    },
                    onClose = {
                        detachMiniWindow()
                        if (!latestSettings.isClockEnabled && overlayRoot == null) {
                            stopSelf()
                        }
                    }
                )
            }
        }

        rootFrame.setViewTreeLifecycleOwner(this)
        rootFrame.setViewTreeSavedStateRegistryOwner(this)
        rootFrame.setViewTreeViewModelStoreOwner(this)
        rootFrame.addView(composeView)

        miniWindowParams = params
        miniWindowRoot = rootFrame

        runCatching {
            windowManager.addView(rootFrame, params)
        }.onFailure {
            miniWindowRoot = null
            miniWindowParams = null
        }
    }

    private fun updateMiniWindowFocusability(focusable: Boolean) {
        val params = miniWindowParams ?: return
        val view = miniWindowRoot ?: return
        params.flags = if (focusable) {
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        } else {
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        }
        if (view.isAttachedToWindow) {
            runCatching { windowManager.updateViewLayout(view, params) }
            if (!focusable) {
                view.clearFocus()
                runCatching {
                    val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
                    imm?.hideSoftInputFromWindow(view.windowToken, 0)
                }
            }
        }
    }

    private fun clampMiniWindowWithinBounds() {
        val view = miniWindowRoot ?: return
        val params = miniWindowParams ?: return
        val screenW = resources.displayMetrics.widthPixels
        val screenH = resources.displayMetrics.heightPixels
        if (params.width > 0) params.width = params.width.coerceAtMost((screenW * 0.92f).roundToInt())
        if (params.height > 0) params.height = params.height.coerceAtMost((screenH * 0.84f).roundToInt())
        val viewW = view.width.takeIf { it > 0 } ?: params.width.coerceAtLeast(160)
        val viewH = view.height.takeIf { it > 0 } ?: params.height.coerceAtLeast(160)
        params.x = params.x.coerceIn(0, (screenW - viewW).coerceAtLeast(0))
        params.y = params.y.coerceIn(0, (screenH - viewH).coerceAtLeast(0))
        if (view.isAttachedToWindow) {
            runCatching { windowManager.updateViewLayout(view, params) }
        }
    }

    private fun detachMiniWindow() {
        val view = miniWindowRoot
        miniWindowRoot = null
        miniWindowParams = null
        if (view != null && view.isAttachedToWindow) {
            runCatching { windowManager.removeViewImmediate(view) }
        }
    }

    private fun attachCrosshairOverlay() {
        if (!PermissionUtils.canDrawOverlays(this) || crosshairRoot != null) return
        val windowType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            windowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }
        val rootFrame = FrameLayout(this)
        val composeView = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setViewTreeLifecycleOwner(this@FloatingClockService)
            setViewTreeSavedStateRegistryOwner(this@FloatingClockService)
            setViewTreeViewModelStoreOwner(this@FloatingClockService)
            setContent {
                val settings by settingsRepository.settingsFlow.collectAsState(initial = latestSettings)
                if (settings.crosshairEnabled) {
                    CrosshairCanvasOverlay(
                        style = settings.crosshairStyle,
                        colorArgb = settings.crosshairColorArgb,
                        sizeDp = settings.crosshairSizeDp,
                        strokeDp = settings.crosshairStrokeDp,
                        alpha = settings.crosshairAlpha
                    )
                }
            }
        }
        rootFrame.setViewTreeLifecycleOwner(this)
        rootFrame.setViewTreeSavedStateRegistryOwner(this)
        rootFrame.setViewTreeViewModelStoreOwner(this)
        rootFrame.addView(composeView)
        crosshairRoot = rootFrame
        runCatching {
            windowManager.addView(rootFrame, params)
        }.onFailure {
            crosshairRoot = null
        }
    }

    private fun detachCrosshairOverlay() {
        val view = crosshairRoot
        crosshairRoot = null
        if (view != null && view.isAttachedToWindow) {
            runCatching { windowManager.removeViewImmediate(view) }
        }
    }

    companion object {
        const val CHANNEL_ID = "floating_clock_overlay_channel"
        const val NOTIFICATION_ID = 4201
        const val ACTION_START = "com.example.action.START_FLOATING_CLOCK"
        const val ACTION_STOP = "com.example.action.STOP_FLOATING_CLOCK"
        const val ACTION_TOGGLE_LOCK = "com.example.action.TOGGLE_LOCK_FLOATING_CLOCK"
        const val ACTION_RESET_POSITION = "com.example.action.RESET_FLOATING_CLOCK_POSITION"
        const val ACTION_START_FOCUS_TIMER = "com.example.action.START_FOCUS_TIMER"
        const val ACTION_OPEN_MINI_APP = "com.example.action.OPEN_MINI_APP"
        const val ACTION_OPEN_CUSTOM_MINI_APP = "com.example.action.OPEN_CUSTOM_MINI_APP"
        const val EXTRA_FOCUS_MINUTES = "extra_focus_minutes"
        const val EXTRA_MINI_APP_TYPE = "extra_mini_app_type"
        const val EXTRA_CUSTOM_MINI_PACKAGE = "extra_custom_mini_package"

        fun start(context: Context) {
            val intent = Intent(context, FloatingClockService::class.java).apply {
                action = ACTION_START
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun startFocusTimer(context: Context, minutes: Int) {
            val intent = Intent(context, FloatingClockService::class.java).apply {
                action = ACTION_START_FOCUS_TIMER
                putExtra(EXTRA_FOCUS_MINUTES, minutes.coerceIn(1, 120))
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun openMiniApp(context: Context, appType: MiniAppType) {
            val intent = Intent(context, FloatingClockService::class.java).apply {
                action = ACTION_OPEN_MINI_APP
                putExtra(EXTRA_MINI_APP_TYPE, appType.name)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun openCustomMiniApp(context: Context, packageName: String) {
            val intent = Intent(context, FloatingClockService::class.java).apply {
                action = ACTION_OPEN_CUSTOM_MINI_APP
                putExtra(EXTRA_CUSTOM_MINI_PACKAGE, packageName)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, FloatingClockService::class.java))
        }

        fun resetPosition(context: Context) {
            if (OverlayStateHolder.isServiceRunning.value) {
                val intent = Intent(context, FloatingClockService::class.java).apply {
                    action = ACTION_RESET_POSITION
                }
                ContextCompat.startForegroundService(context, intent)
            }
        }
    }
}
