package com.example.ui.screens

import android.graphics.drawable.Drawable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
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
import com.example.model.MiniAppType
import com.example.model.ShortcutApp
import com.example.model.UserCustomTheme
import com.example.ui.components.ClockThemeCatalog
import com.example.ui.components.HyperCard
import com.example.ui.components.HyperSectionTitle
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

@Composable
fun ControlCenterScreen(
    settings: ClockSettings,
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
    onOpenMiniApp: (MiniAppType) -> Unit,
    onToggleGhostMode: (Boolean) -> Unit,
    onOpenShortcuts: () -> Unit,
    onOpenDeveloperOptions: () -> Unit,
    onSetFocusTimerMinutes: (Int) -> Unit,
    onStartFocusTimer: (Int) -> Unit,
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
                onSetFreeformEnabled = onSetLaunchInFreeformMode,
                onSetWindowSize = onSetFreeformWindowSize,
                onLaunchAppFreeform = onLaunchAppFreeform,
                onOpenMiniApp = onOpenMiniApp,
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
    onSetFreeformEnabled: (Boolean) -> Unit,
    onSetWindowSize: (FreeformWindowSize) -> Unit,
    onLaunchAppFreeform: (ShortcutApp) -> Unit,
    onOpenMiniApp: (MiniAppType) -> Unit,
    onOpenShortcuts: () -> Unit,
    onOpenDeveloperOptions: () -> Unit,
    resolveAppIcon: (String) -> Drawable?
) {
    val context = LocalContext.current
    val systemFreeformReady = remember(settings.launchInFreeformMode) {
        PermissionUtils.isSystemFreeformReady(context)
    }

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

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MiniAppType.entries.chunked(3).forEach { rowApps ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowApps.forEach { appType ->
                        val icon = miniAppIconFor(appType)
                        val labelRes = miniAppTitleRes(appType)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenMiniApp(appType) }
                                .testTag("launch_mini_${appType.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = stringResource(labelRes),
                                    tint = MaterialTheme.colorScheme.primary,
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
                    repeat(3 - rowApps.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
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

        if (settings.shortcuts.isNotEmpty()) {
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
                settings.shortcuts.forEach { shortcut ->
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
        } else {
            OutlinedButton(
                onClick = onOpenShortcuts,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_pick_freeform_apps_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_pick_freeform_apps))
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
