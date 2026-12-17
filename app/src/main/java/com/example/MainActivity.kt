package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.PdfReaderStore
import com.example.model.MiniAppType
import com.example.model.UserCustomTheme
import com.example.service.FloatingClockService
import com.example.ui.FloatingClockViewModel
import com.example.ui.components.ThemeEditorDialog
import com.example.ui.screens.AppearanceScreen
import com.example.ui.screens.ControlCenterScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShortcutsScreen
import com.example.ui.theme.FloatingClockTheme
import com.example.util.PermissionUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

object NavRoutes {
    const val CONTROL_CENTER = "control_center"
    const val APPEARANCE = "appearance"
    const val SHORTCUTS = "shortcuts"
    const val SETTINGS = "settings"
}

private data class NavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    private val pendingActionSignal = MutableStateFlow<Pair<String?, Long>?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingActionSignal.value = intent?.action to System.currentTimeMillis()
        setContent {
            val actionPair by pendingActionSignal.collectAsState()
            FloatingClockApp(
                pendingAction = actionPair,
                onConsumeAction = { pendingActionSignal.value = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingActionSignal.value = intent.action to System.currentTimeMillis()
    }

    companion object {
        const val ACTION_PICK_PDF = "com.example.action.PICK_PDF"
        const val ACTION_OPEN_SETTINGS = "com.example.action.OPEN_SETTINGS"
    }
}

@Composable
fun FloatingClockApp(
    viewModel: FloatingClockViewModel = viewModel(),
    pendingAction: Pair<String?, Long>? = null,
    onConsumeAction: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val isServiceRunning by viewModel.isServiceRunning.collectAsStateWithLifecycle()
    val hasOverlayPermission by viewModel.hasOverlayPermission.collectAsStateWithLifecycle()
    val hasNotificationPermission by viewModel.hasNotificationPermission.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val isLoadingApps by viewModel.isLoadingApps.collectAsStateWithLifecycle()
    val previewShortcutsExpanded by viewModel.previewShortcutsExpanded.collectAsStateWithLifecycle()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshPermissionsAndSyncService()
    }

    val overlayPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshPermissionsAndSyncService()
    }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            coroutineScope.launch {
                PdfReaderStore.openUri(context, uri)
                if (PermissionUtils.canDrawOverlays(context)) {
                    FloatingClockService.openMiniApp(context, MiniAppType.PDF_READER)
                }
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissionsAndSyncService()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val tabs = remember {
        listOf(
            NavTab(
                route = NavRoutes.CONTROL_CENTER,
                labelRes = R.string.nav_control,
                selectedIcon = Icons.Rounded.Widgets,
                unselectedIcon = Icons.Outlined.Widgets,
                testTag = "nav_control"
            ),
            NavTab(
                route = NavRoutes.APPEARANCE,
                labelRes = R.string.nav_appearance,
                selectedIcon = Icons.Rounded.Palette,
                unselectedIcon = Icons.Outlined.Palette,
                testTag = "nav_appearance"
            ),
            NavTab(
                route = NavRoutes.SHORTCUTS,
                labelRes = R.string.nav_shortcuts,
                selectedIcon = Icons.Rounded.Apps,
                unselectedIcon = Icons.Outlined.Apps,
                testTag = "nav_shortcuts"
            ),
            NavTab(
                route = NavRoutes.SETTINGS,
                labelRes = R.string.nav_settings,
                selectedIcon = Icons.Rounded.Settings,
                unselectedIcon = Icons.Outlined.Settings,
                testTag = "nav_settings"
            )
        )
    }

    val requestNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val requestOverlayPermission: () -> Unit = {
        overlayPermissionLauncher.launch(PermissionUtils.buildOverlayPermissionIntent(context))
    }

    FloatingClockTheme(themeMode = settings.appThemeMode) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination

        val onNavigateTab: (String) -> Unit = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        LaunchedEffect(pendingAction) {
            val action = pendingAction?.first ?: return@LaunchedEffect
            when (action) {
                MainActivity.ACTION_PICK_PDF -> {
                    onConsumeAction()
                    pdfPickerLauncher.launch(arrayOf("application/pdf"))
                }
                MainActivity.ACTION_OPEN_SETTINGS -> {
                    onConsumeAction()
                    onNavigateTab(NavRoutes.SETTINGS)
                }
            }
        }

        val msgPositionReset = stringResource(R.string.msg_position_reset)
        val msgSettingsReset = stringResource(R.string.msg_settings_reset)
        val msgThemeSaved = stringResource(R.string.msg_theme_saved)

        var showThemeEditor by remember { mutableStateOf(false) }
        var editingCustomTheme by remember { mutableStateOf<UserCustomTheme?>(null) }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 3.dp
                        ) {
                            tabs.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any {
                                    it.route == tab.route
                                } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { onNavigateTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tab.labelRes),
                                            maxLines = 1
                                        )
                                    },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            tabs.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any {
                                    it.route == tab.route
                                } == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { onNavigateTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(tab.labelRes)) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .widthIn(max = 720.dp)
                                .fillMaxWidth()
                        ) {
                            HyperTopHeader()

                            NavHost(
                                navController = navController,
                                startDestination = NavRoutes.CONTROL_CENTER,
                                modifier = Modifier.weight(1f)
                            ) {
                                composable(NavRoutes.CONTROL_CENTER) {
                                    ControlCenterScreen(
                                        settings = settings,
                                        installedApps = installedApps,
                                        isServiceRunning = isServiceRunning,
                                        hasOverlayPermission = hasOverlayPermission,
                                        hasNotificationPermission = hasNotificationPermission,
                                        previewShortcutsExpanded = previewShortcutsExpanded,
                                        onToggleClock = { enable ->
                                            val started = viewModel.toggleFloatingClock(enable)
                                            if (!started) {
                                                requestOverlayPermission()
                                            }
                                        },
                                        onToggleLock = { locked ->
                                            viewModel.setPositionLocked(locked)
                                        },
                                        onTogglePreviewShortcuts = viewModel::togglePreviewShortcuts,
                                        onResetPosition = {
                                            viewModel.resetPosition()
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar(msgPositionReset)
                                            }
                                        },
                                        onApplyVisualTheme = viewModel::applyVisualTheme,
                                        onApplyCustomTheme = viewModel::applyCustomTheme,
                                        onCreateCustomTheme = {
                                            editingCustomTheme = null
                                            showThemeEditor = true
                                        },
                                        onOpenThemes = { onNavigateTab(NavRoutes.APPEARANCE) },
                                        onSetLaunchInFreeformMode = viewModel::setLaunchInFreeformMode,
                                        onSetFreeformWindowSize = viewModel::setFreeformWindowSize,
                                        onLaunchAppFreeform = { shortcut ->
                                            if (!viewModel.launchShortcut(shortcut, forceFreeform = true)) {
                                                Toast.makeText(
                                                    context,
                                                    context.getString(R.string.msg_launch_failed, shortcut.label),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        },
                                        onOpenMiniApp = { miniType ->
                                            if (!viewModel.openMiniApp(miniType)) {
                                                requestOverlayPermission()
                                            }
                                        },
                                        onOpenCustomMiniApp = { customApp ->
                                            if (!viewModel.openCustomMiniApp(customApp)) {
                                                requestOverlayPermission()
                                            }
                                        },
                                        onAddCustomMiniApp = viewModel::addCustomMiniApp,
                                        onRemoveCustomMiniApp = viewModel::removeCustomMiniApp,
                                        onToggleGhostMode = viewModel::setGhostModeEnabled,
                                        onOpenShortcuts = { onNavigateTab(NavRoutes.SHORTCUTS) },
                                        onOpenDeveloperOptions = {
                                            context.startActivity(
                                                PermissionUtils.buildDeveloperOptionsIntent(context)
                                            )
                                        },
                                        onSetFocusTimerMinutes = viewModel::setFocusTimerMinutes,
                                        onStartFocusTimer = { mins ->
                                            val started = viewModel.startFocusTimerOverlay(mins)
                                            if (!started) {
                                                requestOverlayPermission()
                                            }
                                        },
                                        onSetPrayerReminderEnabled = viewModel::setPrayerReminderEnabled,
                                        onSetPrayerLeadMinutes = viewModel::setPrayerLeadMinutes,
                                        onSetPrayerAlwaysShowNext = viewModel::setPrayerAlwaysShowNext,
                                        onSetPrayerMethodIndex = viewModel::setPrayerMethodIndex,
                                        onRefreshPrayerLocation = viewModel::refreshPrayerLocationIfPermitted,
                                        onRequestOverlayPermission = requestOverlayPermission,
                                        onRequestNotificationPermission = requestNotificationPermission,
                                        onShortcutClick = { shortcut ->
                                            if (!viewModel.launchShortcut(shortcut)) {
                                                Toast.makeText(
                                                    context,
                                                    context.getString(R.string.msg_launch_failed, shortcut.label),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        },
                                        resolveAppIcon = viewModel::resolveAppIcon
                                    )
                                }

                                composable(NavRoutes.APPEARANCE) {
                                    AppearanceScreen(
                                        settings = settings,
                                        previewShortcutsExpanded = previewShortcutsExpanded,
                                        onTogglePreviewShortcuts = viewModel::togglePreviewShortcuts,
                                        onApplyVisualTheme = viewModel::applyVisualTheme,
                                        onOpenThemeEditor = { customTheme ->
                                            editingCustomTheme = customTheme
                                            showThemeEditor = true
                                        },
                                        onApplyCustomTheme = viewModel::applyCustomTheme,
                                        onDeleteCustomTheme = viewModel::deleteCustomTheme,
                                        onSetClockShape = viewModel::setClockShape,
                                        onSetCustomCornerRadiusDp = viewModel::setCustomCornerRadiusDp,
                                        onSetClockLayoutMode = viewModel::setClockLayoutMode,
                                        onSetClockFontStyle = viewModel::setClockFontStyle,
                                        onSetClockFontWeight = viewModel::setClockFontWeight,
                                        onSetCompactMode = viewModel::setCompactMode,
                                        onSetClockScale = viewModel::setClockScale,
                                        onSetClockPaddingScale = viewModel::setClockPaddingScale,
                                        onSetIs24Hour = viewModel::setIs24Hour,
                                        onSetShowSeconds = viewModel::setShowSeconds,
                                        onSetShowAmPm = viewModel::setShowAmPm,
                                        onSetDateDisplayMode = viewModel::setDateDisplayMode,
                                        onSetShowBattery = viewModel::setShowBattery,
                                        onSetShowFps = viewModel::setShowFps,
                                        onSetShowNetSpeed = viewModel::setShowNetSpeed,
                                        onSetShowBluetoothBadge = viewModel::setShowBluetoothBadge,
                                        onSetShowDivider = viewModel::setShowDivider,
                                        onSetShowExpandArrow = viewModel::setShowExpandArrow,
                                        onSetShowBorder = viewModel::setShowBorder,
                                        onSetBorderWidthDp = viewModel::setBorderWidthDp,
                                        onSetShowShadow = viewModel::setShowShadow,
                                        onSetTransparentBackground = viewModel::setTransparentBackground,
                                        onSetBackgroundAlpha = viewModel::setBackgroundAlpha,
                                        onSetOverallAlpha = viewModel::setOverallAlpha,
                                        onSetClockTextColor = viewModel::setClockTextColor,
                                        onSetBackgroundColor = viewModel::setBackgroundColor,
                                        onSetGradient = viewModel::setGradient,
                                        onSetGlowEnabled = viewModel::setGlowEnabled,
                                        onSetBadgeEmoji = viewModel::setBadgeEmoji,
                                        onShortcutClick = { shortcut ->
                                            viewModel.launchShortcut(shortcut)
                                        },
                                        resolveAppIcon = viewModel::resolveAppIcon
                                    )
                                }

                                composable(NavRoutes.SHORTCUTS) {
                                    ShortcutsScreen(
                                        settings = settings,
                                        installedApps = installedApps,
                                        isLoadingApps = isLoadingApps,
                                        onSetIconShape = viewModel::setShortcutIconShape,
                                        onSetIconSizeDp = viewModel::setShortcutIconSizeDp,
                                        onSetShortcutsEnabled = viewModel::setShortcutsEnabled,
                                        onSetLaunchInFreeformMode = viewModel::setLaunchInFreeformMode,
                                        onSetTapClockTogglesShortcuts = viewModel::setTapClockTogglesShortcuts,
                                        onSetAutoCollapseShortcuts = viewModel::setAutoCollapseShortcuts,
                                        onToggleAppShortcut = viewModel::toggleShortcutApp,
                                        onRemoveShortcut = viewModel::removeShortcut,
                                        onMoveShortcut = viewModel::moveShortcut,
                                        resolveAppIcon = viewModel::resolveAppIcon
                                    )
                                }

                                composable(NavRoutes.SETTINGS) {
                                    SettingsScreen(
                                        settings = settings,
                                        installedApps = installedApps,
                                        resolveAppIcon = viewModel::resolveAppIcon,
                                        onSetAppThemeMode = viewModel::setAppThemeMode,
                                        onApplyVisualTheme = viewModel::applyVisualTheme,
                                        onApplyCustomTheme = viewModel::applyCustomTheme,
                                        onCreateCustomTheme = {
                                            editingCustomTheme = null
                                            showThemeEditor = true
                                        },
                                        onSetPositionLocked = viewModel::setPositionLocked,
                                        onSetShowSeconds = viewModel::setShowSeconds,
                                        onSetShowBattery = viewModel::setShowBattery,
                                        onSetShowFps = viewModel::setShowFps,
                                        onSetShowNetSpeed = viewModel::setShowNetSpeed,
                                        onSetShowBluetoothBadge = viewModel::setShowBluetoothBadge,
                                        onSetDynamicIslandEnabled = viewModel::setDynamicIslandEnabled,
                                        onSetMessageDndEnabled = viewModel::setMessageDndEnabled,
                                        onToggleBlockedMessagePackage = viewModel::toggleBlockedMessagePackage,
                                        onClearBlockedMessagePackages = viewModel::clearBlockedMessagePackages,
                                        onSetPrayerReminderEnabled = viewModel::setPrayerReminderEnabled,
                                        onSetPrayerLeadMinutes = viewModel::setPrayerLeadMinutes,
                                        onAddQuickControl = viewModel::addQuickControl,
                                        onRemoveQuickControl = viewModel::removeQuickControl,
                                        onMoveQuickControl = viewModel::moveQuickControl,
                                        onResetQuickControls = viewModel::resetQuickControls,
                                        onSetShowDate = { show ->
                                            viewModel.setDateDisplayMode(
                                                if (show) com.example.model.DateDisplayMode.DAY_AND_DATE
                                                else com.example.model.DateDisplayMode.HIDDEN
                                            )
                                        },
                                        onSetLaunchInFreeformMode = viewModel::setLaunchInFreeformMode,
                                        onSetGhostModeEnabled = viewModel::setGhostModeEnabled,
                                        onSetHourlyChimeEnabled = viewModel::setHourlyChimeEnabled,
                                        onSetPulseColonEnabled = viewModel::setPulseColonEnabled,
                                        onSetHapticFeedbackEnabled = viewModel::setHapticFeedbackEnabled,
                                        onSetAutoHideInLandscape = viewModel::setAutoHideInLandscape,
                                        onNavigateToAppearance = { onNavigateTab(NavRoutes.APPEARANCE) },
                                        onSetAutoStartOnBoot = viewModel::setAutoStartOnBoot,
                                        onSetSnapToEdge = viewModel::setSnapToEdge,
                                        onOpenBatteryAppInfo = {
                                            context.startActivity(
                                                PermissionUtils.buildAppDetailsSettingsIntent(context)
                                            )
                                        },
                                        onResetAllSettings = {
                                            viewModel.resetVisualSettings()
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar(msgSettingsReset)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (showThemeEditor) {
                ThemeEditorDialog(
                    initialTheme = editingCustomTheme,
                    baseSettings = settings,
                    resolveAppIcon = viewModel::resolveAppIcon,
                    onDismiss = { showThemeEditor = false },
                    onSaveAndApply = { customTheme ->
                        viewModel.saveAndApplyCustomTheme(customTheme)
                        showThemeEditor = false
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(msgThemeSaved)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun HyperTopHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = stringResource(R.string.header_subtitle),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
