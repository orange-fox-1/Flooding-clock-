package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ClipboardHistoryStore
import com.example.model.ClockSettings
import com.example.model.CrosshairStyle
import com.example.util.GoogleTranslateClient
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val CROSSHAIR_COLORS = listOf(
    0xFF34D399L, // Neon Emerald
    0xFFEF4444L, // Tactical Red
    0xFF38BDF8L, // Cyber Cyan
    0xFFFACC15L, // Gold Yellow
    0xFFF472B6L, // Arcade Pink
    0xFFFFFFFFL  // Pure White
)

@Composable
fun CrosshairCanvasOverlay(
    style: CrosshairStyle,
    colorArgb: Long,
    sizeDp: Int,
    strokeDp: Float,
    alpha: Float,
    modifier: Modifier = Modifier
) {
    val safeSize = sizeDp.coerceIn(12, 64)
    val safeStroke = strokeDp.coerceIn(1.0f, 5.0f)
    val tint = Color(colorArgb).copy(alpha = alpha.coerceIn(0.20f, 1.0f))

    Canvas(
        modifier = modifier
            .size(safeSize.dp)
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.minDimension / 2f
        val strokePx = safeStroke.dp.toPx()
        val gap = (radius * 0.28f).coerceAtLeast(strokePx * 1.4f)
        val dotRadius = (strokePx * 1.1f).coerceAtLeast(2.2.dp.toPx())

        // Subtle dark halo for visibility against bright skies/menus
        val haloTint = Color.Black.copy(alpha = (alpha * 0.45f).coerceIn(0.1f, 0.55f))
        val haloPx = strokePx + 1.5.dp.toPx()

        when (style) {
            CrosshairStyle.DOT -> {
                drawCircle(color = haloTint, radius = dotRadius + 1.4.dp.toPx(), center = Offset(cx, cy))
                drawCircle(color = tint, radius = dotRadius, center = Offset(cx, cy))
            }
            CrosshairStyle.CROSS -> {
                // Halo
                drawLine(haloTint, Offset(cx, 0f), Offset(cx, cy - gap), haloPx, StrokeCap.Round)
                drawLine(haloTint, Offset(cx, cy + gap), Offset(cx, size.height), haloPx, StrokeCap.Round)
                drawLine(haloTint, Offset(0f, cy), Offset(cx - gap, cy), haloPx, StrokeCap.Round)
                drawLine(haloTint, Offset(cx + gap, cy), Offset(size.width, cy), haloPx, StrokeCap.Round)
                // Foreground
                drawLine(tint, Offset(cx, 0f), Offset(cx, cy - gap), strokePx, StrokeCap.Round)
                drawLine(tint, Offset(cx, cy + gap), Offset(cx, size.height), strokePx, StrokeCap.Round)
                drawLine(tint, Offset(0f, cy), Offset(cx - gap, cy), strokePx, StrokeCap.Round)
                drawLine(tint, Offset(cx + gap, cy), Offset(size.width, cy), strokePx, StrokeCap.Round)
                drawCircle(tint, radius = (strokePx * 0.85f), center = Offset(cx, cy))
            }
            CrosshairStyle.CIRCLE_CROSS -> {
                drawCircle(haloTint, radius = radius * 0.65f, center = Offset(cx, cy), style = Stroke(haloPx))
                drawCircle(tint, radius = radius * 0.65f, center = Offset(cx, cy), style = Stroke(strokePx))

                drawLine(tint, Offset(cx, 0f), Offset(cx, cy - gap), strokePx, StrokeCap.Round)
                drawLine(tint, Offset(cx, cy + gap), Offset(cx, size.height), strokePx, StrokeCap.Round)
                drawLine(tint, Offset(0f, cy), Offset(cx - gap, cy), strokePx, StrokeCap.Round)
                drawLine(tint, Offset(cx + gap, cy), Offset(size.width, cy), strokePx, StrokeCap.Round)
                drawCircle(tint, radius = (strokePx * 0.9f), center = Offset(cx, cy))
            }
            CrosshairStyle.T_CROSS -> {
                drawLine(haloTint, Offset(cx, cy + gap), Offset(cx, size.height), haloPx, StrokeCap.Round)
                drawLine(haloTint, Offset(0f, cy), Offset(cx - gap, cy), haloPx, StrokeCap.Round)
                drawLine(haloTint, Offset(cx + gap, cy), Offset(size.width, cy), haloPx, StrokeCap.Round)

                drawLine(tint, Offset(cx, cy + gap), Offset(cx, size.height), strokePx, StrokeCap.Round)
                drawLine(tint, Offset(0f, cy), Offset(cx - gap, cy), strokePx, StrokeCap.Round)
                drawLine(tint, Offset(cx + gap, cy), Offset(size.width, cy), strokePx, StrokeCap.Round)
                drawCircle(tint, radius = (strokePx * 0.9f), center = Offset(cx, cy))
            }
            CrosshairStyle.DIAMOND -> {
                val d = radius * 0.78f
                val path = Path().apply {
                    moveTo(cx, cy - d)
                    lineTo(cx + d, cy)
                    lineTo(cx, cy + d)
                    lineTo(cx - d, cy)
                    close()
                }
                drawPath(path, haloTint, style = Stroke(haloPx))
                drawPath(path, tint, style = Stroke(strokePx))
                drawCircle(tint, radius = (strokePx * 0.9f), center = Offset(cx, cy))
            }
        }
    }
}

