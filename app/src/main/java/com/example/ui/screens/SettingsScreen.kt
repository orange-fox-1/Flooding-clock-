package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Dock
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SettingsApplications
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppThemeMode
import com.example.model.ClockSettings
import com.example.model.ClockVisualTheme
import com.example.model.DateDisplayMode
import com.example.model.UserCustomTheme
import com.example.ui.components.ClockThemeCatalog
import com.example.ui.components.HyperCard
import com.example.ui.components.HyperSectionTitle
import com.example.ui.components.HyperToggleRow
import com.example.ui.components.ThemePreviewCard
import com.example.ui.components.clockFontFamilyFor
import com.example.ui.components.clockShapeFor

@Composable
fun SettingsScreen(
    settings: ClockSettings,
    onSetAppThemeMode: (AppThemeMode) -> Unit,
    onApplyVisualTheme: (ClockVisualTheme) -> Unit,
    onApplyCustomTheme: (UserCustomTheme) -> Unit,
    onCreateCustomTheme: () -> Unit,
    onSetPositionLocked: (Boolean) -> Unit,
    onSetShowSeconds: (Boolean) -> Unit,
    onSetShowBattery: (Boolean) -> Unit,
    onSetShowDate: (Boolean) -> Unit,
    onSetLaunchInFreeformMode: (Boolean) -> Unit,
    onSetGhostModeEnabled: (Boolean) -> Unit,
    onSetHourlyChimeEnabled: (Boolean) -> Unit,
    onSetPulseColonEnabled: (Boolean) -> Unit,
    onSetHapticFeedbackEnabled: (Boolean) -> Unit,
    onSetAutoHideInLandscape: (Boolean) -> Unit,
    onNavigateToAppearance: () -> Unit,
    onSetAutoStartOnBoot: (Boolean) -> Unit,
    onSetSnapToEdge: (Boolean) -> Unit,
    onOpenBatteryAppInfo: () -> Unit,
    onResetAllSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showResetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            HyperCard {
                HyperSectionTitle(
                    title = stringResource(R.string.section_quick_clock_settings),
                    icon = Icons.Rounded.Tune
                )
                Spacer(modifier = Modifier.height(10.dp))

                HyperToggleRow(
                    title = stringResource(R.string.label_lock_position),
                    subtitle = stringResource(R.string.label_lock_position_desc),
                    checked = settings.isPositionLocked,
                    onCheckedChange = onSetPositionLocked,
                    icon = Icons.Rounded.Lock,
                    testTag = "settings_lock_position_switch"
                )

                HyperToggleRow(
                    title = stringResource(R.string.label_show_seconds),
                    subtitle = stringResource(R.string.label_show_seconds_desc),
                    checked = settings.showSeconds,
                    onCheckedChange = onSetShowSeconds,
                    icon = Icons.Rounded.Timer,
                    testTag = "settings_show_seconds_switch"
                )

                HyperToggleRow(
                    title = stringResource(R.string.label_show_battery),
                    subtitle = stringResource(R.string.label_show_battery_desc),
                    checked = settings.showBattery,
                    onCheckedChange = onSetShowBattery,
                    icon = Icons.Rounded.BatteryChargingFull,
                    testTag = "settings_show_battery_switch"
                )

                HyperToggleRow(
                    title = stringResource(R.string.label_show_date_toggle),
                    subtitle = stringResource(R.string.label_show_date_toggle_desc),
                    checked = settings.dateDisplayMode != DateDisplayMode.HIDDEN,
                    onCheckedChange = onSetShowDate,
                    icon = Icons.Rounded.CalendarToday,
                    testTag = "settings_show_date_switch"
                )

                HyperToggleRow(
                    title = stringResource(R.string.label_launch_freeform),
                    subtitle = stringResource(R.string.label_launch_freeform_desc),
                    checked = settings.launchInFreeformMode,
                    onCheckedChange = onSetLaunchInFreeformMode,
                    icon = Icons.Rounded.OpenInNew,
                    testTag = "settings_launch_freeform_switch"
                )

                HyperToggleRow(
                    title = stringResource(R.string.label_ghost_mode),
                    subtitle = stringResource(R.string.label_ghost_mode_desc),
                    checked = settings.ghostModeEnabled,
                    onCheckedChange = onSetGhostModeEnabled,
                    icon = Icons.Rounded.BlurOn,
                    testTag = "settings_ghost_mode_switch"
                )

                HyperToggleRow(
                    title = stringResource(R.string.label_hourly_chime),
                    subtitle = stringResource(R.string.label_hourly_chime_desc),
                    checked = settings.hourlyChimeEnabled,
                    onCheckedChange = onSetHourlyChimeEnabled,
                    icon = Icons.Rounded.NotificationsActive,
                    testTag = "settings_hourly_chime_switch"
                )

                HyperToggleRow(
                    title = stringResource(R.string.label_pulse_colon),
                    subtitle = stringResource(R.string.label_pulse_colon_desc),
                    checked = settings.pulseColonEnabled,
                    onCheckedChange = onSetPulseColonEnabled,
                    icon = Icons.Rounded.Schedule,
                    testTag = "settings_pulse_colon_switch"
                )

                HyperToggleRow(
                    title = stringResource(R.string.label_haptic_feedback),
                    subtitle = stringResource(R.string.label_haptic_feedback_desc),
                    checked = settings.hapticFeedbackEnabled,
                    onCheckedChange = onSetHapticFeedbackEnabled,
                    icon = Icons.Rounded.Vibration,
                    testTag = "settings_haptic_switch"
                )

                HyperToggleRow(
                    title = stringResource(R.string.label_auto_hide_landscape),
                    subtitle = stringResource(R.string.label_auto_hide_landscape_desc),
                    checked = settings.autoHideInLandscape,
                    onCheckedChange = onSetAutoHideInLandscape,
                    icon = Icons.Rounded.ScreenRotation,
                    testTag = "settings_auto_hide_landscape_switch"
                )

                Spacer(modifier = Modifier.height(10.dp))

                FilledTonalButton(
                    onClick = onNavigateToAppearance,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_open_appearance_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.action_customize_shape_colors))
                }
            }
        }

        item {
            HyperCard {
                HyperSectionTitle(
                    title = stringResource(R.string.section_clock_theme_settings),
                    icon = Icons.Rounded.AutoAwesome
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    settings.customThemes.forEach { custom ->
                        val isSelected = settings.activeCustomThemeId == custom.id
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
                                .clickable { onApplyCustomTheme(custom) }
                                .testTag("settings_custom_theme_${custom.id}")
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
                            isSelected = settings.activeCustomThemeId == null && settings.clockVisualTheme == spec.theme,
                            onClick = { onApplyVisualTheme(spec.theme) },
                            compactTile = true,
                            modifier = Modifier.width(122.dp),
                            testTagPrefix = "settings_theme"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                FilledTonalButton(
                    onClick = onCreateCustomTheme,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_create_custom_theme_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.action_create_custom_theme))
                }

                Spacer(modifier = Modifier.height(14.dp))

                HyperSectionTitle(
                    title = stringResource(R.string.section_appearance_app),
                    icon = Icons.Rounded.DarkMode
                )
                Spacer(modifier = Modifier.height(10.dp))

                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val modes = listOf(
                        AppThemeMode.SYSTEM to R.string.theme_system,
                        AppThemeMode.LIGHT to R.string.theme_light,
                        AppThemeMode.DARK to R.string.theme_dark
                    )
                    modes.forEachIndexed { index, (mode, labelRes) ->
                        SegmentedButton(
                            selected = settings.appThemeMode == mode,
                            onClick = { onSetAppThemeMode(mode) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                            modifier = Modifier.testTag("theme_mode_${mode.name.lowercase()}")
                        ) {
                            Text(text = stringResource(labelRes))
                        }
                    }
                }
            }
        }

        item {
            HyperCard {
                HyperSectionTitle(
                    title = stringResource(R.string.section_behavior),
                    icon = Icons.Rounded.BatterySaver
                )
                Spacer(modifier = Modifier.height(12.dp))

                HyperToggleRow(
                    title = stringResource(R.string.label_auto_boot),
                    subtitle = stringResource(R.string.label_auto_boot_desc),
                    checked = settings.autoStartOnBoot,
                    onCheckedChange = onSetAutoStartOnBoot,
                    icon = Icons.Rounded.PowerSettingsNew,
                    testTag = "auto_boot_switch"
                )

                HyperToggleRow(
                    title = stringResource(R.string.label_snap_edge),
                    subtitle = stringResource(R.string.label_snap_edge_desc),
                    checked = settings.snapToEdge,
                    onCheckedChange = onSetSnapToEdge,
                    icon = Icons.Rounded.Dock,
                    testTag = "snap_edge_switch"
                )

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenBatteryAppInfo)
                        .testTag("battery_app_info_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SettingsApplications,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.label_battery_settings),
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.label_battery_settings_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            HyperCard {
                HyperSectionTitle(
                    title = stringResource(R.string.section_maintenance),
                    icon = Icons.Rounded.RestartAlt
                )
                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.08f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { showResetDialog = true }
                        .testTag("reset_all_settings_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.label_reset_all),
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = stringResource(R.string.label_reset_all_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(stringResource(R.string.dialog_reset_title)) },
            text = { Text(stringResource(R.string.dialog_reset_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetAllSettings()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text(stringResource(R.string.action_confirm_reset))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}
