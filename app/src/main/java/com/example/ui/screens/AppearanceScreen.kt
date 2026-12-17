package com.example.ui.screens

import android.graphics.drawable.Drawable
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.BorderStyle
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.Gradient
import androidx.compose.material.icons.rounded.HorizontalRule
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LayersClear
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import com.example.model.ClockFontWeight
import com.example.model.ClockLayoutMode
import com.example.model.ClockSettings
import com.example.model.ClockShape
import com.example.model.ClockVisualTheme
import com.example.model.DateDisplayMode
import com.example.model.ShortcutApp
import com.example.model.UserCustomTheme
import com.example.ui.components.ClockThemeCatalog
import com.example.ui.components.ColorSwatchRow
import com.example.ui.components.HyperCard
import com.example.ui.components.HyperSectionTitle
import com.example.ui.components.HyperSliderRow
import com.example.ui.components.HyperToggleRow
import com.example.ui.components.LivePreviewStage
import com.example.ui.components.ThemePreviewCard
import com.example.ui.components.clockFontFamilyFor
import com.example.ui.components.clockShapeFor
import com.example.ui.theme.ClockColorPalettes
import java.util.Locale
import kotlin.math.roundToInt

private enum class StyleSectionTab {
    THEMES,
    FONT_SHAPE,
    SIZE_COLORS,
    ELEMENTS
}

