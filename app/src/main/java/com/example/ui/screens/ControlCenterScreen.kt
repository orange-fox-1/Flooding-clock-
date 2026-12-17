package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.core.content.ContextCompat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ClockSettings
import com.example.model.ClockVisualTheme
import com.example.model.FreeformWindowSize
import com.example.model.InstalledAppInfo
import com.example.model.MiniAppType
import com.example.model.ShortcutApp
import com.example.model.UserCustomTheme
import com.example.ui.components.ClockThemeCatalog
import com.example.ui.components.HyperCard
import com.example.ui.components.HyperSectionTitle
import com.example.ui.components.HyperSliderRow
import com.example.ui.components.HyperToggleRow
import com.example.ui.components.LivePreviewStage
import com.example.ui.components.ThemePreviewCard
import com.example.ui.components.clockFontFamilyFor
import com.example.ui.components.clockShapeFor
import com.example.ui.components.miniAppIconFor
import com.example.ui.components.miniAppTitleRes
import com.example.ui.components.toSafeBitmap
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusEmerald
import com.example.util.PermissionUtils
import com.example.util.PrayerTimeCalculator
import com.example.util.PrayerType
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ControlCenterScreen(
    settings: ClockSettings,
    installedApps: List<InstalledAppInfo> = emptyList(),
    isServiceRunning: Boolean,
    hasOverlayPermission: Boolean,
    hasNotificationPermission: Boolean,
    previewShortcutsExpanded: Boolean,
    onToggleClock: (Boolean) -> Unit,
    onToggleLock: (Boolean) -> Unit,
    onTogglePreviewShortcuts: () -> Unit,
    onResetPosition: () -> Unit,
    onApplyVisualTheme: (ClockVisualTheme) -> Unit,
    onApplyCustomTheme: (UserCustomTheme) -> Unit,
    onCreateCustomTheme: () -> Unit,
    onOpenThemes: () -> Unit,
    onSetLaunchInFreeformMode: (Boolean) -> Unit,
    onSetFreeformWindowSize: (FreeformWindowSize) -> Unit,
    onLaunchAppFreeform: (ShortcutApp) -> Unit,
    onLaunchInstalledAppFreeform: (InstalledAppInfo) -> Unit = {},
    onOpenMiniApp: (MiniAppType) -> Unit,
    onOpenCustomMiniApp: (ShortcutApp) -> Unit = {},
    onAddCustomMiniApp: (InstalledAppInfo) -> Unit = {},
    onRemoveCustomMiniApp: (String) -> Unit = {},
    onToggleGhostMode: (Boolean) -> Unit,
    onOpenShortcuts: () -> Unit,
    onOpenDeveloperOptions: () -> Unit,
    onSetFocusTimerMinutes: (Int) -> Unit,
    onStartFocusTimer: (Int) -> Unit,
    onSetPrayerReminderEnabled: (Boolean) -> Unit = {},
    onSetPrayerLeadMinutes: (Int) -> Unit = {},
    onSetPrayerAlwaysShowNext: (Boolean) -> Unit = {},
    onSetPrayerMethodIndex: (Int) -> Unit = {},
    onRefreshPrayerLocation: () -> Boolean = { false },
    onRequestOverlayPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onShortcutClick: (ShortcutApp) -> Unit,
    resolveAppIcon: (String) -> Drawable?,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LivePreviewStage(
                settings = settings,
                shortcutsExpanded = previewShortcutsExpanded,
                onToggleShortcuts = onTogglePreviewShortcuts,
                onShortcutClick = onShortcutClick,
                resolveAppIcon = resolveAppIcon,
                compact = true
            )
        }

        item {
            QuickThemesStripCard(
                selectedTheme = settings.clockVisualTheme,
                activeCustomThemeId = settings.activeCustomThemeId,
                customThemes = settings.customThemes,
                onSelectTheme = onApplyVisualTheme,
                onSelectCustomTheme = onApplyCustomTheme,
                onCreateCustomTheme = onCreateCustomTheme,
                onOpenThemes = onOpenThemes
            )
        }

        item {
            MasterPowerCard(
                isServiceRunning = isServiceRunning,
                isPositionLocked = settings.isPositionLocked,
                isGhostMode = settings.ghostModeEnabled,
                hasOverlayPermission = hasOverlayPermission,
                hasShortcuts = settings.shortcutsEnabled && settings.shortcuts.isNotEmpty(),
                onToggleClock = onToggleClock,
                onToggleLock = onToggleLock,
                onToggleGhostMode = onToggleGhostMode,
                onResetPosition = onResetPosition,
                onTogglePreviewShortcuts = onTogglePreviewShortcuts
            )
        }

        // Instant Simultaneous Mini-Windows + System Freeform Hub
        item {
            FreeformHubCard(
                settings = settings,
                installedApps = installedApps,
                onSetFreeformEnabled = onSetLaunchInFreeformMode,
                onSetWindowSize = onSetFreeformWindowSize,
                onLaunchAppFreeform = onLaunchAppFreeform,
                onLaunchInstalledAppFreeform = onLaunchInstalledAppFreeform,
                onOpenMiniApp = onOpenMiniApp,
                onOpenCustomMiniApp = onOpenCustomMiniApp,
                onAddCustomMiniApp = onAddCustomMiniApp,
                onRemoveCustomMiniApp = onRemoveCustomMiniApp,
                onOpenShortcuts = onOpenShortcuts,
                onOpenDeveloperOptions = onOpenDeveloperOptions,
                resolveAppIcon = resolveAppIcon
            )
        }

        // Agent's Original Feature: Built-in Floating Focus Timer (Pomodoro / Countdown)
        item {
            FocusTimerCard(
                selectedMinutes = settings.focusTimerMinutes,
                onSelectMinutes = onSetFocusTimerMinutes,
                onStartFocusTimer = { onStartFocusTimer(settings.focusTimerMinutes) }
            )
        }

        // Prayer Times & Customizable Pre-Alert Duration
        item {
            PrayerTimesCard(
                settings = settings,
                onSetEnabled = onSetPrayerReminderEnabled,
                onSetLeadMinutes = onSetPrayerLeadMinutes,
                onSetAlwaysShowNext = onSetPrayerAlwaysShowNext,
                onSetMethodIndex = onSetPrayerMethodIndex,
                onRefreshLocation = onRefreshPrayerLocation
            )
        }

        item {
            PermissionsCard(
                hasOverlayPermission = hasOverlayPermission,
                hasNotificationPermission = hasNotificationPermission,
                onRequestOverlayPermission = onRequestOverlayPermission,
                onRequestNotificationPermission = onRequestNotificationPermission
            )
        }
    }
}

