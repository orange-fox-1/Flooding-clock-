package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.view.MotionEvent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.Battery1Bar
import androidx.compose.material.icons.rounded.Battery3Bar
import androidx.compose.material.icons.rounded.Battery5Bar
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BatteryStatus
import com.example.model.ClockFontStyle
import com.example.model.ClockFontWeight
import com.example.model.ClockLayoutMode
import com.example.model.ClockSettings
import com.example.model.ClockShape
import com.example.model.ClockVisualTheme
import com.example.model.DateDisplayMode
import com.example.model.FloatingWidgetMode
import com.example.model.QuickControlAction
import com.example.model.ShortcutApp
import com.example.model.ShortcutIconShape
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.OswaldFamily
import com.example.ui.theme.OutfitFamily
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SpaceGroteskFamily
import com.example.util.PrayerTimeCalculator
import com.example.util.PrayerType
import com.example.util.rememberBluetoothAudioState
import com.example.util.rememberLiveNetSpeed
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DynamicIslandNotification(
    val id: String,
    val appLabel: String,
    val packageName: String,
    val sender: String,
    val originalText: String,
    val translatedText: String? = null
)

@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Composable
fun FloatingClockPill(
    settings: ClockSettings,
    currentTimeMillis: Long,
    batteryStatus: BatteryStatus,
    shortcutsExpanded: Boolean,
    onClockClick: () -> Unit,
    onShortcutClick: (ShortcutApp) -> Unit,
    resolveAppIcon: (String) -> Drawable?,
    modifier: Modifier = Modifier,
    quickEditExpanded: Boolean = false,
    widgetMode: FloatingWidgetMode = FloatingWidgetMode.CLOCK,
    stopwatchRunning: Boolean = false,
    stopwatchElapsedMs: Long = 0L,
    focusRunning: Boolean = false,
    focusRemainingMs: Long = 0L,
    focusFinished: Boolean = false,
    dynamicIslandMessage: DynamicIslandNotification? = null,
    onDismissDynamicIsland: (() -> Unit)? = null,
    onSpeakDynamicIsland: ((String) -> Unit)? = null,
    onOpenDynamicIslandApp: ((String) -> Unit)? = null,
    onToggleStopwatchMode: (() -> Unit)? = null,
    onResetStopwatch: (() -> Unit)? = null,
    onToggleFocusMode: (() -> Unit)? = null,
    onResetFocusTimer: (() -> Unit)? = null,
    onClockLongClick: (() -> Unit)? = null,
    onQuickScaleDelta: ((Float) -> Unit)? = null,
    onQuickCycleShape: (() -> Unit)? = null,
    onQuickCycleFont: (() -> Unit)? = null,
    onQuickToggleGlow: (() -> Unit)? = null,
    onQuickToggleSeconds: (() -> Unit)? = null,
    onQuickToggleTransparentBg: (() -> Unit)? = null,
    onQuickCycleOpacity: (() -> Unit)? = null,
    onQuickToggleGhost: (() -> Unit)? = null,
    onQuickOpenMiniApp: (() -> Unit)? = null,
    onQuickOpenFreeform: (() -> Unit)? = null,
    onQuickOpenApp: (() -> Unit)? = null,
    onQuickToggleLock: (() -> Unit)? = null,
    onQuickToggleFps: (() -> Unit)? = null,
    onQuickToggleNetSpeed: (() -> Unit)? = null,
    onQuickToggleCrosshair: (() -> Unit)? = null,
    onQuickTogglePrayer: (() -> Unit)? = null,
    onQuickToggleMediaPlayPause: (() -> Unit)? = null,
    onQuickToggleMessageDnd: (() -> Unit)? = null,
    onQuickHideClock: (() -> Unit)? = null,
    onQuickCloseEdit: (() -> Unit)? = null,
    onAddQuickControl: ((QuickControlAction) -> Unit)? = null,
    onRemoveQuickControl: ((QuickControlAction) -> Unit)? = null,
    onResetQuickControls: (() -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val hostView = LocalView.current
    val scale = settings.clockScale.coerceIn(0.45f, 2.40f)
    val compactFactor = if (settings.compactMode) 0.72f else 1.0f
    val padScale = settings.clockPaddingScale.coerceIn(0.30f, 1.80f) * compactFactor
    val textColor = Color(settings.clockTextColorArgb)
    val effectiveBgAlpha = if (settings.transparentBackground) 0f else settings.backgroundAlpha
    val bgColor = Color(settings.clockBackgroundColorArgb).copy(alpha = effectiveBgAlpha)
    val gradColor = Color(settings.clockGradientColorArgb).copy(alpha = effectiveBgAlpha)

    val glowColor = when {
        settings.useCustomBorderColor -> Color(settings.customBorderColorArgb)
        settings.gradientEnabled -> Color(settings.clockGradientColorArgb)
        settings.clockVisualTheme == ClockVisualTheme.CYBER_NEON -> Color(0xFF38BDF8)
        settings.clockVisualTheme == ClockVisualTheme.RETRO_CASIO -> Color(0xFF34D399)
        else -> textColor
    }

    val borderAlpha = if (!settings.showBorder || settings.transparentBackground) {
        0f
    } else {
        (effectiveBgAlpha * 0.42f).coerceAtLeast(0.18f).coerceAtMost(0.55f)
    }

    val borderColor = when {
        quickEditExpanded -> Color(0xFF38BDF8)
        widgetMode == FloatingWidgetMode.FOCUS_TIMER && focusFinished -> Color(0xFF34D399)
        widgetMode == FloatingWidgetMode.FOCUS_TIMER && focusRunning -> Color(0xFFF59E0B).copy(alpha = 0.85f)
        settings.glowEnabled && !settings.transparentBackground -> glowColor.copy(alpha = 0.85f)
        settings.useCustomBorderColor -> Color(settings.customBorderColorArgb).copy(alpha = 0.80f)
        settings.clockVisualTheme == ClockVisualTheme.CYBER_NEON -> Color(0xFF38BDF8).copy(alpha = 0.75f)
        settings.clockVisualTheme == ClockVisualTheme.RETRO_CASIO -> Color(0xFF34D399).copy(alpha = 0.55f)
        textColor.luminanceApprox() > 0.5f -> Color.White.copy(alpha = borderAlpha)
        else -> Color.Black.copy(alpha = borderAlpha)
    }

    val isTimerMode = widgetMode != FloatingWidgetMode.CLOCK
    val timeFontFamily = clockFontFamilyFor(settings.clockFontStyle)
    val timeFontWeight = when (settings.clockFontWeight) {
        ClockFontWeight.BOLD -> FontWeight.Bold
        ClockFontWeight.MEDIUM -> FontWeight.Medium
        ClockFontWeight.LIGHT -> FontWeight.Normal
    }

    val timePattern = remember(settings.is24Hour, settings.showSeconds) {
        when {
            settings.is24Hour && settings.showSeconds -> "HH:mm:ss"
            settings.is24Hour -> "HH:mm"
            settings.showSeconds -> "hh:mm:ss"
            else -> "hh:mm"
        }
    }

    val formattedTime = when (widgetMode) {
        FloatingWidgetMode.STOPWATCH -> formatStopwatch(stopwatchElapsedMs)
        FloatingWidgetMode.FOCUS_TIMER -> formatFocusRemaining(focusRemainingMs)
        FloatingWidgetMode.CLOCK -> remember(currentTimeMillis, timePattern) {
            SimpleDateFormat(timePattern, Locale.getDefault()).format(Date(currentTimeMillis))
        }
    }

    val amPmLabel = if (isTimerMode) "" else {
        remember(currentTimeMillis, settings.is24Hour, settings.showAmPm) {
            if (settings.is24Hour || !settings.showAmPm) "" else {
                SimpleDateFormat("a", Locale.getDefault()).format(Date(currentTimeMillis))
            }
        }
    }

    val formattedDate = if (isTimerMode) "" else {
        remember(currentTimeMillis, settings.dateDisplayMode) {
            when (settings.dateDisplayMode) {
                DateDisplayMode.DAY_AND_DATE ->
                    SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date(currentTimeMillis))
                DateDisplayMode.DATE_ONLY ->
                    SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(currentTimeMillis))
                DateDisplayMode.SHORT_NUMERIC ->
                    SimpleDateFormat("d/MM", Locale.getDefault()).format(Date(currentTimeMillis))
                DateDisplayMode.DAY_ONLY ->
                    SimpleDateFormat("EEE", Locale.getDefault()).format(Date(currentTimeMillis))
                DateDisplayMode.HIDDEN -> ""
            }
        }
    }

    val textShadow = when {
        settings.glowEnabled -> Shadow(
            color = glowColor.copy(alpha = 0.78f),
            offset = Offset(0f, 0f),
            blurRadius = 12f
        )
        !settings.showShadow -> Shadow.None
        settings.transparentBackground || effectiveBgAlpha < 0.35f -> Shadow(
            color = Color.Black.copy(alpha = 0.72f),
            offset = Offset(0f, 2f),
            blurRadius = 6f
        )
        else -> Shadow(
            color = Color.Black.copy(alpha = 0.22f),
            offset = Offset(0f, 1f),
            blurRadius = 3f
        )
    }

    val containerShape = clockShapeFor(settings.clockShape, settings.customCornerRadiusDp, scale)
    val cdClock = stringResource(R.string.cd_floating_clock)
    val showShortcutsArrow = !isTimerMode &&
        settings.shortcutsEnabled &&
        settings.shortcuts.isNotEmpty() &&
        settings.tapClockTogglesShortcuts &&
        settings.showExpandArrow

    val baseHorizontalPad = if (settings.clockShape == ClockShape.CIRCLE) 14f else 12f
    val baseVerticalPad = if (settings.clockShape == ClockShape.CIRCLE) 14f else 7f
    val itemGap = if (settings.compactMode) (4.5f * scale).dp else (7.5f * scale).dp
    val btAudioState = rememberBluetoothAudioState()
    val showBluetoothPillBadge = !isTimerMode && settings.showBluetoothBadge && btAudioState.isBluetoothConnected
    val hasSecondaryInfo = formattedDate.isNotEmpty() || ((settings.showBattery || settings.showFps || settings.showNetSpeed || showBluetoothPillBadge) && !isTimerMode)

    val prayerMinuteBucket = currentTimeMillis / 60_000L
    val nextPrayerInfo = remember(
        prayerMinuteBucket,
        settings.prayerReminderEnabled,
        settings.prayerLatitude,
        settings.prayerLongitude,
        settings.prayerMethodIndex,
        settings.is24Hour
    ) {
        if (!settings.prayerReminderEnabled) null
        else {
            val cal = Calendar.getInstance().apply { timeInMillis = currentTimeMillis }
            PrayerTimeCalculator.findNextPrayer(
                now = cal,
                latitude = settings.prayerLatitude,
                longitude = settings.prayerLongitude,
                methodIndex = settings.prayerMethodIndex,
                is24Hour = settings.is24Hour
            )
        }
    }
    val showPrayerBanner = !isTimerMode &&
        nextPrayerInfo != null &&
        (settings.prayerAlwaysShowNext || nextPrayerInfo.remainingMinutes <= settings.prayerLeadMinutes)

    val themeAccentDotColor: Color? = when {
        settings.showAccentDot -> Color(settings.accentDotColorArgb)
        settings.clockVisualTheme == ClockVisualTheme.HYPER_OS -> Color(0xFF38BDF8)
        settings.clockVisualTheme == ClockVisualTheme.NOTHING_DOT -> Color(0xFFEF4444)
        else -> null
    }

    val effectiveOverallAlpha = if (settings.ghostModeEnabled) {
        0.32f
    } else {
        settings.overallAlpha.coerceIn(0.25f, 1.0f)
    }

    Column(
        modifier = modifier
            .alpha(effectiveOverallAlpha)
            .semantics { contentDescription = cdClock },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val shadowColor = if (settings.glowEnabled) glowColor.copy(alpha = 0.85f) else Color.Black.copy(alpha = 0.35f)
        val shadowElevation = if (settings.glowEnabled) (15 * scale).dp else (10 * scale).dp

        val clockBoxModifier = Modifier
            .then(
                if (settings.clockShape == ClockShape.CIRCLE) {
                    Modifier.defaultMinSize(
                        minWidth = (56 * scale * padScale.coerceAtMost(1.20f)).dp,
                        minHeight = (56 * scale * padScale.coerceAtMost(1.20f)).dp
                    )
                } else {
                    Modifier
                }
            )
            .then(
                if ((settings.showShadow || settings.glowEnabled) &&
                    !settings.transparentBackground &&
                    effectiveBgAlpha > 0.15f
                ) {
                    Modifier.shadow(
                        elevation = shadowElevation,
                        shape = containerShape,
                        ambientColor = shadowColor,
                        spotColor = shadowColor
                    )
                } else {
                    Modifier
                }
            )
            .clip(containerShape)
            .then(
                if (settings.gradientEnabled && !settings.transparentBackground) {
                    Modifier.background(
                        Brush.linearGradient(colors = listOf(bgColor, gradColor))
                    )
                } else {
                    Modifier.background(bgColor)
                }
            )
            .then(
                if (quickEditExpanded || ((settings.showBorder || settings.glowEnabled) && borderAlpha > 0.02f)) {
                    Modifier.border(
                        width = if (quickEditExpanded) 1.75.dp else settings.borderWidthDp.dp,
                        color = borderColor,
                        shape = containerShape
                    )
                } else {
                    Modifier
                }
            )
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = textColor.copy(alpha = 0.25f)),
                onClick = onClockClick,
                onLongClick = {
                    if (onClockLongClick != null) {
                        if (settings.hapticFeedbackEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        onClockLongClick()
                    }
                }
            )
            .padding(
                horizontal = (baseHorizontalPad * scale * padScale).dp,
                vertical = (baseVerticalPad * scale * padScale).dp
            )

        Box(
            modifier = clockBoxModifier,
            contentAlignment = Alignment.Center
        ) {
            if (widgetMode == FloatingWidgetMode.STOPWATCH) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy((6 * scale).dp)
                ) {
                    Icon(
                        imageVector = if (stopwatchRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = if (stopwatchRunning) Color(0xFF34D399) else textColor.copy(alpha = 0.85f),
                        modifier = Modifier.size((18 * scale).dp)
                    )
                    TimeRow(
                        formattedTime = formattedTime,
                        amPmLabel = "",
                        fontFamily = timeFontFamily,
                        fontWeight = timeFontWeight,
                        scale = scale,
                        textColor = textColor,
                        textShadow = textShadow
                    )
                    if (onResetStopwatch != null && stopwatchElapsedMs > 0L) {
                        Box(
                            modifier = Modifier
                                .size((24 * scale).dp)
                                .clip(CircleShape)
                                .background(textColor.copy(alpha = 0.14f))
                                .clickable(onClick = onResetStopwatch),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = textColor,
                                modifier = Modifier.size((14 * scale).dp)
                            )
                        }
                    }
                }
            } else if (widgetMode == FloatingWidgetMode.FOCUS_TIMER) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy((6 * scale).dp)
                ) {
                    Icon(
                        imageVector = when {
                            focusFinished -> Icons.Rounded.Check
                            focusRunning -> Icons.Rounded.Pause
                            else -> Icons.Rounded.HourglassTop
                        },
                        contentDescription = null,
                        tint = when {
                            focusFinished -> Color(0xFF34D399)
                            focusRunning -> Color(0xFFF59E0B)
                            else -> textColor.copy(alpha = 0.88f)
                        },
                        modifier = Modifier.size((17 * scale).dp)
                    )
                    TimeRow(
                        formattedTime = formattedTime,
                        amPmLabel = "",
                        fontFamily = timeFontFamily,
                        fontWeight = timeFontWeight,
                        scale = scale,
                        textColor = if (focusFinished) Color(0xFF34D399) else textColor,
                        textShadow = textShadow
                    )
                    if (onResetFocusTimer != null) {
                        Box(
                            modifier = Modifier
                                .size((24 * scale).dp)
                                .clip(CircleShape)
                                .background(textColor.copy(alpha = 0.14f))
                                .clickable(onClick = onResetFocusTimer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = textColor,
                                modifier = Modifier.size((14 * scale).dp)
                            )
                        }
                    }
                }
            } else if (settings.clockLayoutMode == ClockLayoutMode.STACKED) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy((3 * scale).dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy((5 * scale).dp)
                    ) {
                        if (settings.badgeEmoji.isNotBlank()) {
                            Text(
                                text = settings.badgeEmoji,
                                fontSize = (14 * scale).sp,
                                maxLines = 1
                            )
                        } else if (themeAccentDotColor != null && !settings.compactMode) {
                            Box(
                                modifier = Modifier
                                    .size((5.5f * scale).dp)
                                    .clip(CircleShape)
                                    .background(themeAccentDotColor)
                            )
                        }
                        TimeRow(
                            formattedTime = formattedTime,
                            amPmLabel = amPmLabel,
                            fontFamily = timeFontFamily,
                            fontWeight = timeFontWeight,
                            scale = scale,
                            textColor = textColor,
                            textShadow = textShadow,
                            colonDimmed = settings.pulseColonEnabled && ((currentTimeMillis / 1000L) % 2L == 1L)
                        )
                    }

                    if (hasSecondaryInfo && settings.showDivider) {
                        Box(
                            modifier = Modifier
                                .width((28 * scale).dp)
                                .height(1.dp)
                                .background(textColor.copy(alpha = 0.28f))
                        )
                    }

                    if (hasSecondaryInfo || showShortcutsArrow) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy((5 * scale).dp)
                        ) {
                            if (formattedDate.isNotEmpty()) {
                                Text(
                                    text = formattedDate,
                                    style = TextStyle(
                                        fontFamily = PlusJakartaSansFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = (10.5 * scale).sp,
                                        color = textColor.copy(alpha = 0.90f),
                                        shadow = textShadow
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (settings.showBattery) {
                                BatteryChip(
                                    batteryStatus = batteryStatus,
                                    scale = scale,
                                    textColor = textColor,
                                    textShadow = textShadow
                                )
                            }
                            if (settings.showFps) {
                                FpsChip(
                                    scale = scale,
                                    textShadow = textShadow
                                )
                            }
                            if (settings.showNetSpeed) {
                                NetSpeedChip(
                                    scale = scale,
                                    textShadow = textShadow
                                )
                            }
                            if (showBluetoothPillBadge) {
                                BluetoothChip(
                                    deviceName = btAudioState.deviceName,
                                    compact = settings.compactMode,
                                    scale = scale,
                                    textShadow = textShadow
                                )
                            }
                            if (showShortcutsArrow) {
                                Icon(
                                    imageVector = if (shortcutsExpanded) {
                                        Icons.Rounded.KeyboardArrowUp
                                    } else {
                                        Icons.Rounded.KeyboardArrowDown
                                    },
                                    contentDescription = null,
                                    tint = textColor.copy(alpha = 0.72f),
                                    modifier = Modifier.size((14 * scale).dp)
                                )
                            }
                        }
                    }

                    if (showPrayerBanner && nextPrayerInfo != null) {
                        PrayerBadgeRow(
                            prayerType = nextPrayerInfo.type,
                            timeFormatted = nextPrayerInfo.timeFormatted,
                            remainingMinutes = nextPrayerInfo.remainingMinutes,
                            scale = scale,
                            textShadow = textShadow
                        )
                    }
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(itemGap)
                ) {
                    if (settings.badgeEmoji.isNotBlank()) {
                        Text(
                            text = settings.badgeEmoji,
                            fontSize = (14.5f * scale).sp,
                            maxLines = 1
                        )
                    } else if (themeAccentDotColor != null && !settings.compactMode) {
                        Box(
                            modifier = Modifier
                                .size((5.5f * scale).dp)
                                .clip(CircleShape)
                                .background(themeAccentDotColor)
                        )
                    }

                    TimeRow(
                        formattedTime = formattedTime,
                        amPmLabel = amPmLabel,
                        fontFamily = timeFontFamily,
                        fontWeight = timeFontWeight,
                        scale = scale,
                        textColor = textColor,
                        textShadow = textShadow,
                        colonDimmed = settings.pulseColonEnabled && ((currentTimeMillis / 1000L) % 2L == 1L)
                    )

                    if (hasSecondaryInfo) {
                        if (settings.showDivider) {
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height((14 * scale).dp)
                                    .background(textColor.copy(alpha = 0.28f))
                            )
                        }
                        if (formattedDate.isNotEmpty()) {
                            Text(
                                text = formattedDate,
                                style = TextStyle(
                                    fontFamily = PlusJakartaSansFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = (11 * scale).sp,
                                    color = textColor.copy(alpha = 0.90f),
                                    shadow = textShadow
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (settings.showBattery) {
                            BatteryChip(
                                batteryStatus = batteryStatus,
                                scale = scale,
                                textColor = textColor,
                                textShadow = textShadow
                            )
                        }
                        if (settings.showFps) {
                            FpsChip(
                                scale = scale,
                                textShadow = textShadow
                            )
                        }
                        if (settings.showNetSpeed) {
                            NetSpeedChip(
                                scale = scale,
                                textShadow = textShadow
                            )
                        }
                        if (showBluetoothPillBadge) {
                            BluetoothChip(
                                deviceName = btAudioState.deviceName,
                                compact = settings.compactMode,
                                scale = scale,
                                textShadow = textShadow
                            )
                        }
                    }

                    if (showPrayerBanner && nextPrayerInfo != null) {
                        PrayerBadgeRow(
                            prayerType = nextPrayerInfo.type,
                            timeFormatted = nextPrayerInfo.timeFormatted,
                            remainingMinutes = nextPrayerInfo.remainingMinutes,
                            scale = scale,
                            textShadow = textShadow
                        )
                    }

                    if (showShortcutsArrow) {
                        Icon(
                            imageVector = if (shortcutsExpanded) {
                                Icons.Rounded.KeyboardArrowUp
                            } else {
                                Icons.Rounded.KeyboardArrowDown
                            },
                            contentDescription = null,
                            tint = textColor.copy(alpha = 0.72f),
                            modifier = Modifier.size((15 * scale).dp)
                        )
                    }
                }
            }
        }

        // Dynamic Island Auto-Translated Message Pill
        AnimatedVisibility(
            visible = dynamicIslandMessage != null && !isTimerMode && !quickEditExpanded,
            enter = expandVertically(
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                expandFrom = Alignment.Top
            ) + fadeIn(animationSpec = tween(durationMillis = 160)),
            exit = shrinkVertically(
                animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
                shrinkTowards = Alignment.Top
            ) + fadeOut(animationSpec = tween(durationMillis = 120))
        ) {
            dynamicIslandMessage?.let { islandMsg ->
                DynamicIslandBanner(
                    msg = islandMsg,
                    onDismiss = { onDismissDynamicIsland?.invoke() },
                    onSpeak = {
                        onSpeakDynamicIsland?.invoke(islandMsg.translatedText ?: islandMsg.originalText)
                    },
                    onOpenApp = {
                        onOpenDynamicIslandApp?.invoke(islandMsg.packageName)
                    },
                    onRequestDisallowParent = {
                        hostView.parent?.requestDisallowInterceptTouchEvent(true)
                    }
                )
            }
        }

        // On-Screen Fast Settings Control Panel (Long-Press the floating clock)
        AnimatedVisibility(
            visible = quickEditExpanded,
            enter = expandVertically(
                animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing),
                expandFrom = Alignment.Top
            ) + fadeIn(animationSpec = tween(durationMillis = 150)),
            exit = shrinkVertically(
                animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
                shrinkTowards = Alignment.Top
            ) + fadeOut(animationSpec = tween(durationMillis = 110))
        ) {
            var customizeMode by remember(quickEditExpanded) { mutableStateOf(false) }
            val canCustomize = onAddQuickControl != null && onRemoveQuickControl != null
            val activeControls = settings.quickControls
            val availableControls = remember(activeControls) {
                QuickControlAction.entries.filterNot { it in activeControls }
            }

            fun tileTint(action: QuickControlAction): Color = when (action) {
                QuickControlAction.SIZE_DOWN, QuickControlAction.SIZE_UP -> Color.White
                QuickControlAction.SHAPE -> Color(0xFF38BDF8)
                QuickControlAction.FONT -> Color(0xFFA78BFA)
                QuickControlAction.GLASS -> if (settings.transparentBackground) Color(0xFFA78BFA) else Color.White
                QuickControlAction.GLOW -> if (settings.glowEnabled) Color(0xFF38BDF8) else Color.White
                QuickControlAction.OPACITY -> Color(0xFF60A5FA)
                QuickControlAction.GHOST -> if (settings.ghostModeEnabled) Color(0xFFF472B6) else Color.White
                QuickControlAction.SECONDS -> if (settings.showSeconds) Color(0xFF34D399) else Color.White
                QuickControlAction.MINI_APP -> Color(0xFF34D399)
                QuickControlAction.STOPWATCH -> if (widgetMode == FloatingWidgetMode.STOPWATCH) Color(0xFF34D399) else Color.White
                QuickControlAction.FOCUS -> if (widgetMode == FloatingWidgetMode.FOCUS_TIMER) Color(0xFFF59E0B) else Color.White
                QuickControlAction.FREEFORM -> Color(0xFF38BDF8)
                QuickControlAction.FPS -> if (settings.showFps) Color(0xFF34D399) else Color.White
                QuickControlAction.NET_SPEED -> if (settings.showNetSpeed) Color(0xFF38BDF8) else Color.White
                QuickControlAction.CROSSHAIR -> if (settings.crosshairEnabled) Color(0xFF34D399) else Color.White
                QuickControlAction.PRAYER -> if (settings.prayerReminderEnabled) Color(0xFF34D399) else Color.White
                QuickControlAction.MEDIA_PLAY_PAUSE -> Color(0xFF10B981)
                QuickControlAction.MESSAGE_DND -> if (settings.messageDndEnabled) Color(0xFFFB7185) else Color.White
                QuickControlAction.LOCK -> if (settings.isPositionLocked) Color(0xFFFBBF24) else Color.White
                QuickControlAction.HIDE -> Color(0xFFFB7185)
            }

            fun tileActive(action: QuickControlAction): Boolean = when (action) {
                QuickControlAction.GLASS -> settings.transparentBackground
                QuickControlAction.GLOW -> settings.glowEnabled
                QuickControlAction.OPACITY -> settings.overallAlpha < 0.95f
                QuickControlAction.GHOST -> settings.ghostModeEnabled
                QuickControlAction.SECONDS -> settings.showSeconds
                QuickControlAction.STOPWATCH -> widgetMode == FloatingWidgetMode.STOPWATCH
                QuickControlAction.FOCUS -> widgetMode == FloatingWidgetMode.FOCUS_TIMER
                QuickControlAction.FPS -> settings.showFps
                QuickControlAction.NET_SPEED -> settings.showNetSpeed
                QuickControlAction.CROSSHAIR -> settings.crosshairEnabled
                QuickControlAction.PRAYER -> settings.prayerReminderEnabled
                QuickControlAction.MESSAGE_DND -> settings.messageDndEnabled
                QuickControlAction.LOCK -> settings.isPositionLocked
                else -> false
            }

            fun triggerAction(action: QuickControlAction) {
                when (action) {
                    QuickControlAction.SIZE_DOWN -> onQuickScaleDelta?.invoke(-0.15f)
                    QuickControlAction.SIZE_UP -> onQuickScaleDelta?.invoke(0.15f)
                    QuickControlAction.SHAPE -> onQuickCycleShape?.invoke()
                    QuickControlAction.FONT -> onQuickCycleFont?.invoke()
                    QuickControlAction.GLASS -> onQuickToggleTransparentBg?.invoke()
                    QuickControlAction.GLOW -> onQuickToggleGlow?.invoke()
                    QuickControlAction.OPACITY -> onQuickCycleOpacity?.invoke()
                    QuickControlAction.GHOST -> onQuickToggleGhost?.invoke()
                    QuickControlAction.SECONDS -> onQuickToggleSeconds?.invoke()
                    QuickControlAction.MINI_APP -> onQuickOpenMiniApp?.invoke()
                    QuickControlAction.STOPWATCH -> onToggleStopwatchMode?.invoke()
                    QuickControlAction.FOCUS -> onToggleFocusMode?.invoke()
                    QuickControlAction.FREEFORM -> onQuickOpenFreeform?.invoke()
                    QuickControlAction.FPS -> onQuickToggleFps?.invoke()
                    QuickControlAction.NET_SPEED -> onQuickToggleNetSpeed?.invoke()
                    QuickControlAction.CROSSHAIR -> onQuickToggleCrosshair?.invoke()
                    QuickControlAction.PRAYER -> onQuickTogglePrayer?.invoke()
                    QuickControlAction.MEDIA_PLAY_PAUSE -> onQuickToggleMediaPlayPause?.invoke()
                    QuickControlAction.MESSAGE_DND -> onQuickToggleMessageDnd?.invoke()
                    QuickControlAction.LOCK -> onQuickToggleLock?.invoke()
                    QuickControlAction.HIDE -> onQuickHideClock?.invoke()
                }
            }

            val panelShape = RoundedCornerShape(20.dp)
            Column(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .width(276.dp)
                    .heightIn(max = 370.dp)
                    .shadow(14.dp, panelShape)
                    .clip(panelShape)
                    .background(Color(0xFF0B1220).copy(alpha = 0.96f))
                    .border(1.2.dp, Color(0xFF38BDF8).copy(alpha = 0.50f), panelShape)
                    .pointerInteropFilter { ev ->
                        if (ev.actionMasked == MotionEvent.ACTION_DOWN) {
                            hostView.parent?.requestDisallowInterceptTouchEvent(true)
                        }
                        false
                    }
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.qs_panel_title),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF38BDF8),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (canCustomize) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (customizeMode) Color(0xFFF59E0B).copy(alpha = 0.25f)
                                    else Color.White.copy(alpha = 0.10f)
                                )
                                .clickable { customizeMode = !customizeMode }
                                .padding(horizontal = 7.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = if (customizeMode) Icons.Rounded.Check else Icons.Rounded.Edit,
                                contentDescription = stringResource(R.string.qs_edit),
                                tint = if (customizeMode) Color(0xFFFBBF24) else Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = stringResource(if (customizeMode) R.string.qs_done else R.string.qs_edit),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (customizeMode) Color(0xFFFBBF24) else Color.White,
                                maxLines = 1
                            )
                        }
                        Spacer(modifier = Modifier.width(5.dp))
                    }
                    if (onQuickOpenApp != null) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF38BDF8).copy(alpha = 0.18f))
                                .clickable(onClick = onQuickOpenApp)
                                .padding(horizontal = 7.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Brush,
                                contentDescription = null,
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = stringResource(R.string.qs_studio),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(5.dp))
                    if (onQuickCloseEdit != null) {
                        Box(
                            modifier = Modifier
                                .size(25.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF34D399).copy(alpha = 0.22f))
                                .clickable(onClick = onQuickCloseEdit),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.qs_done),
                                tint = Color(0xFF34D399),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (customizeMode) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.qs_active_edit_hint),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF94A3B8)
                            )
                            if (onResetQuickControls != null) {
                                Text(
                                    text = stringResource(R.string.qs_reset),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF38BDF8),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color(0xFF38BDF8).copy(alpha = 0.14f))
                                        .clickable { onResetQuickControls() }
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    if (activeControls.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .clickable(enabled = canCustomize) { customizeMode = true }
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.qs_empty_hint),
                                fontSize = 10.5.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    } else {
                        activeControls.chunked(4).forEach { rowActions ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                rowActions.forEach { action ->
                                    QuickControlTile(
                                        icon = quickControlIcon(action, settings),
                                        label = stringResource(quickControlLabelRes(action)),
                                        tint = tileTint(action),
                                        active = if (customizeMode) false else tileActive(action),
                                        editBadgeMode = if (customizeMode) -1 else 0,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            if (customizeMode) {
                                                onRemoveQuickControl?.invoke(action)
                                            } else {
                                                triggerAction(action)
                                            }
                                        }
                                    )
                                }
                                repeat(4 - rowActions.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    if (customizeMode && availableControls.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp)
                                .height(1.dp)
                                .background(Color.White.copy(alpha = 0.12f))
                        )
                        Text(
                            text = stringResource(R.string.qs_add_section_hint),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF34D399)
                        )
                        availableControls.chunked(4).forEach { rowActions ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                rowActions.forEach { action ->
                                    QuickControlTile(
                                        icon = quickControlIcon(action, settings),
                                        label = stringResource(quickControlLabelRes(action)),
                                        tint = tileTint(action).copy(alpha = 0.85f),
                                        active = false,
                                        editBadgeMode = 1,
                                        modifier = Modifier.weight(1f),
                                        onClick = { onAddQuickControl?.invoke(action) }
                                    )
                                }
                                repeat(4 - rowActions.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Expandable Floating Shortcuts Bar
        AnimatedVisibility(
            visible = !isTimerMode && settings.shortcutsEnabled && shortcutsExpanded && settings.shortcuts.isNotEmpty(),
            enter = expandVertically(
                animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                expandFrom = Alignment.Top
            ) + fadeIn(animationSpec = tween(durationMillis = 140)),
            exit = shrinkVertically(
                animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing),
                shrinkTowards = Alignment.Top
            ) + fadeOut(animationSpec = tween(durationMillis = 110))
        ) {
            val barShape = RoundedCornerShape(18.dp)
            val barBg = if (settings.transparentBackground) {
                Color(0xFF0F172A).copy(alpha = 0.82f)
            } else {
                Color(settings.clockBackgroundColorArgb).copy(
                    alpha = effectiveBgAlpha.coerceAtLeast(0.72f)
                )
            }
            val barBorder = Color.White.copy(alpha = 0.16f)

            Row(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .widthIn(max = 310.dp)
                    .shadow(10.dp, barShape)
                    .clip(barShape)
                    .background(barBg)
                    .border(1.dp, barBorder, barShape)
                    .pointerInteropFilter { ev ->
                        if (ev.actionMasked == MotionEvent.ACTION_DOWN) {
                            hostView.parent?.requestDisallowInterceptTouchEvent(true)
                        }
                        false
                    }
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                settings.shortcuts.forEach { shortcut ->
                    ShortcutTile(
                        shortcut = shortcut,
                        shapeType = settings.shortcutIconShape,
                        sizeDp = settings.shortcutIconSizeDp,
                        drawable = remember(shortcut.packageName) {
                            resolveAppIcon(shortcut.packageName)
                        },
                        onClick = { onShortcutClick(shortcut) }
                    )
                }
            }
        }
    }
}