@Composable
fun MiniCrosshairBody(
    settings: ClockSettings,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectStyle: (CrosshairStyle) -> Unit,
    onSelectColor: (Long) -> Unit,
    onSizeChange: (Int) -> Unit,
    onStrokeChange: (Float) -> Unit,
    onAlphaChange: (Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Master toggle + live preview box
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF131D31))
                .border(
                    1.dp,
                    if (settings.crosshairEnabled) Color(settings.crosshairColorArgb).copy(alpha = 0.65f)
                    else Color.White.copy(alpha = 0.12f),
                    RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF070C17))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                CrosshairCanvasOverlay(
                    style = settings.crosshairStyle,
                    colorArgb = settings.crosshairColorArgb,
                    sizeDp = settings.crosshairSizeDp.coerceAtMost(38),
                    strokeDp = settings.crosshairStrokeDp,
                    alpha = settings.crosshairAlpha
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.crosshair_enable_label),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.crosshair_enable_desc),
                    fontSize = 10.sp,
                    color = Color(0xFF94A3B8),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Switch(
                checked = settings.crosshairEnabled,
                onCheckedChange = onToggleEnabled,
                modifier = Modifier.testTag("mini_crosshair_switch"),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFF34D399)
                )
            )
        }

        // Reticle Style Selector
        Text(
            text = stringResource(R.string.crosshair_style_label),
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFCBD5E1)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CrosshairStyle.entries.forEach { style ->
                val selected = settings.crosshairStyle == style
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected) Color(settings.crosshairColorArgb).copy(alpha = 0.22f)
                            else Color(0xFF152036)
                        )
                        .border(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) Color(settings.crosshairColorArgb) else Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelectStyle(style) },
                    contentAlignment = Alignment.Center
                ) {
                    CrosshairCanvasOverlay(
                        style = style,
                        colorArgb = settings.crosshairColorArgb,
                        sizeDp = 24,
                        strokeDp = 1.8f,
                        alpha = 1f
                    )
                }
            }
        }

        // Reticle Colors
        Text(
            text = stringResource(R.string.crosshair_color_label),
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFCBD5E1)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CROSSHAIR_COLORS.forEach { argb ->
                val selected = settings.crosshairColorArgb == argb
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(argb))
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.28f),
                            shape = CircleShape
                        )
                        .clickable { onSelectColor(argb) }
                )
            }
        }

        // Size & Opacity sliders
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF131D31))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = stringResource(R.string.crosshair_size_label, settings.crosshairSizeDp),
                fontSize = 10.5.sp,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )
            Slider(
                value = settings.crosshairSizeDp.toFloat(),
                onValueChange = { onSizeChange(it.roundToInt()) },
                valueRange = 14f..54f,
                colors = SliderDefaults.colors(
                    thumbColor = Color(settings.crosshairColorArgb),
                    activeTrackColor = Color(settings.crosshairColorArgb)
                ),
                modifier = Modifier.height(28.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.crosshair_alpha_label, (settings.crosshairAlpha * 100).roundToInt()),
                fontSize = 10.5.sp,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )
            Slider(
                value = settings.crosshairAlpha,
                onValueChange = onAlphaChange,
                valueRange = 0.25f..1.0f,
                colors = SliderDefaults.colors(
                    thumbColor = Color(settings.crosshairColorArgb),
                    activeTrackColor = Color(settings.crosshairColorArgb)
                ),
                modifier = Modifier.height(28.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.crosshair_stroke_label),
                fontSize = 10.5.sp,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )
            Slider(
                value = settings.crosshairStrokeDp,
                onValueChange = onStrokeChange,
                valueRange = 1.0f..4.2f,
                colors = SliderDefaults.colors(
                    thumbColor = Color(settings.crosshairColorArgb),
                    activeTrackColor = Color(settings.crosshairColorArgb)
                ),
                modifier = Modifier.height(28.dp)
            )
        }
    }
}

