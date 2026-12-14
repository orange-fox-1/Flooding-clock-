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
import android.view.Gravity
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.Toast
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.example.data.InstalledAppsRepository
import com.example.data.SettingsRepository
import com.example.model.ClockSettings
import com.example.ui.components.FloatingClockPill
import com.example.util.PermissionUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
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
    private var latestSettings: ClockSettings = ClockSettings()
    private val timeRefreshSignal = MutableStateFlow(System.currentTimeMillis())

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
        startForegroundCompat()

        registerTimeReceivers()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        OverlayStateHolder.setServiceRunning(true)

        serviceScope.launch {
            settingsRepository.settingsFlow.collect { settings ->
                val wasUnsetX = latestSettings.positionX != settings.positionX && settings.positionX == -1
                latestSettings = settings
                if (overlayRoot == null && PermissionUtils.canDrawOverlays(this@FloatingClockService)) {
                    attachOverlayWindow(settings)
                } else if (wasUnsetX) {
                    centerOverlayPosition()
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                serviceScope.launch {
                    settingsRepository.setClockEnabled(false)
                    stopSelf()
                }
                return START_NOT_STICKY
            }
            ACTION_RESET_POSITION -> {
                serviceScope.launch {
                    settingsRepository.resetPosition()
                    centerOverlayPosition()
                }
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
        clampOverlayWithinBounds()
    }

    override fun onDestroy() {
        OverlayStateHolder.setServiceRunning(false)
        runCatching { unregisterReceiver(timeBroadcastReceiver) }
        detachOverlayWindow()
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
                var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
                var shortcutsExpanded by remember { mutableStateOf(false) }
                var quickEditExpanded by remember { mutableStateOf(false) }

                LaunchedEffect(externalTick) {
                    currentTimeMillis = System.currentTimeMillis()
                }

                LaunchedEffect(settings.showSeconds) {
                    while (true) {
                        val now = System.currentTimeMillis()
                        currentTimeMillis = now
                        val interval = if (settings.showSeconds) 1_000L else 60_000L
                        val delayMs = interval - (now % interval) + 15L
                        delay(delayMs)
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
                    shortcutsExpanded = shortcutsExpanded,
                    quickEditExpanded = quickEditExpanded,
                    onClockClick = {
                        if (quickEditExpanded) {
                            quickEditExpanded = false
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
                        val shapes = com.example.model.ClockShape.entries
                        val next = shapes[(shapes.indexOf(settings.clockShape) + 1) % shapes.size]
                        serviceScope.launch {
                            settingsRepository.setClockShape(next)
                        }
                    },
                    onQuickHideClock = {
                        serviceScope.launch {
                            settingsRepository.setClockEnabled(false)
                            stopSelf()
                        }
                    },
                    onQuickCloseEdit = {
                        quickEditExpanded = false
                    },
                    onShortcutClick = { shortcut ->
                        val launched = appsRepository.launchShortcut(shortcut)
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
            if (initialSettings.positionX < 0) {
                container.post { centerOverlayPosition() }
            }
        }.onFailure {
            overlayRoot = null
            layoutParams = null
            stopSelf()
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

    private fun startForegroundCompat() {
        val notification = buildNotification()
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

    private fun buildNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            this,
            100,
            openIntent,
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
            .addAction(0, getString(R.string.notif_action_settings), openPendingIntent)
            .addAction(0, getString(R.string.notif_action_stop), stopPendingIntent)
            .build()
    }

    private class OverlayDragFrameLayout(
        context: Context,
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

    companion object {
        const val CHANNEL_ID = "floating_clock_overlay_channel"
        const val NOTIFICATION_ID = 4201
        const val ACTION_START = "com.example.action.START_FLOATING_CLOCK"
        const val ACTION_STOP = "com.example.action.STOP_FLOATING_CLOCK"
        const val ACTION_RESET_POSITION = "com.example.action.RESET_FLOATING_CLOCK_POSITION"

        fun start(context: Context) {
            val intent = Intent(context, FloatingClockService::class.java).apply {
                action = ACTION_START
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