@Composable
private fun QuickThemesStripCard(
    selectedTheme: ClockVisualTheme,
    activeCustomThemeId: String?,
    customThemes: List<UserCustomTheme>,
    onSelectTheme: (ClockVisualTheme) -> Unit,
    onSelectCustomTheme: (UserCustomTheme) -> Unit,
    onCreateCustomTheme: () -> Unit,
    onOpenThemes: () -> Unit
) {
    HyperCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.section_quick_themes),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            TextButton(
                onClick = onOpenThemes,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.testTag("home_open_themes_button")
            ) {
                Text(
                    text = stringResource(R.string.action_all_themes_fonts),
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Create Custom Theme tile opens ThemeEditorDialog DIRECTLY
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                modifier = Modifier
                    .width(108.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onCreateCustomTheme)
                    .testTag("home_create_theme_tile")
            ) {
                Column(
                    modifier = Modifier.padding(9.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.action_create_custom_theme),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            customThemes.forEach { custom ->
                val isSelected = activeCustomThemeId == custom.id
                val cardShape = RoundedCornerShape(16.dp)
                Surface(
                    shape = cardShape,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    },
                    border = BorderStroke(
                        width = if (isSelected) 1.75.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .width(122.dp)
                        .clip(cardShape)
                        .clickable { onSelectCustomTheme(custom) }
                        .testTag("home_custom_theme_${custom.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(9.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val pillShape = clockShapeFor(custom.clockShape, custom.customCornerRadiusDp, 0.7f)
                        Box(
                            modifier = Modifier
                                .clip(pillShape)
                                .background(Color(custom.clockBackgroundColorArgb))
                                .border(
                                    1.dp,
                                    if (custom.useCustomBorderColor) Color(custom.customBorderColorArgb)
                                    else Color.White.copy(alpha = 0.25f),
                                    pillShape
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "14:25",
                                style = TextStyle(
                                    fontFamily = clockFontFamilyFor(custom.clockFontStyle),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color(custom.clockTextColorArgb)
                                ),
                                maxLines = 1
                            )
                        }
                        Text(
                            text = custom.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            ClockThemeCatalog.allThemes.forEach { spec ->
                ThemePreviewCard(
                    spec = spec,
                    isSelected = activeCustomThemeId == null && selectedTheme == spec.theme,
                    onClick = { onSelectTheme(spec.theme) },
                    compactTile = true,
                    modifier = Modifier.width(122.dp),
                    testTagPrefix = "home_theme"
                )
            }
        }
    }
}

@Composable
private fun FreeformHubCard(
    settings: ClockSettings,
    installedApps: List<InstalledAppInfo>,
    onSetFreeformEnabled: (Boolean) -> Unit,
    onSetWindowSize: (FreeformWindowSize) -> Unit,
    onLaunchAppFreeform: (ShortcutApp) -> Unit,
    onLaunchInstalledAppFreeform: (InstalledAppInfo) -> Unit,
    onOpenMiniApp: (MiniAppType) -> Unit,
    onOpenCustomMiniApp: (ShortcutApp) -> Unit,
    onAddCustomMiniApp: (InstalledAppInfo) -> Unit,
    onRemoveCustomMiniApp: (String) -> Unit,
    onOpenShortcuts: () -> Unit,
    onOpenDeveloperOptions: () -> Unit,
    resolveAppIcon: (String) -> Drawable?
) {
    val context = LocalContext.current
    val systemFreeformReady = remember(settings.launchInFreeformMode) {
        PermissionUtils.isSystemFreeformReady(context)
    }
    val needsXiaomiPopupPerm = remember(settings.launchInFreeformMode) {
        PermissionUtils.isXiaomiDevice() && !PermissionUtils.hasXiaomiBackgroundPopupPermission(context)
    }
    var showAddAppDialog by remember { mutableStateOf(false) }

    HyperCard {
        // Part 1: Real Simultaneous Floating Mini-Windows (Overlay PiP-style)
        HyperSectionTitle(
            title = stringResource(R.string.section_mini_apps),
            icon = Icons.Rounded.PictureInPictureAlt
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.mini_apps_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Unified 3-column grid: Built-in MiniApps (incl. WhatsApp & TikTok) + Custom Pinned Apps + "+ Add App"
        val gridTiles = remember(settings.customMiniApps) {
            buildList<Any> {
                addAll(MiniAppType.entries)
                addAll(settings.customMiniApps)
                add("ADD_CUSTOM_APP")
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            gridTiles.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { item ->
                        when (item) {
                            is MiniAppType -> {
                                val icon = miniAppIconFor(item)
                                val labelRes = miniAppTitleRes(item)
                                val accentColor = when (item) {
                                    MiniAppType.WHATSAPP -> Color(0xFF25D366)
                                    MiniAppType.TIKTOK -> Color(0xFFFE2C55)
                                    MiniAppType.MUSIC_PLAYER -> Color(0xFF10B981)
                                    MiniAppType.PDF_READER -> Color(0xFFEF4444)
                                    else -> MaterialTheme.colorScheme.primary
                                }
                                val bgColor = when (item) {
                                    MiniAppType.WHATSAPP -> Color(0xFF25D366).copy(alpha = 0.14f)
                                    MiniAppType.TIKTOK -> Color(0xFFFE2C55).copy(alpha = 0.13f)
                                    MiniAppType.MUSIC_PLAYER -> Color(0xFF10B981).copy(alpha = 0.14f)
                                    MiniAppType.PDF_READER -> Color(0xFFEF4444).copy(alpha = 0.13f)
                                    else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                }
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = bgColor,
                                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.40f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onOpenMiniApp(item) }
                                        .testTag("launch_mini_${item.name.lowercase()}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = stringResource(labelRes),
                                            tint = accentColor,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text(
                                            text = stringResource(labelRes),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            is ShortcutApp -> {
                                val drawable = remember(item.packageName) { resolveAppIcon(item.packageName) }
                                val bitmap = remember(drawable) { drawable?.toSafeBitmap(112) }
                                Box(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable { onOpenCustomMiniApp(item) }
                                            .testTag("launch_custom_mini_${item.packageName}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (bitmap != null) {
                                                Image(
                                                    bitmap = bitmap.asImageBitmap(),
                                                    contentDescription = item.label,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .size(22.dp)
                                                        .clip(RoundedCornerShape(6.dp))
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Rounded.Apps,
                                                    contentDescription = item.label,
                                                    tint = MaterialTheme.colorScheme.secondary,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                            Text(
                                                text = item.label,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .minimumInteractiveComponentSize()
                                            .clickable { onRemoveCustomMiniApp(item.packageName) },
                                        contentAlignment = Alignment.TopEnd
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .padding(3.dp)
                                                .size(18.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.errorContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = stringResource(R.string.mini_custom_remove_btn),
                                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                                modifier = Modifier.size(11.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            else -> {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = StatusEmerald.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, StatusEmerald.copy(alpha = 0.50f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { showAddAppDialog = true }
                                        .testTag("add_custom_mini_app_tile")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = stringResource(R.string.mini_add_custom_app),
                                            tint = StatusEmerald,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.mini_add_custom_app),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = StatusEmerald,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        if (showAddAppDialog) {
            AddCustomMiniAppDialog(
                installedApps = installedApps,
                pinnedPackages = remember(settings.customMiniApps) {
                    settings.customMiniApps.map { it.packageName }.toSet()
                },
                onAddApp = onAddCustomMiniApp,
                onRemoveApp = onRemoveCustomMiniApp,
                onDismiss = { showAddAppDialog = false }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        Spacer(modifier = Modifier.height(12.dp))

        // Part 2: External Apps System Freeform Launch
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        if (settings.launchInFreeformMode) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = if (settings.launchInFreeformMode) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.system_freeform_subtitle),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        color = (if (settings.launchInFreeformMode) StatusEmerald else MaterialTheme.colorScheme.outline)
                            .copy(alpha = 0.16f),
                        shape = CircleShape
                    ) {
                        Text(
                            text = stringResource(
                                if (settings.launchInFreeformMode) R.string.freeform_status_on
                                else R.string.freeform_status_off
                            ),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (settings.launchInFreeformMode) StatusEmerald
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.label_launch_freeform_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Switch(
                checked = settings.launchInFreeformMode,
                onCheckedChange = onSetFreeformEnabled,
                modifier = Modifier.testTag("home_freeform_switch"),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = MaterialTheme.colorScheme.primary
                )
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.label_freeform_size),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            val sizes = listOf(
                FreeformWindowSize.SMALL to R.string.freeform_size_small,
                FreeformWindowSize.MEDIUM to R.string.freeform_size_medium,
                FreeformWindowSize.LARGE to R.string.freeform_size_large
            )
            sizes.forEachIndexed { idx, (size, labelRes) ->
                SegmentedButton(
                    selected = settings.freeformWindowSize == size,
                    onClick = { onSetWindowSize(size) },
                    enabled = settings.launchInFreeformMode,
                    shape = SegmentedButtonDefaults.itemShape(idx, sizes.size),
                    modifier = Modifier.testTag("freeform_size_${size.name.lowercase()}")
                ) {
                    Text(stringResource(labelRes), maxLines = 1)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val quickLaunchApps = remember(settings.shortcuts, installedApps) {
            if (settings.shortcuts.isNotEmpty()) {
                settings.shortcuts
            } else {
                installedApps.take(15).map {
                    ShortcutApp(packageName = it.packageName, label = it.label, activityName = it.activityName)
                }
            }
        }

        if (quickLaunchApps.isNotEmpty()) {
            Text(
                text = stringResource(R.string.freeform_quick_launch_hint),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                quickLaunchApps.forEach { shortcut ->
                    val drawable = remember(shortcut.packageName) {
                        resolveAppIcon(shortcut.packageName)
                    }
                    val bitmap = remember(drawable) { drawable?.toSafeBitmap(120) }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onLaunchAppFreeform(shortcut) }
                            .testTag("freeform_quick_app_${shortcut.packageName}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = shortcut.label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Apps,
                                    contentDescription = shortcut.label,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Text(
                                text = shortcut.label,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(
                onClick = { onOpenMiniApp(MiniAppType.FREEFORM_APPS) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("open_floating_freeform_drawer")
            ) {
                Icon(
                    imageVector = Icons.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = stringResource(R.string.action_open_freeform_drawer),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedButton(
                onClick = onOpenShortcuts,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_pick_freeform_apps_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = stringResource(R.string.action_pick_freeform_apps),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (needsXiaomiPopupPerm) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = stringResource(R.string.mini_freeform_xiaomi_perm_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = {
                            context.startActivity(PermissionUtils.buildXiaomiPermissionsIntent(context))
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.testTag("open_xiaomi_popup_perm_button")
                    ) {
                        Text(
                            text = stringResource(R.string.mini_translate_enable_btn),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        if (settings.launchInFreeformMode && !systemFreeformReady) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = StatusAmber.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, StatusAmber.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = stringResource(R.string.freeform_os_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = onOpenDeveloperOptions,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.testTag("open_dev_freeform_button")
                    ) {
                        Text(
                            text = stringResource(R.string.action_enable_freeform_os),
                            color = StatusAmber,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FocusTimerCard(
    selectedMinutes: Int,
    onSelectMinutes: (Int) -> Unit,
    onStartFocusTimer: () -> Unit
) {
    val presets = listOf(5, 15, 25, 45)
    HyperCard {
        HyperSectionTitle(
            title = stringResource(R.string.section_focus_timer),
            icon = Icons.Rounded.HourglassTop
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.focus_timer_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState())
            ) {
                presets.forEach { mins ->
                    FilterChip(
                        selected = selectedMinutes == mins,
                        onClick = { onSelectMinutes(mins) },
                        label = { Text("${mins}m", maxLines = 1) },
                        modifier = Modifier.testTag("focus_preset_${mins}m")
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            FilledTonalButton(
                onClick = onStartFocusTimer,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.testTag("start_focus_timer_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.action_start_focus, selectedMinutes),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun PrayerTimesCard(
    settings: ClockSettings,
    onSetEnabled: (Boolean) -> Unit,
    onSetLeadMinutes: (Int) -> Unit,
    onSetAlwaysShowNext: (Boolean) -> Unit,
    onSetMethodIndex: (Int) -> Unit,
    onRefreshLocation: () -> Boolean
) {
    val context = LocalContext.current
    var liveNowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            liveNowMs = System.currentTimeMillis()
            delay(30_000L)
        }
    }
    val minuteBucket = liveNowMs / 60_000L
    val nextPrayer = remember(
        minuteBucket,
        settings.prayerLatitude,
        settings.prayerLongitude,
        settings.prayerMethodIndex,
        settings.is24Hour
    ) {
        val cal = Calendar.getInstance().apply { timeInMillis = liveNowMs }
        PrayerTimeCalculator.findNextPrayer(
            now = cal,
            latitude = settings.prayerLatitude,
            longitude = settings.prayerLongitude,
            methodIndex = settings.prayerMethodIndex,
            is24Hour = settings.is24Hour
        )
    }
    val cityDisplay = remember(settings.prayerCityLabel) {
        PrayerTimeCalculator.inferCityLabel(settings.prayerCityLabel)
    }
    val localClockText = remember(minuteBucket, settings.is24Hour) {
        val pattern = if (settings.is24Hour) "HH:mm" else "h:mm a"
        SimpleDateFormat(pattern, Locale.getDefault()).format(Date(liveNowMs))
    }
    val fallbackMsg = stringResource(R.string.prayer_location_fallback, cityDisplay)
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onRefreshLocation()
        } else {
            Toast.makeText(context, fallbackMsg, Toast.LENGTH_SHORT).show()
        }
    }

    val leadPresets = listOf(5, 10, 15, 20, 30, 45, 60)
    val methods = listOf(
        0 to R.string.prayer_method_egypt,
        1 to R.string.prayer_method_makkah,
        2 to R.string.prayer_method_mwl,
        3 to R.string.prayer_method_isna
    )

    HyperCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        if (settings.prayerReminderEnabled) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.NightsStay,
                    contentDescription = null,
                    tint = if (settings.prayerReminderEnabled) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.section_prayer_times),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.prayer_enable_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = settings.prayerReminderEnabled,
                onCheckedChange = onSetEnabled,
                modifier = Modifier.testTag("home_prayer_switch"),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = MaterialTheme.colorScheme.primary
                )
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Daily Prayer Times Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            nextPrayer.allTodayPrayers.forEach { slot ->
                val isNext = slot.type == nextPrayer.type
                val nameRes = when (slot.type) {
                    PrayerType.FAJR -> R.string.prayer_fajr
                    PrayerType.DHUHR -> R.string.prayer_dhuhr
                    PrayerType.ASR -> R.string.prayer_asr
                    PrayerType.MAGHRIB -> R.string.prayer_maghrib
                    PrayerType.ISHA -> R.string.prayer_isha
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isNext) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    },
                    border = BorderStroke(
                        width = if (isNext) 1.5.dp else 1.dp,
                        color = if (isNext) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(nameRes),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isNext) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = slot.formattedTime,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isNext) {
                            Text(
                                text = stringResource(R.string.prayer_in_minutes, nextPrayer.remainingMinutes),
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusEmerald
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Customizable Lead Time Presets + Exact Slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            ) {
                Text(
                    text = "$cityDisplay • $localClockText",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            leadPresets.forEach { mins ->
                FilterChip(
                    selected = settings.prayerLeadMinutes == mins,
                    onClick = { onSetLeadMinutes(mins) },
                    label = { Text(stringResource(R.string.prayer_lead_value, mins), maxLines = 1) },
                    modifier = Modifier.testTag("prayer_lead_${mins}m")
                )
            }
        }

        HyperSliderRow(
            label = stringResource(R.string.prayer_lead_label),
            valueText = stringResource(R.string.prayer_lead_value, settings.prayerLeadMinutes),
            value = settings.prayerLeadMinutes.toFloat(),
            valueRange = 1f..90f,
            onValueChange = { onSetLeadMinutes(it.roundToInt()) },
            testTag = "prayer_lead_slider"
        )

        HyperToggleRow(
            title = stringResource(R.string.prayer_always_next_title),
            subtitle = stringResource(R.string.prayer_always_next_desc),
            checked = settings.prayerAlwaysShowNext,
            onCheckedChange = onSetAlwaysShowNext,
            testTag = "prayer_always_next_switch"
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.prayer_method_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            methods.forEach { (idx, labelRes) ->
                FilterChip(
                    selected = settings.prayerMethodIndex == idx,
                    onClick = { onSetMethodIndex(idx) },
                    label = { Text(stringResource(labelRes), maxLines = 1) },
                    modifier = Modifier.testTag("prayer_method_$idx")
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.prayer_location_label, cityDisplay),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            FilledTonalButton(
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        val updated = onRefreshLocation()
                        if (!updated) {
                            Toast.makeText(context, fallbackMsg, Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    }
                },
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("prayer_detect_location_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.MyLocation,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = stringResource(R.string.prayer_detect_location),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun MasterPowerCard(
    isServiceRunning: Boolean,
    isPositionLocked: Boolean,
    isGhostMode: Boolean,
    hasOverlayPermission: Boolean,
    hasShortcuts: Boolean,
    onToggleClock: (Boolean) -> Unit,
    onToggleLock: (Boolean) -> Unit,
    onToggleGhostMode: (Boolean) -> Unit,
    onResetPosition: () -> Unit,
    onTogglePreviewShortcuts: () -> Unit
) {
    val statusColor by animateColorAsState(
        targetValue = when {
            !hasOverlayPermission -> StatusAmber
            isServiceRunning -> StatusEmerald
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "status_color"
    )

    val statusText = when {
        !hasOverlayPermission -> stringResource(R.string.control_status_permission_needed)
        isServiceRunning && isPositionLocked -> stringResource(R.string.control_status_locked)
        isServiceRunning -> stringResource(R.string.control_status_running)
        else -> stringResource(R.string.control_status_stopped)
    }

    HyperCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (isServiceRunning) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PowerSettingsNew,
                    contentDescription = null,
                    tint = if (isServiceRunning) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.control_floating_clock),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = statusColor
                    )
                }
            }

            Switch(
                checked = isServiceRunning,
                onCheckedChange = onToggleClock,
                modifier = Modifier.testTag("master_clock_switch"),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = MaterialTheme.colorScheme.primary
                )
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onResetPosition,
                modifier = Modifier
                    .weight(1f)
                    .testTag("reset_position_button"),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CenterFocusStrong,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = stringResource(R.string.action_reset_position),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            FilledTonalButton(
                onClick = { onToggleLock(!isPositionLocked) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("lock_position_button"),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = if (isPositionLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = stringResource(
                        if (isPositionLocked) R.string.action_unlock_position
                        else R.string.action_lock_position
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(
                onClick = { onToggleGhostMode(!isGhostMode) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_ghost_mode_button"),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.BlurOn,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = stringResource(R.string.label_ghost_mode),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (hasShortcuts) {
                FilledTonalButton(
                    onClick = onTogglePreviewShortcuts,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("test_shortcuts_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(R.string.action_toggle_shortcuts),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionsCard(
    hasOverlayPermission: Boolean,
    hasNotificationPermission: Boolean,
    onRequestOverlayPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit
) {
    HyperCard {
        HyperSectionTitle(
            title = stringResource(R.string.section_permissions),
            icon = Icons.Rounded.VerifiedUser
        )

        Spacer(modifier = Modifier.height(16.dp))

        PermissionRow(
            icon = Icons.Rounded.Layers,
            title = stringResource(R.string.perm_overlay_title),
            description = stringResource(R.string.perm_overlay_desc),
            granted = hasOverlayPermission,
            badgeText = if (hasOverlayPermission) {
                stringResource(R.string.perm_granted)
            } else {
                stringResource(R.string.perm_required)
            },
            isRequired = true,
            onGrantClick = onRequestOverlayPermission,
            testTag = "grant_overlay_button"
        )

        Spacer(modifier = Modifier.height(14.dp))

        PermissionRow(
            icon = Icons.Rounded.NotificationsActive,
            title = stringResource(R.string.perm_notifications_title),
            description = stringResource(R.string.perm_notifications_desc),
            granted = hasNotificationPermission,
            badgeText = if (hasNotificationPermission) {
                stringResource(R.string.perm_granted)
            } else {
                stringResource(R.string.perm_recommended)
            },
            isRequired = false,
            onGrantClick = onRequestNotificationPermission,
            testTag = "grant_notification_button"
        )
    }
}

@Composable
private fun PermissionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    granted: Boolean,
    badgeText: String,
    isRequired: Boolean,
    onGrantClick: () -> Unit,
    testTag: String
) {
    val badgeColor = when {
        granted -> StatusEmerald
        isRequired -> StatusAmber
        else -> MaterialTheme.colorScheme.primary
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = badgeColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = badgeColor.copy(alpha = 0.14f),
                    shape = CircleShape
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!granted) {
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onGrantClick,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag(testTag)
                ) {
                    Text(text = stringResource(R.string.action_grant))
                }
            }
        }
    }
}

@Composable
private fun AddCustomMiniAppDialog(
    installedApps: List<InstalledAppInfo>,
    pinnedPackages: Set<String>,
    onAddApp: (InstalledAppInfo) -> Unit,
    onRemoveApp: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filteredApps = remember(installedApps, query) {
        val clean = query.trim().lowercase()
        if (clean.isEmpty()) installedApps
        else installedApps.filter {
            it.label.lowercase().contains(clean) || it.packageName.lowercase().contains(clean)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.mini_add_custom_app_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = stringResource(R.string.mini_add_custom_app_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it.take(40) },
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.mini_freeform_search_hint)) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.mini_cd_close),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { query = "" }
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_mini_app_search")
                )

                if (filteredApps.isEmpty()) {
                    Text(
                        text = stringResource(R.string.picker_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filteredApps, key = { it.packageName }) { app ->
                            val isAdded = pinnedPackages.contains(app.packageName)
                            val bitmap = remember(app.packageName) { app.icon?.toSafeBitmap(96) }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isAdded) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        if (isAdded) onRemoveApp(app.packageName) else onAddApp(app)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (bitmap != null) {
                                        Image(
                                            bitmap = bitmap.asImageBitmap(),
                                            contentDescription = app.label,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Apps,
                                            contentDescription = app.label,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = app.label,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = app.packageName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isAdded) StatusEmerald else MaterialTheme.colorScheme.primary
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isAdded) Icons.Rounded.Check else Icons.Rounded.Add,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = stringResource(
                                                    if (isAdded) R.string.mini_custom_added else R.string.mini_custom_add_btn
                                                ),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.qs_done))
            }
        }
    )
}