@Composable
fun AppearanceScreen(
    settings: ClockSettings,
    previewShortcutsExpanded: Boolean,
    onTogglePreviewShortcuts: () -> Unit,
    onApplyVisualTheme: (ClockVisualTheme) -> Unit,
    onOpenThemeEditor: (UserCustomTheme?) -> Unit,
    onApplyCustomTheme: (UserCustomTheme) -> Unit,
    onDeleteCustomTheme: (String) -> Unit,
    onSetClockShape: (ClockShape) -> Unit,
    onSetCustomCornerRadiusDp: (Int) -> Unit,
    onSetClockLayoutMode: (ClockLayoutMode) -> Unit,
    onSetClockFontStyle: (ClockFontStyle) -> Unit,
    onSetClockFontWeight: (ClockFontWeight) -> Unit,
    onSetCompactMode: (Boolean) -> Unit,
    onSetClockScale: (Float) -> Unit,
    onSetClockPaddingScale: (Float) -> Unit,
    onSetIs24Hour: (Boolean) -> Unit,
    onSetShowSeconds: (Boolean) -> Unit,
    onSetShowAmPm: (Boolean) -> Unit,
    onSetDateDisplayMode: (DateDisplayMode) -> Unit,
    onSetShowBattery: (Boolean) -> Unit,
    onSetShowFps: (Boolean) -> Unit,
    onSetShowNetSpeed: (Boolean) -> Unit = {},
    onSetShowBluetoothBadge: (Boolean) -> Unit = {},
    onSetShowDivider: (Boolean) -> Unit,
    onSetShowExpandArrow: (Boolean) -> Unit,
    onSetShowBorder: (Boolean) -> Unit,
    onSetBorderWidthDp: (Float) -> Unit,
    onSetShowShadow: (Boolean) -> Unit,
    onSetTransparentBackground: (Boolean) -> Unit,
    onSetBackgroundAlpha: (Float) -> Unit,
    onSetOverallAlpha: (Float) -> Unit,
    onSetClockTextColor: (Long) -> Unit,
    onSetBackgroundColor: (Long) -> Unit,
    onSetGradient: (Boolean, Long?) -> Unit,
    onSetGlowEnabled: (Boolean) -> Unit,
    onSetBadgeEmoji: (String) -> Unit,
    onShortcutClick: (ShortcutApp) -> Unit,
    resolveAppIcon: (String) -> Drawable?,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(StyleSectionTab.THEMES) }

    Column(modifier = modifier.fillMaxSize()) {
        LivePreviewStage(
            settings = settings,
            shortcutsExpanded = previewShortcutsExpanded,
            onToggleShortcuts = onTogglePreviewShortcuts,
            onShortcutClick = onShortcutClick,
            resolveAppIcon = resolveAppIcon,
            compact = true,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        // Compact Sub-Tab Selector to save vertical scrolling space
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val sectionTabs = listOf(
                StyleSectionTab.THEMES to R.string.style_tab_themes,
                StyleSectionTab.FONT_SHAPE to R.string.style_tab_font_shape,
                StyleSectionTab.SIZE_COLORS to R.string.style_tab_size_colors,
                StyleSectionTab.ELEMENTS to R.string.style_tab_elements
            )
            sectionTabs.forEach { (tab, labelRes) ->
                FilterChip(
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    label = { Text(stringResource(labelRes), maxLines = 1) },
                    modifier = Modifier.testTag("style_subtab_${tab.name.lowercase()}")
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (activeTab) {
                StyleSectionTab.THEMES -> {
                    item {
                        CreateCustomThemeBannerCard(
                            onCreateClick = { onOpenThemeEditor(null) }
                        )
                    }

                    if (settings.customThemes.isNotEmpty()) {
                        item {
                            MyCustomThemesCard(
                                customThemes = settings.customThemes,
                                activeCustomThemeId = settings.activeCustomThemeId,
                                onSelectTheme = onApplyCustomTheme,
                                onEditTheme = { theme -> onOpenThemeEditor(theme) },
                                onDeleteTheme = onDeleteCustomTheme
                            )
                        }
                    }

                    item {
                        ThemesGalleryCard(
                            selectedTheme = if (settings.activeCustomThemeId == null) {
                                settings.clockVisualTheme
                            } else {
                                ClockVisualTheme.CUSTOM
                            },
                            compactMode = settings.compactMode,
                            onSelectTheme = onApplyVisualTheme,
                            onToggleCompactMode = onSetCompactMode
                        )
                    }
                }

                StyleSectionTab.FONT_SHAPE -> {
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
                                listOf("", "⏰", "⚡", "🔥", "🌙", "💎", "🚀", "🎯").forEach { emoji ->
                                    FilterChip(
                                        selected = settings.badgeEmoji == emoji,
                                        onClick = { onSetBadgeEmoji(emoji) },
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
                        FontPickerCard(
                            selectedFont = settings.clockFontStyle,
                            selectedWeight = settings.clockFontWeight,
                            onSelectFont = onSetClockFontStyle,
                            onSelectWeight = onSetClockFontWeight
                        )
                    }
                    item {
                        ShapeAndLayoutCard(
                            settings = settings,
                            onSetClockShape = onSetClockShape,
                            onSetCustomCornerRadiusDp = onSetCustomCornerRadiusDp,
                            onSetClockLayoutMode = onSetClockLayoutMode
                        )
                    }
                }

                StyleSectionTab.SIZE_COLORS -> {
                    item {
                        SizeAndOpacityCard(
                            settings = settings,
                            onSetCompactMode = onSetCompactMode,
                            onSetClockScale = onSetClockScale,
                            onSetClockPaddingScale = onSetClockPaddingScale,
                            onSetTransparentBackground = onSetTransparentBackground,
                            onSetBackgroundAlpha = onSetBackgroundAlpha,
                            onSetOverallAlpha = onSetOverallAlpha
                        )
                    }
                    item {
                        HyperCard {
                            HyperSectionTitle(
                                title = stringResource(R.string.section_colors),
                                icon = Icons.Rounded.ColorLens
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            ColorSwatchRow(
                                label = stringResource(R.string.label_text_color),
                                colors = ClockColorPalettes.textColors,
                                selectedColorArgb = settings.clockTextColorArgb,
                                onColorSelected = onSetClockTextColor,
                                testTagPrefix = "text_color"
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            ColorSwatchRow(
                                label = stringResource(R.string.label_bg_color),
                                colors = ClockColorPalettes.backgroundColors,
                                selectedColorArgb = settings.clockBackgroundColorArgb,
                                onColorSelected = onSetBackgroundColor,
                                testTagPrefix = "bg_color"
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            HyperToggleRow(
                                title = stringResource(R.string.label_gradient_bg),
                                subtitle = stringResource(R.string.label_gradient_bg_desc),
                                checked = settings.gradientEnabled,
                                onCheckedChange = { onSetGradient(it, null) },
                                icon = Icons.Rounded.Gradient,
                                testTag = "appearance_gradient_switch"
                            )

                            if (settings.gradientEnabled) {
                                Spacer(modifier = Modifier.height(8.dp))
                                ColorSwatchRow(
                                    label = stringResource(R.string.editor_color_gradient),
                                    colors = ClockColorPalettes.backgroundColors,
                                    selectedColorArgb = settings.clockGradientColorArgb,
                                    onColorSelected = { onSetGradient(true, it) },
                                    testTagPrefix = "grad_color"
                                )
                            }

                            HyperToggleRow(
                                title = stringResource(R.string.label_neon_glow),
                                subtitle = stringResource(R.string.label_neon_glow_desc),
                                checked = settings.glowEnabled,
                                onCheckedChange = onSetGlowEnabled,
                                icon = Icons.Rounded.Flare,
                                testTag = "appearance_glow_switch"
                            )
                        }
                    }
                }

                StyleSectionTab.ELEMENTS -> {
                    item {
                        ElementsVisibilityCard(
                            settings = settings,
                            onSetIs24Hour = onSetIs24Hour,
                            onSetDateDisplayMode = onSetDateDisplayMode,
                            onSetShowSeconds = onSetShowSeconds,
                            onSetShowBattery = onSetShowBattery,
                            onSetShowFps = onSetShowFps,
                            onSetShowNetSpeed = onSetShowNetSpeed,
                            onSetShowBluetoothBadge = onSetShowBluetoothBadge,
                            onSetShowAmPm = onSetShowAmPm,
                            onSetShowDivider = onSetShowDivider,
                            onSetShowExpandArrow = onSetShowExpandArrow,
                            onSetShowBorder = onSetShowBorder,
                            onSetBorderWidthDp = onSetBorderWidthDp,
                            onSetShowShadow = onSetShowShadow
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun CreateCustomThemeBannerCard(
    onCreateClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.5.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onCreateClick)
            .testTag("create_custom_theme_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Brush,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.action_create_custom_theme),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.action_create_custom_theme_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onCreateClick,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.testTag("open_theme_editor_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun MyCustomThemesCard(
    customThemes: List<UserCustomTheme>,
    activeCustomThemeId: String?,
    onSelectTheme: (UserCustomTheme) -> Unit,
    onEditTheme: (UserCustomTheme) -> Unit,
    onDeleteTheme: (String) -> Unit
) {
    HyperCard {
        HyperSectionTitle(
            title = stringResource(R.string.section_my_custom_themes),
            icon = Icons.Rounded.Brush
        )
        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    border = androidx.compose.foundation.BorderStroke(
                        width = if (isSelected) 1.75.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .clickable { onSelectTheme(custom) }
                        .testTag("custom_theme_item_${custom.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val pillShape = clockShapeFor(custom.clockShape, custom.customCornerRadiusDp, 0.72f)
                        Box(
                            modifier = Modifier
                                .clip(pillShape)
                                .background(
                                    if (custom.transparentBackground) Color(0xFF0F172A).copy(alpha = 0.45f)
                                    else Color(custom.clockBackgroundColorArgb).copy(alpha = custom.backgroundAlpha.coerceAtLeast(0.55f))
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (custom.useCustomBorderColor) Color(custom.customBorderColorArgb)
                                    else Color.White.copy(alpha = 0.25f),
                                    shape = pillShape
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (custom.showAccentDot) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(Color(custom.accentDotColorArgb))
                                    )
                                }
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
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            text = custom.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = { onEditTheme(custom) },
                            modifier = Modifier.testTag("edit_custom_theme_${custom.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = stringResource(R.string.cd_edit_theme),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = { onDeleteTheme(custom.id) },
                            modifier = Modifier.testTag("delete_custom_theme_${custom.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete_theme),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemesGalleryCard(
    selectedTheme: ClockVisualTheme,
    compactMode: Boolean,
    onSelectTheme: (ClockVisualTheme) -> Unit,
    onToggleCompactMode: (Boolean) -> Unit
) {
    val themes = ClockThemeCatalog.allThemes

    HyperCard {
        HyperSectionTitle(
            title = stringResource(R.string.section_themes),
            icon = Icons.Rounded.AutoAwesome
        )
        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            themes.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { spec ->
                        ThemePreviewCard(
                            spec = spec,
                            isSelected = selectedTheme == spec.theme,
                            onClick = { onSelectTheme(spec.theme) },
                            modifier = Modifier.weight(1f),
                            testTagPrefix = "visual_theme"
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        HyperToggleRow(
            title = stringResource(R.string.label_compact_mode),
            subtitle = stringResource(R.string.label_compact_mode_desc),
            checked = compactMode,
            onCheckedChange = onToggleCompactMode,
            icon = Icons.Rounded.Compress,
            testTag = "compact_mode_switch"
        )
    }
}

@Composable
private fun FontPickerCard(
    selectedFont: ClockFontStyle,
    selectedWeight: ClockFontWeight,
    onSelectFont: (ClockFontStyle) -> Unit,
    onSelectWeight: (ClockFontWeight) -> Unit
) {
    val fonts = remember {
        listOf(
            ClockFontStyle.OUTFIT to R.string.font_outfit,
            ClockFontStyle.MONO to R.string.font_mono,
            ClockFontStyle.CONDENSED to R.string.font_condensed,
            ClockFontStyle.CYBER to R.string.font_cyber,
            ClockFontStyle.DISPLAY to R.string.font_display,
            ClockFontStyle.ROUNDED_SANS to R.string.font_clean
        )
    }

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
                        val selected = selectedFont == fontStyle
                        val cardShape = RoundedCornerShape(14.dp)
                        Surface(
                            shape = cardShape,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            },
                            border = androidx.compose.foundation.BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(cardShape)
                                .clickable { onSelectFont(fontStyle) }
                                .testTag("font_style_${fontStyle.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(labelRes),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "12:45",
                                    style = TextStyle(
                                        fontFamily = clockFontFamilyFor(fontStyle),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurface
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.label_font_weight),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            val weights = listOf(
                ClockFontWeight.BOLD to R.string.weight_bold,
                ClockFontWeight.MEDIUM to R.string.weight_medium,
                ClockFontWeight.LIGHT to R.string.weight_light
            )
            weights.forEachIndexed { index, (weight, labelRes) ->
                SegmentedButton(
                    selected = selectedWeight == weight,
                    onClick = { onSelectWeight(weight) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = weights.size),
                    modifier = Modifier.testTag("font_weight_${weight.name.lowercase()}")
                ) {
                    Text(stringResource(labelRes), maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun ShapeAndLayoutCard(
    settings: ClockSettings,
    onSetClockShape: (ClockShape) -> Unit,
    onSetCustomCornerRadiusDp: (Int) -> Unit,
    onSetClockLayoutMode: (ClockLayoutMode) -> Unit
) {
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
                val selected = settings.clockShape == shape
                val labelRes = when (shape) {
                    ClockShape.PILL -> R.string.clock_shape_pill
                    ClockShape.SQUIRCLE -> R.string.clock_shape_squircle
                    ClockShape.ROUNDED -> R.string.clock_shape_rounded
                    ClockShape.CIRCLE -> R.string.clock_shape_circle
                    ClockShape.SHARP -> R.string.clock_shape_sharp
                    ClockShape.CUT -> R.string.clock_shape_cut
                }
                FilterChip(
                    selected = selected,
                    onClick = { onSetClockShape(shape) },
                    label = { Text(stringResource(labelRes)) },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(clockShapeFor(shape, 5, 1f))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                )
                        )
                    },
                    modifier = Modifier.testTag("clock_shape_${shape.name.lowercase()}")
                )
            }
        }

        if (settings.clockShape == ClockShape.ROUNDED || settings.clockShape == ClockShape.CUT) {
            Spacer(modifier = Modifier.height(10.dp))
            HyperSliderRow(
                label = stringResource(R.string.label_corner_radius),
                valueText = "${settings.customCornerRadiusDp} dp",
                value = settings.customCornerRadiusDp.toFloat(),
                valueRange = 0f..36f,
                onValueChange = { onSetCustomCornerRadiusDp(it.roundToInt()) },
                testTag = "corner_radius_slider"
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = settings.clockLayoutMode == ClockLayoutMode.HORIZONTAL,
                onClick = { onSetClockLayoutMode(ClockLayoutMode.HORIZONTAL) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("layout_horizontal_button")
            ) {
                Text(stringResource(R.string.layout_horizontal))
            }
            SegmentedButton(
                selected = settings.clockLayoutMode == ClockLayoutMode.STACKED,
                onClick = { onSetClockLayoutMode(ClockLayoutMode.STACKED) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("layout_stacked_button")
            ) {
                Text(stringResource(R.string.layout_stacked))
            }
        }
    }
}

@Composable
private fun SizeAndOpacityCard(
    settings: ClockSettings,
    onSetCompactMode: (Boolean) -> Unit,
    onSetClockScale: (Float) -> Unit,
    onSetClockPaddingScale: (Float) -> Unit,
    onSetTransparentBackground: (Boolean) -> Unit,
    onSetBackgroundAlpha: (Float) -> Unit,
    onSetOverallAlpha: (Float) -> Unit
) {
    HyperCard {
        HyperSectionTitle(
            title = stringResource(R.string.section_size_opacity),
            icon = Icons.Rounded.Tune
        )
        Spacer(modifier = Modifier.height(10.dp))

        HyperToggleRow(
            title = stringResource(R.string.label_compact_mode),
            subtitle = stringResource(R.string.label_compact_mode_desc),
            checked = settings.compactMode,
            onCheckedChange = onSetCompactMode,
            icon = Icons.Rounded.Compress,
            testTag = "compact_mode_size_switch"
        )

        Spacer(modifier = Modifier.height(6.dp))

        HyperSliderRow(
            label = stringResource(R.string.label_clock_size),
            valueText = "${(settings.clockScale * 100).roundToInt()}%",
            value = settings.clockScale,
            valueRange = 0.45f..2.40f,
            onValueChange = onSetClockScale,
            testTag = "clock_scale_slider"
        )

        HyperSliderRow(
            label = stringResource(R.string.label_clock_padding),
            valueText = "${(settings.clockPaddingScale * 100).roundToInt()}%",
            value = settings.clockPaddingScale,
            valueRange = 0.30f..1.80f,
            onValueChange = onSetClockPaddingScale,
            testTag = "clock_padding_slider"
        )

        HyperToggleRow(
            title = stringResource(R.string.label_transparent_bg),
            subtitle = stringResource(R.string.label_transparent_bg_desc),
            checked = settings.transparentBackground,
            onCheckedChange = onSetTransparentBackground,
            icon = Icons.Rounded.VisibilityOff,
            testTag = "transparent_bg_switch"
        )

        HyperSliderRow(
            label = stringResource(R.string.label_bg_opacity),
            valueText = "${(settings.backgroundAlpha * 100).roundToInt()}%",
            value = settings.backgroundAlpha,
            valueRange = 0.0f..1.0f,
            onValueChange = onSetBackgroundAlpha,
            enabled = !settings.transparentBackground,
            testTag = "bg_opacity_slider"
        )

        HyperSliderRow(
            label = stringResource(R.string.label_overall_opacity),
            valueText = "${(settings.overallAlpha * 100).roundToInt()}%",
            value = settings.overallAlpha,
            valueRange = 0.25f..1.0f,
            onValueChange = onSetOverallAlpha,
            testTag = "overall_opacity_slider"
        )
    }
}

@Composable
private fun ElementsVisibilityCard(
    settings: ClockSettings,
    onSetIs24Hour: (Boolean) -> Unit,
    onSetDateDisplayMode: (DateDisplayMode) -> Unit,
    onSetShowSeconds: (Boolean) -> Unit,
    onSetShowBattery: (Boolean) -> Unit,
    onSetShowFps: (Boolean) -> Unit,
    onSetShowNetSpeed: (Boolean) -> Unit,
    onSetShowBluetoothBadge: (Boolean) -> Unit,
    onSetShowAmPm: (Boolean) -> Unit,
    onSetShowDivider: (Boolean) -> Unit,
    onSetShowExpandArrow: (Boolean) -> Unit,
    onSetShowBorder: (Boolean) -> Unit,
    onSetBorderWidthDp: (Float) -> Unit,
    onSetShowShadow: (Boolean) -> Unit
) {
    HyperCard {
        HyperSectionTitle(
            title = stringResource(R.string.section_visible_elements),
            icon = Icons.Rounded.Schedule
        )
        Spacer(modifier = Modifier.height(12.dp))

        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth()
        ) {
            SegmentedButton(
                selected = settings.is24Hour,
                onClick = { onSetIs24Hour(true) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("format_24h_button")
            ) {
                Text(text = stringResource(R.string.label_24h_format))
            }
            SegmentedButton(
                selected = !settings.is24Hour,
                onClick = { onSetIs24Hour(false) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("format_12h_button")
            ) {
                Text(text = stringResource(R.string.label_12h_format))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.label_date_mode),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface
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
                    selected = settings.dateDisplayMode == mode,
                    onClick = { onSetDateDisplayMode(mode) },
                    label = { Text(stringResource(labelRes)) },
                    modifier = Modifier.testTag("date_mode_${mode.name.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        HyperToggleRow(
            title = stringResource(R.string.label_show_seconds),
            subtitle = stringResource(R.string.label_show_seconds_desc),
            checked = settings.showSeconds,
            onCheckedChange = onSetShowSeconds,
            icon = Icons.Rounded.Timer,
            testTag = "show_seconds_switch"
        )

        HyperToggleRow(
            title = stringResource(R.string.label_show_battery),
            subtitle = stringResource(R.string.label_show_battery_desc),
            checked = settings.showBattery,
            onCheckedChange = onSetShowBattery,
            icon = Icons.Rounded.BatteryChargingFull,
            testTag = "show_battery_switch"
        )

        HyperToggleRow(
            title = stringResource(R.string.label_show_fps),
            subtitle = stringResource(R.string.label_show_fps_desc),
            checked = settings.showFps,
            onCheckedChange = onSetShowFps,
            icon = Icons.Rounded.Speed,
            testTag = "show_fps_switch"
        )

        HyperToggleRow(
            title = stringResource(R.string.label_show_net_speed),
            subtitle = stringResource(R.string.label_show_net_speed_desc),
            checked = settings.showNetSpeed,
            onCheckedChange = onSetShowNetSpeed,
            icon = Icons.Rounded.SwapVert,
            testTag = "appearance_show_net_speed_switch"
        )

        HyperToggleRow(
            title = stringResource(R.string.label_show_bluetooth_badge),
            subtitle = stringResource(R.string.label_show_bluetooth_badge_desc),
            checked = settings.showBluetoothBadge,
            onCheckedChange = onSetShowBluetoothBadge,
            icon = Icons.Rounded.BluetoothConnected,
            testTag = "appearance_show_bluetooth_badge_switch"
        )

        if (!settings.is24Hour) {
            HyperToggleRow(
                title = stringResource(R.string.label_show_ampm),
                subtitle = stringResource(R.string.label_show_ampm_desc),
                checked = settings.showAmPm,
                onCheckedChange = onSetShowAmPm,
                testTag = "show_ampm_switch"
            )
        }

        HyperToggleRow(
            title = stringResource(R.string.label_show_divider),
            subtitle = stringResource(R.string.label_show_divider_desc),
            checked = settings.showDivider,
            onCheckedChange = onSetShowDivider,
            icon = Icons.Rounded.HorizontalRule,
            testTag = "show_divider_switch"
        )

        HyperToggleRow(
            title = stringResource(R.string.label_show_expand_arrow),
            subtitle = stringResource(R.string.label_show_expand_arrow_desc),
            checked = settings.showExpandArrow,
            onCheckedChange = onSetShowExpandArrow,
            icon = Icons.Rounded.KeyboardArrowDown,
            testTag = "show_expand_arrow_switch"
        )

        HyperToggleRow(
            title = stringResource(R.string.label_show_border),
            subtitle = stringResource(R.string.label_show_border_desc),
            checked = settings.showBorder,
            onCheckedChange = onSetShowBorder,
            icon = Icons.Rounded.BorderStyle,
            testTag = "show_border_switch"
        )

        if (settings.showBorder && !settings.transparentBackground) {
            HyperSliderRow(
                label = stringResource(R.string.label_border_width),
                valueText = String.format(Locale.US, "%.1f dp", settings.borderWidthDp),
                value = settings.borderWidthDp,
                valueRange = 0.5f..3.5f,
                onValueChange = onSetBorderWidthDp,
                testTag = "border_width_slider"
            )
        }

        HyperToggleRow(
            title = stringResource(R.string.label_show_shadow),
            subtitle = stringResource(R.string.label_show_shadow_desc),
            checked = settings.showShadow,
            onCheckedChange = onSetShowShadow,
            icon = Icons.Rounded.LayersClear,
            testTag = "show_shadow_switch"
        )
    }
}