@Composable
fun MiniClipboardBody() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val entries by ClipboardHistoryStore.entries.collectAsState()
    val (ttsReady, tts) = rememberTtsHelper()
    val translatedMap = remember { mutableStateMapOf<String, String>() }
    val copiedToast = stringResource(R.string.clipboard_copied_msg)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0EA5E9).copy(alpha = 0.22f))
                    .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                    .clickable {
                        val captured = ClipboardHistoryStore.captureNow(context)
                        if (!captured) {
                            Toast.makeText(
                                context,
                                context.getString(R.string.mini_translate_clipboard_empty),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentPaste,
                    contentDescription = null,
                    tint = Color(0xFF38BDF8),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.size(5.dp))
                Text(
                    text = stringResource(R.string.clipboard_capture_btn),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (entries.any { !it.isPinned }) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF1E293B))
                        .clickable { ClipboardHistoryStore.clearUnpinned() }
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = stringResource(R.string.clipboard_clear_btn),
                        tint = Color(0xFFFDA4AF),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        if (entries.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF131D31))
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.clipboard_empty),
                    fontSize = 11.5.sp,
                    color = Color(0xFF94A3B8)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(entries, key = { it.id }) { item ->
                    val translated = translatedMap[item.id]
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (item.isPinned) Color(0xFF1E3A5F).copy(alpha = 0.65f)
                                else Color(0xFF131D31)
                            )
                            .border(
                                1.dp,
                                if (item.isPinned) Color(0xFF38BDF8).copy(alpha = 0.50f)
                                else Color.White.copy(alpha = 0.08f),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(9.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = item.text,
                            fontSize = 11.5.sp,
                            color = Color.White,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!translated.isNullOrBlank()) {
                            Text(
                                text = translated,
                                fontSize = 11.sp,
                                color = Color(0xFF34D399),
                                fontWeight = FontWeight.Medium,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF0F2922))
                                    .padding(horizontal = 7.dp, vertical = 4.dp)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF38BDF8).copy(alpha = 0.16f))
                                    .clickable {
                                        ClipboardHistoryStore.copyToClipboard(context, translated ?: item.text)
                                        Toast.makeText(context, copiedToast, Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(horizontal = 7.dp, vertical = 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = null,
                                        tint = Color(0xFF38BDF8),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.mini_msg_copy),
                                        fontSize = 10.sp,
                                        color = Color(0xFF38BDF8),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF34D399).copy(alpha = 0.16f))
                                    .clickable {
                                        scope.launch {
                                            val translated = GoogleTranslateClient.translate(
                                                text = item.text,
                                                sourceLang = "auto",
                                                targetLang = "ar"
                                            ).getOrNull()?.translatedText
                                            if (!translated.isNullOrBlank()) {
                                                translatedMap[item.id] = translated
                                            }
                                        }
                                    }
                                    .padding(horizontal = 7.dp, vertical = 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Translate,
                                        contentDescription = null,
                                        tint = Color(0xFF34D399),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.clipboard_translate_btn),
                                        fontSize = 10.sp,
                                        color = Color(0xFF34D399),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = stringResource(R.string.mini_msg_speak),
                                tint = Color(0xFFCBD5E1),
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable {
                                        speakText(tts, ttsReady, translated ?: item.text)
                                    }
                            )
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = null,
                                tint = if (item.isPinned) Color(0xFF38BDF8) else Color(0xFF64748B),
                                modifier = Modifier
                                    .size(16.dp)
                                    .alpha(if (item.isPinned) 1f else 0.7f)
                                    .clickable { ClipboardHistoryStore.togglePin(item.id) }
                            )
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                tint = Color(0xFFFB7185),
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { ClipboardHistoryStore.remove(item.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}
