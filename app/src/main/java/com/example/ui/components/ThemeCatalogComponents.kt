package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import com.example.model.ClockFontStyle
import com.example.model.ClockShape
import com.example.model.ClockVisualTheme

data class ThemeCardSpec(
    val theme: ClockVisualTheme,
    val titleRes: Int,
    val subtitleRes: Int,
    val previewBg: Color,
    val previewText: Color,
    val previewBorder: Color,
    val previewShape: ClockShape,
    val previewFont: ClockFontStyle,
    val accentDot: Color? = null,
    val previewTimeText: String = "14:25"
)

object ClockThemeCatalog {
    val allThemes: List<ThemeCardSpec> = listOf(
        ThemeCardSpec(
            theme = ClockVisualTheme.HYPER_OS,
            titleRes = R.string.theme_hyper_os,
            subtitleRes = R.string.theme_hyper_os_desc,
            previewBg = Color(0xFF0F172A),
            previewText = Color.White,
            previewBorder = Color.White.copy(alpha = 0.25f),
            previewShape = ClockShape.SQUIRCLE,
            previewFont = ClockFontStyle.OUTFIT,
            accentDot = Color(0xFF38BDF8)
        ),
        ThemeCardSpec(
            theme = ClockVisualTheme.BLACK_GLASS,
            titleRes = R.string.theme_black_glass,
            subtitleRes = R.string.theme_black_glass_desc,
            previewBg = Color(0xFF000000).copy(alpha = 0.44f),
            previewText = Color.White,
            previewBorder = Color.White.copy(alpha = 0.22f),
            previewShape = ClockShape.PILL,
            previewFont = ClockFontStyle.OUTFIT,
            previewTimeText = "14:25:38"
        ),
        ThemeCardSpec(
            theme = ClockVisualTheme.DYNAMIC_ISLAND,
            titleRes = R.string.theme_dynamic_island,
            subtitleRes = R.string.theme_dynamic_island_desc,
            previewBg = Color(0xFF000000),
            previewText = Color.White,
            previewBorder = Color.White.copy(alpha = 0.18f),
            previewShape = ClockShape.PILL,
            previewFont = ClockFontStyle.CONDENSED
        ),
        ThemeCardSpec(
            theme = ClockVisualTheme.NOTHING_DOT,
            titleRes = R.string.theme_nothing_dot,
            subtitleRes = R.string.theme_nothing_dot_desc,
            previewBg = Color(0xFF111111),
            previewText = Color.White,
            previewBorder = Color.White.copy(alpha = 0.22f),
            previewShape = ClockShape.SHARP,
            previewFont = ClockFontStyle.MONO,
            accentDot = Color(0xFFEF4444)
        ),
        ThemeCardSpec(
            theme = ClockVisualTheme.ONE_UI_FROST,
            titleRes = R.string.theme_one_ui,
            subtitleRes = R.string.theme_one_ui_desc,
            previewBg = Color(0xFFF8FAFC),
            previewText = Color(0xFF0F172A),
            previewBorder = Color(0xFFCBD5E1),
            previewShape = ClockShape.ROUNDED,
            previewFont = ClockFontStyle.ROUNDED_SANS
        ),
        ThemeCardSpec(
            theme = ClockVisualTheme.RETRO_CASIO,
            titleRes = R.string.theme_retro_casio,
            subtitleRes = R.string.theme_retro_casio_desc,
            previewBg = Color(0xFF0F2922),
            previewText = Color(0xFF34D399),
            previewBorder = Color(0xFF34D399).copy(alpha = 0.55f),
            previewShape = ClockShape.SHARP,
            previewFont = ClockFontStyle.CYBER
        ),
        ThemeCardSpec(
            theme = ClockVisualTheme.PIXEL_PASTEL,
            titleRes = R.string.theme_pixel_pastel,
            subtitleRes = R.string.theme_pixel_pastel_desc,
            previewBg = Color(0xFF0C2340),
            previewText = Color(0xFF60A5FA),
            previewBorder = Color(0xFF60A5FA).copy(alpha = 0.45f),
            previewShape = ClockShape.CIRCLE,
            previewFont = ClockFontStyle.DISPLAY
        ),
        ThemeCardSpec(
            theme = ClockVisualTheme.CYBER_NEON,
            titleRes = R.string.theme_cyber_neon,
            subtitleRes = R.string.theme_cyber_neon_desc,
            previewBg = Color(0xFF000000),
            previewText = Color(0xFF38BDF8),
            previewBorder = Color(0xFF38BDF8).copy(alpha = 0.75f),
            previewShape = ClockShape.CUT,
            previewFont = ClockFontStyle.CYBER
        )
    )
}

@Composable
fun ThemePreviewCard(
    spec: ThemeCardSpec,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compactTile: Boolean = false,
    testTagPrefix: String = "visual_theme"
) {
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
            color = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(cardShape)
            .clickable(onClick = onClick)
            .testTag("${testTagPrefix}_${spec.theme.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(if (compactTile) 9.dp else 10.dp),
            verticalArrangement = Arrangement.spacedBy(if (compactTile) 5.dp else 6.dp)
        ) {
            val pillShape = clockShapeFor(spec.previewShape, 10, 0.7f)
            Box(
                modifier = Modifier
                    .clip(pillShape)
                    .background(spec.previewBg)
                    .border(1.dp, spec.previewBorder, pillShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (spec.accentDot != null) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(spec.accentDot)
                        )
                    }
                    Text(
                        text = spec.previewTimeText,
                        style = TextStyle(
                            fontFamily = clockFontFamilyFor(spec.previewFont),
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compactTile) 13.sp else 14.sp,
                            color = spec.previewText
                        ),
                        maxLines = 1
                    )
                }
            }

            Text(
                text = stringResource(spec.titleRes),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (!compactTile) {
                Text(
                    text = stringResource(spec.subtitleRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
