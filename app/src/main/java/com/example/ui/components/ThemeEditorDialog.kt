package com.example.ui.components

import android.graphics.Color as AndroidColor
import android.graphics.drawable.Drawable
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BorderStyle
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.Gradient
import androidx.compose.material.icons.rounded.HorizontalRule
import androidx.compose.material.icons.rounded.LayersClear
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.ClockFontStyle
import com.example.model.ClockFontWeight
import com.example.model.ClockLayoutMode
import com.example.model.ClockSettings
import com.example.model.ClockShape
import com.example.model.ClockVisualTheme
import com.example.model.DateDisplayMode
import com.example.model.UserCustomTheme
import com.example.ui.theme.ClockColorPalettes
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

private enum class EditorColorTarget {
    BACKGROUND,
    GRADIENT,
    TEXT,
    BORDER,
    ACCENT_DOT
}

private enum class EditorToolTab {
    COLORS_FX,
    SHAPE_FONT,
    ELEMENTS
}

private val badgeChoices = listOf("", "⏰", "⚡", "🔥", "🌙", "💎", "🚀", "🎯")

@Composable
fun ThemeEditorDialog(
    initialTheme: UserCustomTheme?,
    baseSettings: ClockSettings,
    resolveAppIcon: (String) -> Drawable?,
    onDismiss: () -> Unit,
    onSaveAndApply: (UserCustomTheme) -> Unit
) {
    val defaultName = stringResource(R.string.editor_default_theme_name)
    var draft by remember(initialTheme) {
        mutableStateOf(
            initialTheme ?: UserCustomTheme(
                id = UUID.randomUUID().toString(),
                name = defaultName,
                clockShape = baseSettings.clockShape,
                customCornerRadiusDp = baseSettings.customCornerRadiusDp,
                clockLayoutMode = baseSettings.clockLayoutMode,
                clockFontStyle = baseSettings.clockFontStyle,
                clockFontWeight = baseSettings.clockFontWeight,
                clockScale = baseSettings.clockScale,
                clockPaddingScale = baseSettings.clockPaddingScale,
                compactMode = baseSettings.compactMode,
                clockTextColorArgb = baseSettings.clockTextColorArgb,
                clockBackgroundColorArgb = baseSettings.clockBackgroundColorArgb,
                gradientEnabled = baseSettings.gradientEnabled,
                clockGradientColorArgb = baseSettings.clockGradientColorArgb,
                glowEnabled = baseSettings.glowEnabled,
                badgeEmoji = baseSettings.badgeEmoji,
                customBorderColorArgb = baseSettings.customBorderColorArgb,
                useCustomBorderColor = baseSettings.useCustomBorderColor,
                accentDotColorArgb = baseSettings.accentDotColorArgb,
                showAccentDot = baseSettings.showAccentDot,
                backgroundAlpha = baseSettings.backgroundAlpha,
                transparentBackground = baseSettings.transparentBackground,
                showBorder = baseSettings.showBorder,
                borderWidthDp = baseSettings.borderWidthDp,
                showShadow = baseSettings.showShadow,
                showDivider = baseSettings.showDivider,
                showSeconds = baseSettings.showSeconds,
                showBattery = baseSettings.showBattery,
                dateDisplayMode = baseSettings.dateDisplayMode
            )
        )
    }

    var activeTab by remember { mutableStateOf(EditorToolTab.COLORS_FX) }
    var activeColorTarget by remember { mutableStateOf(EditorColorTarget.BACKGROUND) }

    val previewSettings = remember(draft, baseSettings) {
        baseSettings.copy(
            clockVisualTheme = ClockVisualTheme.CUSTOM,
            clockShape = draft.clockShape,
            customCornerRadiusDp = draft.customCornerRadiusDp,
            clockLayoutMode = draft.clockLayoutMode,
            clockFontStyle = draft.clockFontStyle,
            clockFontWeight = draft.clockFontWeight,
            clockScale = draft.clockScale,
            clockPaddingScale = draft.clockPaddingScale,
            compactMode = draft.compactMode,
            clockTextColorArgb = draft.clockTextColorArgb,
            clockBackgroundColorArgb = draft.clockBackgroundColorArgb,
            gradientEnabled = draft.gradientEnabled,
            clockGradientColorArgb = draft.clockGradientColorArgb,
            glowEnabled = draft.glowEnabled,
            badgeEmoji = draft.badgeEmoji,
            customBorderColorArgb = draft.customBorderColorArgb,
            useCustomBorderColor = draft.useCustomBorderColor,
            accentDotColorArgb = draft.accentDotColorArgb,
            showAccentDot = draft.showAccentDot,
            backgroundAlpha = draft.backgroundAlpha,
            transparentBackground = draft.transparentBackground,
            showBorder = draft.showBorder,
            borderWidthDp = draft.borderWidthDp,
            showShadow = draft.showShadow,
            showDivider = draft.showDivider,
            showSeconds = draft.showSeconds,
            showBattery = draft.showBattery,
            dateDisplayMode = draft.dateDisplayMode
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("theme_editor_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.action_cancel)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.editor_title),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val finalTheme = draft.copy(
                                    name = draft.name.trim().ifEmpty { defaultName }
                                )
                                onSaveAndApply(finalTheme)
                            },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("theme_editor_save_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.editor_save_apply))
                        }
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                LivePreviewStage(
                    settings = previewSettings,
                    shortcutsExpanded = false,
                    onToggleShortcuts = {},
                    onShortcutClick = {},
                    resolveAppIcon = resolveAppIcon,
                    compact = true,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )

                // Quick Randomizer + Scrollable Icon-Labeled Tool Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabs = listOf(
                        Triple(EditorToolTab.COLORS_FX, R.string.editor_tab_colors_fx, Icons.Rounded.ColorLens),
                        Triple(EditorToolTab.SHAPE_FONT, R.string.editor_tab_shape_font, Icons.Rounded.AutoAwesomeMosaic),
                        Triple(EditorToolTab.ELEMENTS, R.string.editor_tab_elements, Icons.Rounded.Tune)
                    )
                    tabs.forEach { (tab, labelRes, icon) ->
                        FilterChip(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            leadingIcon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(stringResource(labelRes), maxLines = 1) },
                            modifier = Modifier.testTag("editor_tab_${tab.name.lowercase()}")
                        )
                    }

                    FilledTonalButton(
                        onClick = { draft = randomizeDraft(draft) },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("editor_randomize_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Casino,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.editor_randomize),
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (activeTab) {
                        EditorToolTab.COLORS_FX -> {
                            item {
                                HyperCard {
                                    HyperSectionTitle(
                                        title = stringResource(R.string.editor_name_section),
                                        icon = Icons.Rounded.AutoAwesome
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedTextField(
                                        value = draft.name,
                                        onValueChange = { draft = draft.copy(name = it.take(28)) },
                                        label = { Text(stringResource(R.string.editor_name_hint)) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("theme_editor_name_input")
                                    )
                                }
                            }

                            item {
                                val targetArgb = when (activeColorTarget) {
                                    EditorColorTarget.BACKGROUND -> draft.clockBackgroundColorArgb
                                    EditorColorTarget.GRADIENT -> draft.clockGradientColorArgb
                                    EditorColorTarget.TEXT -> draft.clockTextColorArgb
                                    EditorColorTarget.BORDER -> draft.customBorderColorArgb
                                    EditorColorTarget.ACCENT_DOT -> draft.accentDotColorArgb
                                }

                                HyperCard {
                                    HyperSectionTitle(
                                        title = stringResource(R.string.editor_color_studio),
                                        icon = Icons.Rounded.ColorLens
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val targets = listOf(
                                            EditorColorTarget.BACKGROUND to R.string.editor_color_bg,
                                            EditorColorTarget.GRADIENT to R.string.editor_color_gradient,
                                            EditorColorTarget.TEXT to R.string.editor_color_text,
                                            EditorColorTarget.BORDER to R.string.editor_color_border,
                                            EditorColorTarget.ACCENT_DOT to R.string.editor_color_dot
                                        )
                                        targets.forEach { (target, labelRes) ->
                                            val dotColor = when (target) {
                                                EditorColorTarget.BACKGROUND -> Color(draft.clockBackgroundColorArgb)
                                                EditorColorTarget.GRADIENT -> Color(draft.clockGradientColorArgb)
                                                EditorColorTarget.TEXT -> Color(draft.clockTextColorArgb)
                                                EditorColorTarget.BORDER -> Color(draft.customBorderColorArgb)
                                                EditorColorTarget.ACCENT_DOT -> Color(draft.accentDotColorArgb)
                                            }
                                            FilterChip(
                                                selected = activeColorTarget == target,
                                                onClick = { activeColorTarget = target },
                                                label = { Text(stringResource(labelRes), maxLines = 1) },
                                                leadingIcon = {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(14.dp)
                                                            .clip(CircleShape)
                                                            .background(dotColor)
                                                            .border(
                                                                1.dp,
                                                                MaterialTheme.colorScheme.outline,
                                                                CircleShape
                                                            )
                                                    )
                                                },
                                                modifier = Modifier.testTag("editor_color_target_${target.name.lowercase()}")
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    FreeColorMixer(
                                        currentArgb = targetArgb,
                                        swatches = if (activeColorTarget == EditorColorTarget.BACKGROUND ||
                                            activeColorTarget == EditorColorTarget.GRADIENT
                                        ) {
                                            ClockColorPalettes.backgroundColors
                                        } else {
                                            ClockColorPalettes.textColors
                                        },
                                        onColorChanged = { newArgb ->
                                            draft = when (activeColorTarget) {
                                                EditorColorTarget.BACKGROUND -> draft.copy(
                                                    clockBackgroundColorArgb = newArgb,
                                                    transparentBackground = false
                                                )
                                                EditorColorTarget.GRADIENT -> draft.copy(
                                                    clockGradientColorArgb = newArgb,
                                                    gradientEnabled = true,
                                                    transparentBackground = false
                                                )
                                                EditorColorTarget.TEXT -> draft.copy(clockTextColorArgb = newArgb)
                                                EditorColorTarget.BORDER -> draft.copy(
                                                    customBorderColorArgb = newArgb,
                                                    useCustomBorderColor = true,
                                                    showBorder = true
                                                )
                                                EditorColorTarget.ACCENT_DOT -> draft.copy(
                                                    accentDotColorArgb = newArgb,
                                                    showAccentDot = true
                                                )
                                            }
                                        }
                                    )
                                }
                            }

                            item {
                                HyperCard {
                                    HyperToggleRow(
                                        title = stringResource(R.string.label_gradient_bg),
                                        subtitle = stringResource(R.string.label_gradient_bg_desc),
                                        checked = draft.gradientEnabled,
                                        onCheckedChange = {
                                            draft = draft.copy(
                                                gradientEnabled = it,
                                                transparentBackground = if (it) false else draft.transparentBackground
                                            )
                                        },
                                        icon = Icons.Rounded.Gradient,
                                        testTag = "editor_gradient_switch"
                                    )
                                    HyperToggleRow(
                                        title = stringResource(R.string.label_neon_glow),
                                        subtitle = stringResource(R.string.label_neon_glow_desc),
                                        checked = draft.glowEnabled,
                                        onCheckedChange = { draft = draft.copy(glowEnabled = it) },
                                        icon = Icons.Rounded.Flare,
                                        testTag = "editor_glow_switch"
                                    )
                                    HyperToggleRow(
                                        title = stringResource(R.string.label_transparent_bg),
                                        checked = draft.transparentBackground,
                                        onCheckedChange = { draft = draft.copy(transparentBackground = it) },
                                        icon = Icons.Rounded.VisibilityOff,
                                        testTag = "editor_transparent_switch"
                                    )
                                    HyperSliderRow(
                                        label = stringResource(R.string.label_bg_opacity),
                                        valueText = "${(draft.backgroundAlpha * 100).roundToInt()}%",
                                        value = draft.backgroundAlpha,
                                        valueRange = 0f..1f,
                                        enabled = !draft.transparentBackground,
                                        onValueChange = { draft = draft.copy(backgroundAlpha = it) },
                                        testTag = "editor_bg_alpha_slider"
                                    )
                                }
                            }
                        }

                        EditorToolTab.SHAPE_FONT -> {
                            item {
                                HyperCard {
                                    HyperSectionTitle(
                                        title = stringResource(R.string.label_badge_emoji),
                                        icon = Icons.Rounded.EmojiEmotions
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        badgeChoices.forEach { emoji ->
                                            FilterChip(
                                                selected = draft.badgeEmoji == emoji,
                                                onClick = { draft = draft.copy(badgeEmoji = emoji) },
                                                label = {
                                                    Text(
                                                        text = if (emoji.isEmpty()) stringResource(R.string.badge_none) else emoji,
                                                        fontSize = if (emoji.isEmpty()) 12.sp else 16.sp
                                                    )
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            item {
                                HyperCard {
                                    HyperSectionTitle(
                                        title = stringResource(R.string.section_shape_layout),
                                        icon = Icons.Rounded.AutoAwesomeMosaic
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        ClockShape.entries.forEach { shape ->
                                            val labelRes = when (shape) {
                                                ClockShape.PILL -> R.string.clock_shape_pill
                                                ClockShape.SQUIRCLE -> R.string.clock_shape_squircle
                                                ClockShape.ROUNDED -> R.string.clock_shape_rounded
                                                ClockShape.CIRCLE -> R.string.clock_shape_circle
                                                ClockShape.SHARP -> R.string.clock_shape_sharp
                                                ClockShape.CUT -> R.string.clock_shape_cut
                                            }
                                            FilterChip(
                                                selected = draft.clockShape == shape,
                                                onClick = { draft = draft.copy(clockShape = shape) },
                                                label = { Text(stringResource(labelRes)) }
                                            )
                                        }
                                    }

                                    if (draft.clockShape == ClockShape.ROUNDED || draft.clockShape == ClockShape.CUT) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        HyperSliderRow(
                                            label = stringResource(R.string.label_corner_radius),
                                            valueText = "${draft.customCornerRadiusDp} dp",
                                            value = draft.customCornerRadiusDp.toFloat(),
                                            valueRange = 0f..36f,
                                            onValueChange = { draft = draft.copy(customCornerRadiusDp = it.roundToInt()) },
                                            testTag = "editor_corner_radius"
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                        SegmentedButton(
                                            selected = draft.clockLayoutMode == ClockLayoutMode.HORIZONTAL,
                                            onClick = { draft = draft.copy(clockLayoutMode = ClockLayoutMode.HORIZONTAL) },
                                            shape = SegmentedButtonDefaults.itemShape(0, 2)
                                        ) {
                                            Text(stringResource(R.string.layout_horizontal))
                                        }
                                        SegmentedButton(
                                            selected = draft.clockLayoutMode == ClockLayoutMode.STACKED,
                                            onClick = { draft = draft.copy(clockLayoutMode = ClockLayoutMode.STACKED) },
                                            shape = SegmentedButtonDefaults.itemShape(1, 2)
                                        ) {
                                            Text(stringResource(R.string.layout_stacked))
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    HyperToggleRow(
                                        title = stringResource(R.string.label_compact_mode),
                                        checked = draft.compactMode,
                                        onCheckedChange = { draft = draft.copy(compactMode = it) },
                                        icon = Icons.Rounded.Compress,
                                        testTag = "editor_compact_switch"
                                    )
                                    HyperSliderRow(
                                        label = stringResource(R.string.label_clock_size),
                                        valueText = "${(draft.clockScale * 100).roundToInt()}%",
                                        value = draft.clockScale,
                                        valueRange = 0.45f..2.40f,
                                        onValueChange = { draft = draft.copy(clockScale = it) },
                                        testTag = "editor_scale_slider"
                                    )
                                    HyperSliderRow(
                                        label = stringResource(R.string.label_clock_padding),
                                        valueText = "${(draft.clockPaddingScale * 100).roundToInt()}%",
                                        value = draft.clockPaddingScale,
                                        valueRange = 0.30f..1.80f,
                                        onValueChange = { draft = draft.copy(clockPaddingScale = it) },
                                        testTag = "editor_padding_slider"
                                    )
                                }
                            }

                            item {
                                val fonts = listOf(
                                    ClockFontStyle.OUTFIT to R.string.font_outfit,
                                    ClockFontStyle.MONO to R.string.font_mono,
                                    ClockFontStyle.CONDENSED to R.string.font_condensed,
                                    ClockFontStyle.CYBER to R.string.font_cyber,
                                    ClockFontStyle.DISPLAY to R.string.font_display,
                                    ClockFontStyle.ROUNDED_SANS to R.string.font_clean
                                )
                                HyperCard {
                                    HyperSectionTitle(
                                        title = stringResource(R.string.label_clock_font),
                                        icon = Icons.Rounded.FontDownload
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        fonts.chunked(2).forEach { pair ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                pair.forEach { (fontStyle, labelRes) ->
                                                    val selected = draft.clockFontStyle == fontStyle
                                                    val cardShape = RoundedCornerShape(12.dp)
                                                    Surface(
                                                        shape = cardShape,
                                                        color = if (selected) {
                                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                                        } else {
                                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                                        },
                                                        border = BorderStroke(
                                                            width = if (selected) 1.5.dp else 1.dp,
                                                            color = if (selected) MaterialTheme.colorScheme.primary
                                                            else MaterialTheme.colorScheme.outlineVariant
                                                        ),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(cardShape)
                                                            .clickable { draft = draft.copy(clockFontStyle = fontStyle) }
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.SpaceBetween
                                                        ) {
                                                            Text(
                                                                text = stringResource(labelRes),
                                                                style = MaterialTheme.typography.labelMedium,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                            Text(
                                                                text = "12:45",
                                                                style = TextStyle(
                                                                    fontFamily = clockFontFamilyFor(fontStyle),
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontSize = 14.sp,
                                                                    color = if (selected) MaterialTheme.colorScheme.primary
                                                                    else MaterialTheme.colorScheme.onSurface
                                                                )
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                        val weights = listOf(
                                            ClockFontWeight.BOLD to R.string.weight_bold,
                                            ClockFontWeight.MEDIUM to R.string.weight_medium,
                                            ClockFontWeight.LIGHT to R.string.weight_light
                                        )
                                        weights.forEachIndexed { idx, (weight, labelRes) ->
                                            SegmentedButton(
                                                selected = draft.clockFontWeight == weight,
                                                onClick = { draft = draft.copy(clockFontWeight = weight) },
                                                shape = SegmentedButtonDefaults.itemShape(idx, weights.size)
                                            ) {
                                                Text(stringResource(labelRes), maxLines = 1)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        EditorToolTab.ELEMENTS -> {
                            item {
                                HyperCard {
                                    HyperSectionTitle(
                                        title = stringResource(R.string.editor_effects_elements),
                                        icon = Icons.Rounded.Tune
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    HyperToggleRow(
                                        title = stringResource(R.string.label_show_accent_dot),
                                        checked = draft.showAccentDot,
                                        onCheckedChange = { draft = draft.copy(showAccentDot = it) },
                                        icon = Icons.Rounded.FiberManualRecord,
                                        testTag = "editor_accent_dot_switch"
                                    )

                                    HyperToggleRow(
                                        title = stringResource(R.string.label_show_border),
                                        checked = draft.showBorder,
                                        onCheckedChange = { draft = draft.copy(showBorder = it) },
                                        icon = Icons.Rounded.BorderStyle,
                                        testTag = "editor_border_switch"
                                    )

                                    if (draft.showBorder && !draft.transparentBackground) {
                                        HyperSliderRow(
                                            label = stringResource(R.string.label_border_width),
                                            valueText = String.format(Locale.US, "%.1f dp", draft.borderWidthDp),
                                            value = draft.borderWidthDp,
                                            valueRange = 0.5f..3.5f,
                                            onValueChange = { draft = draft.copy(borderWidthDp = it) },
                                            testTag = "editor_border_width_slider"
                                        )
                                    }

                                    HyperToggleRow(
                                        title = stringResource(R.string.label_show_shadow),
                                        checked = draft.showShadow,
                                        onCheckedChange = { draft = draft.copy(showShadow = it) },
                                        icon = Icons.Rounded.LayersClear,
                                        testTag = "editor_shadow_switch"
                                    )

                                    HyperToggleRow(
                                        title = stringResource(R.string.label_show_seconds),
                                        checked = draft.showSeconds,
                                        onCheckedChange = { draft = draft.copy(showSeconds = it) },
                                        icon = Icons.Rounded.Timer,
                                        testTag = "editor_seconds_switch"
                                    )

                                    HyperToggleRow(
                                        title = stringResource(R.string.label_show_battery),
                                        checked = draft.showBattery,
                                        onCheckedChange = { draft = draft.copy(showBattery = it) },
                                        icon = Icons.Rounded.BatteryChargingFull,
                                        testTag = "editor_battery_switch"
                                    )

                                    HyperToggleRow(
                                        title = stringResource(R.string.label_show_divider),
                                        checked = draft.showDivider,
                                        onCheckedChange = { draft = draft.copy(showDivider = it) },
                                        icon = Icons.Rounded.HorizontalRule,
                                        testTag = "editor_divider_switch"
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = stringResource(R.string.label_date_mode),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        DateDisplayMode.entries.forEach { mode ->
                                            val labelRes = when (mode) {
                                                DateDisplayMode.DAY_AND_DATE -> R.string.date_mode_full
                                                DateDisplayMode.DATE_ONLY -> R.string.date_mode_date_only
                                                DateDisplayMode.SHORT_NUMERIC -> R.string.date_mode_short_numeric
                                                DateDisplayMode.DAY_ONLY -> R.string.date_mode_day_only
                                                DateDisplayMode.HIDDEN -> R.string.date_mode_hidden
                                            }
                                            FilterChip(
                                                selected = draft.dateDisplayMode == mode,
                                                onClick = { draft = draft.copy(dateDisplayMode = mode) },
                                                label = { Text(stringResource(labelRes)) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}

private data class HarmoniousPreset(
    val bg1: Long,
    val bg2: Long,
    val text: Long,
    val border: Long,
    val dot: Long
)

private val randomPalettes = listOf(
    HarmoniousPreset(0xFF0F172AL, 0xFF1E3A8AL, 0xFFF8FAACL, 0xFF38BDF8L, 0xFF38BDF8L),
    HarmoniousPreset(0xFF2E1065L, 0xFF831843L, 0xFFFFFFFFL, 0xFFF472B6L, 0xFFF472B6L),
    HarmoniousPreset(0xFF064E3BL, 0xFF0F766EL, 0xFFECFDF5L, 0xFF34D399L, 0xFFA7F3D0L),
    HarmoniousPreset(0xFF18181BL, 0xFF3F3F46L, 0xFFFBBF24L, 0xFFF59E0BL, 0xFFEF4444L),
    HarmoniousPreset(0xFF450A0AL, 0xFF9A3412L, 0xFFFFEDD5L, 0xFFFB923CL, 0xFFFDBA74L),
    HarmoniousPreset(0xFFF8FAFCL, 0xFFE0E7FFL, 0xFF0F172AL, 0xFF6366F1L, 0xFF4F46E5L)
)

private fun randomizeDraft(current: UserCustomTheme): UserCustomTheme {
    val palette = randomPalettes.random()
    val shapes = ClockShape.entries.filter { it != ClockShape.CIRCLE }
    val fonts = ClockFontStyle.entries
    val badges = badgeChoices
    return current.copy(
        clockBackgroundColorArgb = palette.bg1,
        clockGradientColorArgb = palette.bg2,
        clockTextColorArgb = palette.text,
        customBorderColorArgb = palette.border,
        useCustomBorderColor = true,
        accentDotColorArgb = palette.dot,
        gradientEnabled = true,
        glowEnabled = listOf(true, false).random(),
        transparentBackground = false,
        showBorder = true,
        clockShape = shapes.random(),
        clockFontStyle = fonts.random(),
        badgeEmoji = badges.random()
    )
}

@Composable
private fun FreeColorMixer(
    currentArgb: Long,
    swatches: List<Long>,
    onColorChanged: (Long) -> Unit
) {
    val hsv = remember(currentArgb) {
        FloatArray(3).also {
            AndroidColor.colorToHSV(currentArgb.toInt(), it)
        }
    }
    var hue by remember(currentArgb) { mutableStateOf(hsv[0]) }
    var saturation by remember(currentArgb) { mutableStateOf(hsv[1]) }
    var brightness by remember(currentArgb) { mutableStateOf(hsv[2]) }

    fun emitColor(h: Float, s: Float, v: Float) {
        val intColor = AndroidColor.HSVToColor(0xFF, floatArrayOf(h, s, v))
        onColorChanged(intColor.toLong() and 0xFFFFFFFFL)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            swatches.forEach { argb ->
                val selected = argb == currentArgb
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(argb))
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline,
                            shape = CircleShape
                        )
                        .clickable { onColorChanged(argb) }
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Red,
                            Color.Yellow,
                            Color.Green,
                            Color.Cyan,
                            Color.Blue,
                            Color.Magenta,
                            Color.Red
                        )
                    )
                )
        )
        Slider(
            value = hue,
            onValueChange = {
                hue = it
                emitColor(it, saturation.coerceAtLeast(0.15f), brightness.coerceAtLeast(0.25f))
            },
            valueRange = 0f..360f,
            colors = SliderDefaults.colors(
                thumbColor = Color(currentArgb),
                activeTrackColor = Color.Transparent,
                inactiveTrackColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth()
        )

        HyperSliderRow(
            label = stringResource(R.string.editor_saturation),
            valueText = "${(saturation * 100).roundToInt()}%",
            value = saturation,
            valueRange = 0f..1f,
            onValueChange = {
                saturation = it
                emitColor(hue, it, brightness)
            },
            testTag = "editor_color_saturation"
        )

        HyperSliderRow(
            label = stringResource(R.string.editor_brightness),
            valueText = "${(brightness * 100).roundToInt()}%",
            value = brightness,
            valueRange = 0f..1f,
            onValueChange = {
                brightness = it
                emitColor(hue, saturation, it)
            },
            testTag = "editor_color_brightness"
        )
    }
}
