package com.example.ui.screens

import android.graphics.drawable.Drawable
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ClockSettings
import com.example.model.ShortcutApp
import com.example.ui.components.HyperCard
import com.example.ui.components.HyperSectionTitle
import com.example.ui.components.LivePreviewStage
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusEmerald

@Composable
fun ControlCenterScreen(
    settings: ClockSettings,
    isServiceRunning: Boolean,
    hasOverlayPermission: Boolean,
    hasNotificationPermission: Boolean,
    previewShortcutsExpanded: Boolean,
    onToggleClock: (Boolean) -> Unit,
    onTogglePreviewShortcuts: () -> Unit,
    onResetPosition: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onShortcutClick: (ShortcutApp) -> Unit,
    resolveAppIcon: (String) -> Drawable?,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            LivePreviewStage(
                settings = settings,
                shortcutsExpanded = previewShortcutsExpanded,
                onToggleShortcuts = onTogglePreviewShortcuts,
                onShortcutClick = onShortcutClick,
                resolveAppIcon = resolveAppIcon
            )
        }

        item {
            MasterPowerCard(
                isServiceRunning = isServiceRunning,
                hasOverlayPermission = hasOverlayPermission,
                hasShortcuts = settings.shortcutsEnabled && settings.shortcuts.isNotEmpty(),
                onToggleClock = onToggleClock,
                onResetPosition = onResetPosition,
                onTogglePreviewShortcuts = onTogglePreviewShortcuts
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
private fun MasterPowerCard(
    isServiceRunning: Boolean,
    hasOverlayPermission: Boolean,
    hasShortcuts: Boolean,
    onToggleClock: (Boolean) -> Unit,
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

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onResetPosition,
                modifier = Modifier
                    .weight(1f)
                    .testTag("reset_position_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CenterFocusStrong,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.action_reset_position),
                    maxLines = 1
                )
            }

            if (hasShortcuts) {
                FilledTonalButton(
                    onClick = onTogglePreviewShortcuts,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("test_shortcuts_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_toggle_shortcuts),
                        maxLines = 1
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
