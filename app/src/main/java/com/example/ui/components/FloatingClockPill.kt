package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ClockLayoutMode
import com.example.model.ClockSettings
import com.example.model.ClockShape
import com.example.model.DateDisplayMode
import com.example.model.ShortcutApp
import com.example.model.ShortcutIconShape
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlusJakartaSansFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FloatingClockPill(
    settings: ClockSettings,
    currentTimeMillis: Long,
    shortcutsExpanded: Boolean,
    onClockClick: () -> Unit,
    onShortcutClick: (ShortcutApp) -> Unit,
    resolveAppIcon: (String) -> Drawable?,
    modifier: Modifier = Modifier,
    quickEditExpanded: Boolean = false,
    onClockLongClick: (() -> Unit)? = null,
    onQuickScaleDelta: ((Float) -> Unit)? = null,
    onQuickCycleShape: (() -> Unit)? = null,
    onQuickHideClock: (() -> Unit)? = null,
    onQuickCloseEdit: (() -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val scale = settings.clockScale.coerceIn(0.50f, 2.40f)
    val padScale = settings.clockPaddingScale.coerceIn(0.45f, 1.80f)
    val textColor = Color(settings.clockTextColorArgb)
    val effectiveBgAlpha = if (settings.transparentBackground) 0f else settings.backgroundAlpha
    val bgColor = Color(settings.clockBackgroundColorArgb).copy(alpha = effectiveBgAlpha)

    val borderAlpha = if (!settings.showBorder || settings.transparentBackground) {
        0f
    } else {
        (effectiveBgAlpha * 0.42f).coerceAtLeast(0.18f).coerceAtMost(0.45f)
    }
    val borderColor = if (quickEditExpanded) {
        Color(0xFF38BDF8)
    } else if (textColor.luminanceApprox() > 0.5f) {
        Color.White.copy(alpha = borderAlpha)
    } else {
        Color.Black.copy(alpha = borderAlpha)
    }

    val timePattern = remember(settings.is24Hour, settings.showSeconds) {
        when {
            settings.is24Hour && settings.showSeconds -> "HH:mm:ss"
            settings.is24Hour -> "HH:mm"
            settings.showSeconds -> "hh:mm:ss"
            else -> "hh:mm"
        }
    }

    val formattedTime = remember(currentTimeMillis, timePattern) {
        SimpleDateFormat(timePattern, Locale.getDefault()).format(Date(currentTimeMillis))
    }

    val amPmLabel = remember(currentTimeMillis, settings.is24Hour, settings.showAmPm) {
        if (settings.is24Hour || !settings.showAmPm) "" else {
            SimpleDateFormat("a", Locale.getDefault()).format(Date(currentTimeMillis))
        }
    }

    val formattedDate = remember(currentTimeMillis, settings.dateDisplayMode) {
        when (settings.dateDisplayMode) {
            DateDisplayMode.DAY_AND_DATE ->
                SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date(currentTimeMillis))
            DateDisplayMode.DATE_ONLY ->
                SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(currentTimeMillis))
            DateDisplayMode.DAY_ONLY ->
                SimpleDateFormat("EEE", Locale.getDefault()).format(Date(currentTimeMillis))
            DateDisplayMode.HIDDEN -> ""
        }
    }

    val textShadow = when {
        !settings.showShadow -> Shadow.None
        settings.transparentBackground || effectiveBgAlpha < 0.35f -> Shadow(
            color = Color.Black.copy(alpha = 0.70f),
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
    val showShortcutsArrow = settings.shortcutsEnabled &&
        settings.shortcuts.isNotEmpty() &&
        settings.tapClockTogglesShortcuts &&
        settings.showExpandArrow

    val baseHorizontalPad = if (settings.clockShape == ClockShape.CIRCLE) 16f else 14f
    val baseVerticalPad = if (settings.clockShape == ClockShape.CIRCLE) 16f else 8f

    Column(
        modifier = modifier
            .alpha(settings.overallAlpha.coerceIn(0.25f, 1.0f))
            .semantics { contentDescription = cdClock },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val clockBoxModifier = Modifier
            .then(
                if (settings.clockShape == ClockShape.CIRCLE) {
                    Modifier.defaultMinSize(
                        minWidth = (64 * scale * padScale.coerceAtMost(1.25f)).dp,
                        minHeight = (64 * scale * padScale.coerceAtMost(1.25f)).dp
                    )
                } else {
                    Modifier
                }
            )
            .then(
                if (settings.showShadow && !settings.transparentBackground && effectiveBgAlpha > 0.15f) {
                    Modifier.shadow(
                        elevation = (10 * scale).dp,
                        shape = containerShape,
                        ambientColor = Color.Black.copy(alpha = 0.35f),
                        spotColor = Color.Black.copy(alpha = 0.35f)
                    )
                } else {
                    Modifier
                }
            )
            .clip(containerShape)
            .background(bgColor)
            .then(
                if (quickEditExpanded || (settings.showBorder && borderAlpha > 0.02f)) {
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
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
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
            if (settings.clockLayoutMode == ClockLayoutMode.STACKED) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy((4 * scale).dp)
                ) {
                    TimeRow(
                        formattedTime = formattedTime,
                        amPmLabel = amPmLabel,
                        scale = scale,
                        textColor = textColor,
                        textShadow = textShadow
                    )

                    if (formattedDate.isNotEmpty() && settings.showDivider) {
                        Box(
                            modifier = Modifier
                                .width((32 * scale).dp)
                                .height(1.dp)
                                .background(textColor.copy(alpha = 0.28f))
                        )
                    }

                    if (formattedDate.isNotEmpty() || showShortcutsArrow) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy((4 * scale).dp)
                        ) {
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
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy((8 * scale).dp)
                ) {
                    TimeRow(
                        formattedTime = formattedTime,
                        amPmLabel = amPmLabel,
                        scale = scale,
                        textColor = textColor,
                        textShadow = textShadow
                    )

                    if (formattedDate.isNotEmpty()) {
                        if (settings.showDivider) {
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height((16 * scale).dp)
                                    .background(textColor.copy(alpha = 0.28f))
                            )
                        }
                        Text(
                            text = formattedDate,
                            style = TextStyle(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = (11.5 * scale).sp,
                                color = textColor.copy(alpha = 0.90f),
                                shadow = textShadow
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
                            modifier = Modifier.size((16 * scale).dp)
                        )
                    }
                }
            }
        }

        // On-Screen Quick Edit Bar (Long-Press the floating clock)
        AnimatedVisibility(
            visible = quickEditExpanded,
            enter = expandVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ) + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Row(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .shadow(10.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color(0xFF0F172A).copy(alpha = 0.92f))
                    .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f), CircleShape)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickActionCircleButton(
                    icon = Icons.Rounded.Remove,
                    tint = Color.White,
                    onClick = { onQuickScaleDelta?.invoke(-0.15f) }
                )
                QuickActionCircleButton(
                    icon = Icons.Rounded.Add,
                    tint = Color.White,
                    onClick = { onQuickScaleDelta?.invoke(0.15f) }
                )
                QuickActionCircleButton(
                    icon = Icons.Rounded.AutoAwesomeMosaic,
                    tint = Color(0xFF38BDF8),
                    onClick = { onQuickCycleShape?.invoke() }
                )
                if (onQuickHideClock != null) {
                    QuickActionCircleButton(
                        icon = Icons.Rounded.Close,
                        tint = Color(0xFFFB7185),
                        onClick = onQuickHideClock
                    )
                }
                if (onQuickCloseEdit != null) {
                    QuickActionCircleButton(
                        icon = Icons.Rounded.Check,
                        tint = Color(0xFF34D399),
                        onClick = onQuickCloseEdit
                    )
                }
            }
        }

        // Expandable Floating Shortcuts Bar
        AnimatedVisibility(
            visible = settings.shortcutsEnabled && shortcutsExpanded && settings.shortcuts.isNotEmpty(),
            enter = expandVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ) + fadeIn(),
            exit = shrinkVertically() + fadeOut()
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
                    .shadow(10.dp, barShape)
                    .clip(barShape)
                    .background(barBg)
                    .border(1.dp, barBorder, barShape)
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

@Composable
private fun TimeRow(
    formattedTime: String,
    amPmLabel: String,
    scale: Float,
    textColor: Color,
    textShadow: Shadow
) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            text = formattedTime,
            style = TextStyle(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (22 * scale).sp,
                letterSpacing = (-0.5).sp,
                color = textColor,
                shadow = textShadow,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1
        )
        if (amPmLabel.isNotEmpty()) {
            Spacer(modifier = Modifier.width((4 * scale).dp))
            Text(
                text = amPmLabel,
                style = TextStyle(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (10 * scale).sp,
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
private fun QuickActionCircleButton(
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.12f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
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