fun clockFontFamilyFor(style: ClockFontStyle): FontFamily {
    return when (style) {
        ClockFontStyle.MONO -> JetBrainsMonoFamily
        ClockFontStyle.DISPLAY -> SpaceGroteskFamily
        ClockFontStyle.OUTFIT -> OutfitFamily
        ClockFontStyle.CONDENSED -> OswaldFamily
        ClockFontStyle.CYBER -> OrbitronFamily
        ClockFontStyle.ROUNDED_SANS -> PlusJakartaSansFamily
    }
}

private fun formatStopwatch(elapsedMs: Long): String {
    val totalTenths = (elapsedMs / 100L).coerceAtLeast(0L)
    val tenths = totalTenths % 10L
    val totalSeconds = totalTenths / 10L
    val seconds = totalSeconds % 60L
    val minutes = (totalSeconds / 60L) % 60L
    val hours = totalSeconds / 3600L
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d.%d", minutes, seconds, tenths)
    }
}

private fun formatFocusRemaining(remainingMs: Long): String {
    val totalSeconds = ((remainingMs + 999L) / 1000L).coerceAtLeast(0L)
    val seconds = totalSeconds % 60L
    val minutes = totalSeconds / 60L
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}

@Composable
private fun TimeRow(
    formattedTime: String,
    amPmLabel: String,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float,
    textColor: Color,
    textShadow: Shadow,
    colonDimmed: Boolean = false
) {
    val displayTime = remember(formattedTime, colonDimmed, textColor) {
        buildAnnotatedString {
            formattedTime.forEach { ch ->
                if (ch == ':' && colonDimmed) {
                    withStyle(SpanStyle(color = textColor.copy(alpha = 0.22f))) {
                        append(ch)
                    }
                } else {
                    append(ch)
                }
            }
        }
    }
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            text = displayTime,
            style = TextStyle(
                fontFamily = fontFamily,
                fontWeight = fontWeight,
                fontSize = (21 * scale).sp,
                letterSpacing = (-0.5).sp,
                color = textColor,
                shadow = textShadow,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1
        )
        if (amPmLabel.isNotEmpty()) {
            Spacer(modifier = Modifier.width((3 * scale).dp))
            Text(
                text = amPmLabel,
                style = TextStyle(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (9.5 * scale).sp,
                    color = textColor.copy(alpha = 0.85f),
                    shadow = textShadow
                ),
                modifier = Modifier.padding(bottom = (3 * scale).dp),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun BatteryChip(
    batteryStatus: BatteryStatus,
    scale: Float,
    textColor: Color,
    textShadow: Shadow
) {
    val icon = when {
        batteryStatus.isCharging -> Icons.Rounded.BatteryChargingFull
        batteryStatus.levelPercent >= 85 -> Icons.Rounded.BatteryFull
        batteryStatus.levelPercent >= 55 -> Icons.Rounded.Battery5Bar
        batteryStatus.levelPercent >= 25 -> Icons.Rounded.Battery3Bar
        else -> Icons.Rounded.Battery1Bar
    }

    val tint = when {
        batteryStatus.isCharging -> Color(0xFF34D399)
        batteryStatus.levelPercent <= 15 -> Color(0xFFFB7185)
        else -> textColor.copy(alpha = 0.88f)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((2 * scale).dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size((12.5f * scale).dp)
        )
        Text(
            text = "${batteryStatus.levelPercent}%",
            style = TextStyle(
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = (10 * scale).sp,
                color = tint,
                shadow = textShadow,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun FpsChip(
    scale: Float,
    textShadow: Shadow
) {
    val (fps, refreshRate) = rememberLiveFps()
    val ratio = fps.toFloat() / refreshRate.coerceAtLeast(30).toFloat()
    val tint = when {
        ratio >= 0.85f -> Color(0xFF34D399)
        ratio >= 0.55f -> Color(0xFFFBBF24)
        else -> Color(0xFFFB7185)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((2 * scale).dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Speed,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size((12.5f * scale).dp)
        )
        Text(
            text = "${fps} FPS",
            style = TextStyle(
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = (10 * scale).sp,
                color = tint,
                shadow = textShadow,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun NetSpeedChip(
    scale: Float,
    textShadow: Shadow
) {
    val speedLabel = rememberLiveNetSpeed(enabled = true)
    val tint = Color(0xFF38BDF8)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((2 * scale).dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.SwapVert,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size((12 * scale).dp)
        )
        Text(
            text = speedLabel,
            style = TextStyle(
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = (9.5f * scale).sp,
                color = tint,
                shadow = textShadow,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun BluetoothChip(
    deviceName: String?,
    compact: Boolean,
    scale: Float,
    textShadow: Shadow
) {
    val tint = Color(0xFF38BDF8)
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.16f))
            .border(0.75.dp, tint.copy(alpha = 0.50f), CircleShape)
            .padding(horizontal = (5 * scale).dp, vertical = (1.5f * scale).dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((2.5f * scale).dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.BluetoothConnected,
            contentDescription = stringResource(R.string.mini_music_bt_connected_generic),
            tint = tint,
            modifier = Modifier.size((11.5f * scale).dp)
        )
        if (!compact && !deviceName.isNullOrBlank()) {
            Text(
                text = deviceName,
                style = TextStyle(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (9 * scale).sp,
                    color = tint,
                    shadow = textShadow
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = (62 * scale).dp)
            )
        }
    }
}

@Composable
private fun PrayerBadgeRow(
    prayerType: PrayerType,
    timeFormatted: String,
    remainingMinutes: Int,
    scale: Float,
    textShadow: Shadow
) {
    val nameRes = when (prayerType) {
        PrayerType.FAJR -> R.string.prayer_fajr
        PrayerType.DHUHR -> R.string.prayer_dhuhr
        PrayerType.ASR -> R.string.prayer_asr
        PrayerType.MAGHRIB -> R.string.prayer_maghrib
        PrayerType.ISHA -> R.string.prayer_isha
    }
    val prayerName = stringResource(nameRes)
    val remainingText = stringResource(R.string.prayer_in_minutes, remainingMinutes)
    val tint = if (remainingMinutes <= 10) Color(0xFFFBBF24) else Color(0xFF34D399)

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.16f))
            .border(0.75.dp, tint.copy(alpha = 0.45f), CircleShape)
            .padding(horizontal = (6 * scale).dp, vertical = (2 * scale).dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((3 * scale).dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.NightsStay,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size((11 * scale).dp)
        )
        Text(
            text = "$prayerName $timeFormatted • $remainingText",
            style = TextStyle(
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (9.5f * scale).sp,
                color = tint,
                shadow = textShadow,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun DynamicIslandBanner(
    msg: DynamicIslandNotification,
    onDismiss: () -> Unit,
    onSpeak: () -> Unit,
    onOpenApp: () -> Unit,
    onRequestDisallowParent: () -> Unit
) {
    val islandShape = RoundedCornerShape(18.dp)
    val displayBody = msg.translatedText?.takeIf { it.isNotBlank() } ?: msg.originalText
    val isTranslated = !msg.translatedText.isNullOrBlank() && msg.translatedText != msg.originalText

    Column(
        modifier = Modifier
            .padding(top = 6.dp)
            .widthIn(min = 210.dp, max = 278.dp)
            .shadow(14.dp, islandShape)
            .clip(islandShape)
            .background(Color(0xFF070B14).copy(alpha = 0.96f))
            .border(1.2.dp, Color(0xFF38BDF8).copy(alpha = 0.55f), islandShape)
            .pointerInteropFilter { ev ->
                if (ev.actionMasked == MotionEvent.ACTION_DOWN) {
                    onRequestDisallowParent()
                }
                false
            }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (isTranslated) Color(0xFF34D399) else Color(0xFF38BDF8))
            )
            Text(
                text = "${msg.sender} • ${msg.appLabel}",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF38BDF8),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.mini_cd_close),
                tint = Color(0xFF94A3B8),
                modifier = Modifier
                    .size(16.dp)
                    .clickable(onClick = onDismiss)
            )
        }

        Text(
            text = displayBody,
            fontSize = 11.5.sp,
            color = if (isTranslated) Color(0xFFECFDF5) else Color.White,
            lineHeight = 16.sp,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF1E293B))
                    .clickable(onClick = onSpeak)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = Color(0xFF34D399),
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = stringResource(R.string.mini_msg_speak),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            if (msg.packageName.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF0EA5E9).copy(alpha = 0.22f))
                        .clickable(onClick = onOpenApp)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = stringResource(R.string.island_open_freeform),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF38BDF8)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickControlTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    active: Boolean,
    modifier: Modifier = Modifier,
    editBadgeMode: Int = 0, // 0 = normal, -1 = remove, +1 = add
    onClick: () -> Unit
) {
    val tileShape = RoundedCornerShape(11.dp)
    val borderColor = when {
        editBadgeMode < 0 -> Color(0xFFFB7185).copy(alpha = 0.55f)
        editBadgeMode > 0 -> Color(0xFF34D399).copy(alpha = 0.55f)
        active -> tint.copy(alpha = 0.75f)
        else -> Color.White.copy(alpha = 0.10f)
    }
    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(tileShape)
                .background(
                    if (active) tint.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.07f)
                )
                .border(
                    width = if (active || editBadgeMode != 0) 1.dp else 0.5.dp,
                    color = borderColor,
                    shape = tileShape
                )
                .clickable(onClick = onClick)
                .padding(vertical = 6.dp, horizontal = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (editBadgeMode != 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 3.dp, y = (-3).dp)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(if (editBadgeMode < 0) Color(0xFFEF4444) else Color(0xFF10B981)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (editBadgeMode < 0) Icons.Rounded.Remove else Icons.Rounded.Add,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(10.dp)
                )
            }
        }
    }
}

fun quickControlIcon(action: QuickControlAction, settings: ClockSettings = ClockSettings()): ImageVector {
    return when (action) {
        QuickControlAction.SIZE_DOWN -> Icons.Rounded.Remove
        QuickControlAction.SIZE_UP -> Icons.Rounded.Add
        QuickControlAction.SHAPE -> Icons.Rounded.AutoAwesomeMosaic
        QuickControlAction.FONT -> Icons.Rounded.FontDownload
        QuickControlAction.GLASS -> if (settings.transparentBackground) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility
        QuickControlAction.GLOW -> Icons.Rounded.Flare
        QuickControlAction.OPACITY -> Icons.Rounded.Opacity
        QuickControlAction.GHOST -> Icons.Rounded.BlurOn
        QuickControlAction.SECONDS -> Icons.Rounded.Schedule
        QuickControlAction.MINI_APP -> Icons.Rounded.PictureInPictureAlt
        QuickControlAction.STOPWATCH -> Icons.Rounded.Timer
        QuickControlAction.FOCUS -> Icons.Rounded.HourglassTop
        QuickControlAction.FREEFORM -> Icons.Rounded.Apps
        QuickControlAction.FPS -> Icons.Rounded.Speed
        QuickControlAction.NET_SPEED -> Icons.Rounded.SwapVert
        QuickControlAction.CROSSHAIR -> Icons.Rounded.GpsFixed
        QuickControlAction.PRAYER -> Icons.Rounded.NightsStay
        QuickControlAction.MEDIA_PLAY_PAUSE -> Icons.Rounded.MusicNote
        QuickControlAction.MESSAGE_DND -> Icons.Rounded.NotificationsOff
        QuickControlAction.LOCK -> if (settings.isPositionLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen
        QuickControlAction.HIDE -> Icons.Rounded.Close
    }
}

fun quickControlLabelRes(action: QuickControlAction): Int {
    return when (action) {
        QuickControlAction.SIZE_DOWN -> R.string.qs_size_down
        QuickControlAction.SIZE_UP -> R.string.qs_size_up
        QuickControlAction.SHAPE -> R.string.qs_shape
        QuickControlAction.FONT -> R.string.qs_font
        QuickControlAction.GLASS -> R.string.qs_glass
        QuickControlAction.GLOW -> R.string.qs_glow
        QuickControlAction.OPACITY -> R.string.qs_opacity
        QuickControlAction.GHOST -> R.string.qs_ghost
        QuickControlAction.SECONDS -> R.string.qs_seconds
        QuickControlAction.MINI_APP -> R.string.qs_mini
        QuickControlAction.STOPWATCH -> R.string.qs_stopwatch
        QuickControlAction.FOCUS -> R.string.qs_focus
        QuickControlAction.FREEFORM -> R.string.qs_freeform
        QuickControlAction.FPS -> R.string.qs_fps
        QuickControlAction.NET_SPEED -> R.string.qs_net
        QuickControlAction.CROSSHAIR -> R.string.qs_crosshair
        QuickControlAction.PRAYER -> R.string.qs_prayer
        QuickControlAction.MEDIA_PLAY_PAUSE -> R.string.qs_media
        QuickControlAction.MESSAGE_DND -> R.string.qs_dnd
        QuickControlAction.LOCK -> R.string.qs_lock
        QuickControlAction.HIDE -> R.string.qs_hide
    }
}

fun clockShapeFor(
    clockShape: ClockShape,
    customCornerRadiusDp: Int,
    scale: Float = 1.0f
): Shape {
    return when (clockShape) {
        ClockShape.PILL -> CircleShape
        ClockShape.SQUIRCLE -> RoundedCornerShape(percent = 28)
        ClockShape.ROUNDED -> RoundedCornerShape((customCornerRadiusDp * scale).dp)
        ClockShape.CIRCLE -> CircleShape
        ClockShape.SHARP -> RoundedCornerShape(4.dp)
        ClockShape.CUT -> CutCornerShape((customCornerRadiusDp.coerceAtLeast(8) * scale).dp)
    }
}

@Composable
fun ShortcutTile(
    shortcut: ShortcutApp,
    shapeType: ShortcutIconShape,
    sizeDp: Int,
    drawable: Drawable?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = shortcutShapeFor(shapeType)
    val bitmap = remember(drawable, sizeDp) {
        drawable?.toSafeBitmap(sizePx = (sizeDp * 3).coerceIn(72, 168))
    }

    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(shape)
            .background(Color.White.copy(alpha = 0.10f))
            .border(0.75.dp, Color.White.copy(alpha = 0.18f), shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = shortcut.label,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size((sizeDp - 4).dp)
                    .clip(shape)
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = shortcut.label,
                tint = Color.White,
                modifier = Modifier.size((sizeDp * 0.56f).dp)
            )
        }
    }
}

fun shortcutShapeFor(shapeType: ShortcutIconShape): Shape {
    return when (shapeType) {
        ShortcutIconShape.SQUIRCLE -> RoundedCornerShape(percent = 28)
        ShortcutIconShape.CIRCLE -> CircleShape
        ShortcutIconShape.ROUNDED -> RoundedCornerShape(10.dp)
        ShortcutIconShape.PILL -> RoundedCornerShape(topStart = 18.dp, bottomEnd = 18.dp, topEnd = 6.dp, bottomStart = 6.dp)
    }
}

fun Drawable.toSafeBitmap(sizePx: Int = 128): Bitmap {
    if (this is BitmapDrawable && bitmap != null && !bitmap.isRecycled) {
        return bitmap
    }
    val w = intrinsicWidth.takeIf { it > 0 } ?: sizePx
    val h = intrinsicHeight.takeIf { it > 0 } ?: sizePx
    val targetW = w.coerceAtMost(sizePx)
    val targetH = h.coerceAtMost(sizePx)
    val result = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(result)
    setBounds(0, 0, canvas.width, canvas.height)
    draw(canvas)
    return result
}

private fun Color.luminanceApprox(): Float {
    return 0.299f * red + 0.587f * green + 0.114f * blue
}
