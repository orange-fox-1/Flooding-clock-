package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.drawable.Drawable
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MarkChatRead
import androidx.compose.material.icons.rounded.Minimize
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ClockSettings
import com.example.model.CrosshairStyle
import com.example.model.FreeformWindowSize
import com.example.model.InstalledAppInfo
import com.example.model.MiniAppType
import com.example.model.MiniTaskItem
import com.example.model.ShortcutApp
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlusJakartaSansFamily
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.UUID
import kotlin.math.roundToInt

@Composable
fun FloatingMiniWindow(
    activeApp: MiniAppType,
    activeCustomPackage: String? = null,
    settings: ClockSettings = ClockSettings(),
    noteText: String,
    tasks: List<MiniTaskItem>,
    showFpsOnClock: Boolean,
    freeformWindowSize: FreeformWindowSize = FreeformWindowSize.MEDIUM,
    isKeyboardFocusable: Boolean,
    isMinimized: Boolean,
    opacity: Float,
    onSelectApp: (MiniAppType) -> Unit,
    onSelectCustomPackage: (String?) -> Unit = {},
    onAddCustomMiniApp: (InstalledAppInfo) -> Unit = {},
    onRemoveCustomMiniApp: (String) -> Unit = {},
    onNoteChange: (String) -> Unit,
    onTasksChange: (List<MiniTaskItem>) -> Unit,
    onToggleShowFpsOnClock: (Boolean) -> Unit,
    onCrosshairToggle: (Boolean) -> Unit = {},
    onCrosshairStyle: (CrosshairStyle) -> Unit = {},
    onCrosshairColor: (Long) -> Unit = {},
    onCrosshairSize: (Int) -> Unit = {},
    onCrosshairStroke: (Float) -> Unit = {},
    onCrosshairAlpha: (Float) -> Unit = {},
    onSelectFreeformWindowSize: (FreeformWindowSize) -> Unit = {},
    onLaunchAppFreeform: (InstalledAppInfo) -> Unit = {},
    onLaunchShortcut: (ShortcutApp, Boolean) -> Unit = { _, _ -> },
    resolveAppIcon: (String) -> Drawable? = { null },
    onToggleMessageDnd: (Boolean) -> Unit = {},
    onBlockMessagePackage: (String) -> Unit = {},
    onUnblockMessagePackage: (String) -> Unit = {},
    onOpenBlockedAppsSettings: (() -> Unit)? = null,
    onRequestPickPdf: () -> Unit = {},
    onOpenBluetoothSettings: (() -> Unit)? = null,
    onToggleKeyboardFocus: (Boolean) -> Unit,
    onToggleMinimized: (Boolean) -> Unit,
    onCycleOpacity: () -> Unit,
    onMoveStart: () -> Unit,
    onMoveBy: (dx: Int, dy: Int) -> Unit,
    onResizeStart: () -> Unit,
    onResizeBy: (dw: Int, dh: Int) -> Unit,
    onResizeEnd: () -> Unit = {},
    onClose: () -> Unit
) {
    val currentMoveStart by rememberUpdatedState(onMoveStart)
    val currentMoveBy by rememberUpdatedState(onMoveBy)
    val currentResizeStart by rememberUpdatedState(onResizeStart)
    val currentResizeBy by rememberUpdatedState(onResizeBy)
    val currentResizeEnd by rememberUpdatedState(onResizeEnd)
    val currentRequestKeyboard by rememberUpdatedState { onToggleKeyboardFocus(true) }

    var showAddAppPicker by remember { mutableStateOf(false) }
    val activeCustomApp = remember(settings.customMiniApps, activeCustomPackage) {
        if (activeCustomPackage.isNullOrBlank()) null
        else settings.customMiniApps.firstOrNull { it.packageName == activeCustomPackage }
    }

    if (isMinimized) {
        val bubbleIcon = miniAppIconFor(activeApp)
        val customBubbleDrawable = remember(activeCustomApp?.packageName) {
            activeCustomApp?.let { resolveAppIcon(it.packageName) }
        }
        val customBubbleBitmap = remember(customBubbleDrawable) { customBubbleDrawable?.toSafeBitmap(96) }
        var totalDx by remember { mutableFloatStateOf(0f) }
        var totalDy by remember { mutableFloatStateOf(0f) }

        Box(
            modifier = Modifier
                .size(56.dp)
                .shadow(12.dp, CircleShape)
                .clip(CircleShape)
                .background(Color(0xFF0F172A).copy(alpha = 0.94f))
                .border(1.5.dp, Color(0xFF38BDF8), CircleShape)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = {
                            totalDx = 0f
                            totalDy = 0f
                            currentMoveStart()
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            totalDx += dragAmount.x
                            totalDy += dragAmount.y
                            currentMoveBy(totalDx.roundToInt(), totalDy.roundToInt())
                        }
                    )
                }
                .clickable { onToggleMinimized(false) },
            contentAlignment = Alignment.Center
        ) {
            if (activeApp == MiniAppType.FPS_METER) {
                val (fps, refreshRate) = rememberLiveFps()
                val ratio = fps.toFloat() / refreshRate.coerceAtLeast(30).toFloat()
                val fpsColor = when {
                    ratio >= 0.85f -> Color(0xFF34D399)
                    ratio >= 0.55f -> Color(0xFFFBBF24)
                    else -> Color(0xFFFB7185)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = fps.toString(),
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = fpsColor
                    )
                    Text(
                        text = "FPS",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 8.sp,
                        color = Color(0xFF94A3B8)
                    )
                }
            } else if (customBubbleBitmap != null) {
                Image(
                    bitmap = customBubbleBitmap.asImageBitmap(),
                    contentDescription = activeCustomApp?.label ?: stringResource(R.string.section_mini_apps),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                )
            } else {
                Icon(
                    imageVector = bubbleIcon,
                    contentDescription = stringResource(R.string.section_mini_apps),
                    tint = Color(0xFF38BDF8),
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        return
    }

    val cardShape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(opacity.coerceIn(0.45f, 1.0f))
            .clip(cardShape)
            .background(Color(0xFF0B1220).copy(alpha = 0.96f))
            .border(1.5.dp, Color(0xFF38BDF8).copy(alpha = 0.62f), cardShape)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Row 1: Dedicated Left Drag Handle + Unobstructed Right Command Bar
            var headerDx by remember { mutableFloatStateOf(0f) }
            var headerDy by remember { mutableFloatStateOf(0f) }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF152036))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Dedicated Drag Zone (does NOT wrap command buttons or switcher tabs!)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = {
                                    headerDx = 0f
                                    headerDy = 0f
                                    currentMoveStart()
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    headerDx += dragAmount.x
                                    headerDy += dragAmount.y
                                    currentMoveBy(headerDx.roundToInt(), headerDy.roundToInt())
                                }
                            )
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DragHandle,
                        contentDescription = stringResource(R.string.mini_window_drag_hint),
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = when {
                            showAddAppPicker -> stringResource(R.string.mini_add_custom_app)
                            activeCustomApp != null -> activeCustomApp.label
                            else -> stringResource(miniAppTitleRes(activeApp))
                        },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Command Bar Buttons (completely unobstructed & directly clickable)
                MiniHeaderIconBtn(
                    icon = Icons.Rounded.Keyboard,
                    tint = if (isKeyboardFocusable) Color(0xFF34D399) else Color(0xFFCBD5E1),
                    active = isKeyboardFocusable,
                    contentDesc = stringResource(R.string.mini_cd_keyboard),
                    onClick = { onToggleKeyboardFocus(!isKeyboardFocusable) }
                )
                MiniHeaderIconBtn(
                    icon = Icons.Rounded.Opacity,
                    tint = Color(0xFF60A5FA),
                    active = opacity < 0.95f,
                    contentDesc = stringResource(R.string.mini_cd_opacity),
                    onClick = onCycleOpacity
                )
                MiniHeaderIconBtn(
                    icon = Icons.Rounded.Minimize,
                    tint = Color(0xFFFBBF24),
                    active = false,
                    contentDesc = stringResource(R.string.mini_cd_minimize),
                    onClick = { onToggleMinimized(true) }
                )
                MiniHeaderIconBtn(
                    icon = Icons.Rounded.Close,
                    tint = Color(0xFFFB7185),
                    active = false,
                    contentDesc = stringResource(R.string.mini_cd_close),
                    onClick = onClose
                )
            }

            // Row 2: Dedicated Scrollable Mini-App Switcher Bar (Built-in + Pinned Apps + Add App)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF10192D))
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiniAppType.entries.forEach { appType ->
                    val accent = when (appType) {
                        MiniAppType.WHATSAPP -> Color(0xFF25D366)
                        MiniAppType.TIKTOK -> Color(0xFFFE2C55)
                        MiniAppType.MUSIC_PLAYER -> Color(0xFF10B981)
                        MiniAppType.PDF_READER -> Color(0xFFEF4444)
                        else -> Color(0xFF38BDF8)
                    }
                    MiniAppTabChip(
                        selected = !showAddAppPicker && activeCustomApp == null && activeApp == appType,
                        icon = miniAppIconFor(appType),
                        label = stringResource(miniAppTitleRes(appType)),
                        accentColor = accent,
                        onClick = {
                            showAddAppPicker = false
                            onSelectCustomPackage(null)
                            onSelectApp(appType)
                        }
                    )
                }

                settings.customMiniApps.forEach { customApp ->
                    val appDrawable = remember(customApp.packageName) { resolveAppIcon(customApp.packageName) }
                    val appBitmap = remember(appDrawable) { appDrawable?.toSafeBitmap(72) }
                    val isSelected = !showAddAppPicker && activeCustomApp?.packageName == customApp.packageName
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) Color(0xFF38BDF8).copy(alpha = 0.24f) else Color.White.copy(alpha = 0.06f))
                            .border(
                                width = 1.dp,
                                color = if (isSelected) Color(0xFF38BDF8) else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                showAddAppPicker = false
                                onSelectCustomPackage(customApp.packageName)
                            }
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (appBitmap != null) {
                            Image(
                                bitmap = appBitmap.asImageBitmap(),
                                contentDescription = customApp.label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = customApp.label,
                                tint = if (isSelected) Color(0xFF38BDF8) else Color(0xFFCBD5E1),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = customApp.label,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) Color.White else Color(0xFFCBD5E1),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Inline + Add App chip inside floating MiniApps bar
                MiniAppTabChip(
                    selected = showAddAppPicker,
                    icon = Icons.Rounded.Add,
                    label = stringResource(R.string.mini_add_custom_app),
                    accentColor = Color(0xFF34D399),
                    modifier = Modifier.testTag("mini_tab_add_custom_app"),
                    onClick = { showAddAppPicker = !showAddAppPicker }
                )
            }

            // Active Mini-App Body
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when {
                    showAddAppPicker -> MiniAddCustomAppBody(
                        pinnedApps = settings.customMiniApps,
                        isKeyboardFocusable = isKeyboardFocusable,
                        onRequestKeyboard = { currentRequestKeyboard() },
                        onAddApp = { info -> onAddCustomMiniApp(info) },
                        onRemoveApp = { pkg -> onRemoveCustomMiniApp(pkg) },
                        onOpenPinnedApp = { shortcut ->
                            showAddAppPicker = false
                            onSelectCustomPackage(shortcut.packageName)
                        }
                    )
                    activeCustomApp != null -> MiniCustomAppBody(
                        app = activeCustomApp,
                        appIcon = resolveAppIcon(activeCustomApp.packageName),
                        windowSize = freeformWindowSize,
                        targetLang = settings.dynamicIslandTargetLang,
                        onSelectWindowSize = onSelectFreeformWindowSize,
                        onLaunchFreeform = {
                            onLaunchShortcut(activeCustomApp, true)
                            onToggleMinimized(true)
                        },
                        onLaunchNormal = {
                            onLaunchShortcut(activeCustomApp, false)
                        },
                        onRemoveApp = {
                            onRemoveCustomMiniApp(activeCustomApp.packageName)
                            onSelectCustomPackage(null)
                        }
                    )
                    else -> when (activeApp) {
                        MiniAppType.FREEFORM_APPS -> MiniFreeformAppsBody(
                            windowSize = freeformWindowSize,
                            isKeyboardFocusable = isKeyboardFocusable,
                            onSelectWindowSize = onSelectFreeformWindowSize,
                            onLaunchAppFreeform = { app ->
                                onLaunchAppFreeform(app)
                                onToggleMinimized(true)
                            },
                            onRequestKeyboard = { currentRequestKeyboard() }
                        )
                        MiniAppType.WHATSAPP -> MiniWhatsAppBody(
                            windowSize = freeformWindowSize,
                            targetLang = settings.dynamicIslandTargetLang,
                            isKeyboardFocusable = isKeyboardFocusable,
                            onRequestKeyboard = { currentRequestKeyboard() },
                            onMinimizeWindow = { onToggleMinimized(true) }
                        )
                        MiniAppType.TIKTOK -> MiniTikTokBody(
                            windowSize = freeformWindowSize,
                            targetLang = settings.dynamicIslandTargetLang,
                            isKeyboardFocusable = isKeyboardFocusable,
                            onRequestKeyboard = { currentRequestKeyboard() },
                            onMinimizeWindow = { onToggleMinimized(true) }
                        )
                        MiniAppType.CALCULATOR -> MiniCalculatorBody()
                        MiniAppType.STICKY_NOTE -> MiniStickyNoteBody(
                            noteText = noteText,
                            isKeyboardFocusable = isKeyboardFocusable,
                            onNoteChange = onNoteChange,
                            onRequestKeyboard = { currentRequestKeyboard() }
                        )
                        MiniAppType.MINI_BROWSER -> MiniBrowserBody(
                            isKeyboardFocusable = isKeyboardFocusable,
                            onRequestKeyboard = { currentRequestKeyboard() }
                        )
                        MiniAppType.UNIT_CONVERTER -> MiniUnitConverterBody()
                        MiniAppType.CHECKLIST -> MiniChecklistBody(
                            tasks = tasks,
                            isKeyboardFocusable = isKeyboardFocusable,
                            onTasksChange = onTasksChange,
                            onRequestKeyboard = { currentRequestKeyboard() }
                        )
                        MiniAppType.GOOGLE_TRANSLATE -> MiniGoogleTranslateBody(
                            isKeyboardFocusable = isKeyboardFocusable,
                            onRequestKeyboard = { currentRequestKeyboard() }
                        )
                        MiniAppType.MESSAGE_READER -> MiniMessageReaderBody(
                            messageDndEnabled = settings.messageDndEnabled,
                            blockedPackages = settings.blockedMessagePackages,
                            onToggleDnd = onToggleMessageDnd,
                            onBlockApp = onBlockMessagePackage,
                            onUnblockApp = onUnblockMessagePackage,
                            onOpenBlockedAppsSettings = onOpenBlockedAppsSettings
                        )
                        MiniAppType.MUSIC_PLAYER -> MiniMusicPlayerBody(
                            onOpenBluetoothSettings = onOpenBluetoothSettings
                        )
                        MiniAppType.PDF_READER -> MiniPdfReaderBody(
                            onRequestPickPdf = onRequestPickPdf
                        )
                        MiniAppType.FPS_METER -> MiniFpsMeterBody(
                            showFpsOnClock = showFpsOnClock,
                            onToggleShowFpsOnClock = onToggleShowFpsOnClock
                        )
                        MiniAppType.CROSSHAIR -> MiniCrosshairBody(
                            settings = settings,
                            onToggleEnabled = onCrosshairToggle,
                            onSelectStyle = onCrosshairStyle,
                            onSelectColor = onCrosshairColor,
                            onSizeChange = onCrosshairSize,
                            onStrokeChange = onCrosshairStroke,
                            onAlphaChange = onCrosshairAlpha
                        )
                        MiniAppType.CLIPBOARD -> MiniClipboardBody()
                    }
                }
            }
        }

        // Bottom-Right Smooth Resize Handle
        var resizeDw by remember { mutableFloatStateOf(0f) }
        var resizeDh by remember { mutableFloatStateOf(0f) }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(30.dp)
                .clip(RoundedCornerShape(topStart = 14.dp, bottomEnd = 22.dp))
                .background(Color(0xFF38BDF8).copy(alpha = 0.28f))
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = {
                            resizeDw = 0f
                            resizeDh = 0f
                            currentResizeStart()
                        },
                        onDragEnd = { currentResizeEnd() },
                        onDragCancel = { currentResizeEnd() },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            resizeDw += dragAmount.x
                            resizeDh += dragAmount.y
                            currentResizeBy(resizeDw.roundToInt(), resizeDh.roundToInt())
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.OpenInFull,
                contentDescription = null,
                tint = Color(0xFF38BDF8),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

fun miniAppIconFor(appType: MiniAppType): ImageVector {
    return when (appType) {
        MiniAppType.FREEFORM_APPS -> Icons.Rounded.Apps
        MiniAppType.WHATSAPP -> Icons.Rounded.Chat
        MiniAppType.TIKTOK -> Icons.Rounded.MusicNote
        MiniAppType.MUSIC_PLAYER -> Icons.Rounded.Headphones
        MiniAppType.PDF_READER -> Icons.Rounded.PictureAsPdf
        MiniAppType.CALCULATOR -> Icons.Rounded.Calculate
        MiniAppType.STICKY_NOTE -> Icons.Rounded.EditNote
        MiniAppType.MINI_BROWSER -> Icons.Rounded.Language
        MiniAppType.UNIT_CONVERTER -> Icons.Rounded.SwapHoriz
        MiniAppType.CHECKLIST -> Icons.Rounded.Checklist
        MiniAppType.GOOGLE_TRANSLATE -> Icons.Rounded.Translate
        MiniAppType.MESSAGE_READER -> Icons.Rounded.MarkChatRead
        MiniAppType.FPS_METER -> Icons.Rounded.Speed
        MiniAppType.CROSSHAIR -> Icons.Rounded.GpsFixed
        MiniAppType.CLIPBOARD -> Icons.Rounded.ContentPaste
    }
}

fun miniAppTitleRes(appType: MiniAppType): Int {
    return when (appType) {
        MiniAppType.FREEFORM_APPS -> R.string.mini_app_freeform
        MiniAppType.WHATSAPP -> R.string.mini_app_whatsapp
        MiniAppType.TIKTOK -> R.string.mini_app_tiktok
        MiniAppType.MUSIC_PLAYER -> R.string.mini_app_music
        MiniAppType.PDF_READER -> R.string.mini_app_pdf
        MiniAppType.CALCULATOR -> R.string.mini_app_calc
        MiniAppType.STICKY_NOTE -> R.string.mini_app_notes
        MiniAppType.MINI_BROWSER -> R.string.mini_app_browser
        MiniAppType.UNIT_CONVERTER -> R.string.mini_app_converter
        MiniAppType.CHECKLIST -> R.string.mini_app_checklist
        MiniAppType.GOOGLE_TRANSLATE -> R.string.mini_app_translate
        MiniAppType.MESSAGE_READER -> R.string.mini_app_messages
        MiniAppType.FPS_METER -> R.string.mini_app_fps
        MiniAppType.CROSSHAIR -> R.string.mini_app_crosshair
        MiniAppType.CLIPBOARD -> R.string.mini_app_clipboard
    }
}

@Composable
private fun MiniAppTabChip(
    selected: Boolean,
    icon: ImageVector,
    label: String,
    accentColor: Color = Color(0xFF38BDF8),
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) accentColor.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.06f))
            .border(
                width = 1.dp,
                color = if (selected) accentColor else Color.Transparent,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) accentColor else Color(0xFFCBD5E1),
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Color.White else Color(0xFFCBD5E1),
            maxLines = 1
        )
    }
}

@Composable
internal fun MiniHeaderIconBtn(
    icon: ImageVector,
    tint: Color,
    active: Boolean = false,
    contentDesc: String? = null,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(31.dp)
            .clip(CircleShape)
            .background(if (active) tint.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.10f))
            .border(
                width = if (active) 1.dp else 0.5.dp,
                color = if (active) tint.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.14f),
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun MiniCalculatorBody() {
    var expression by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf("0") }

    fun onKey(key: String) {
        when (key) {
            "C" -> {
                expression = ""
                resultText = "0"
            }
            "DEL" -> {
                if (expression.isNotEmpty()) {
                    expression = expression.dropLast(1)
                    resultText = if (expression.isEmpty()) "0" else (evalMathExpression(expression) ?: resultText)
                }
            }
            "=" -> {
                val res = evalMathExpression(expression)
                if (res != null) {
                    resultText = res
                    expression = res
                }
            }
            "+", "-", "×", "÷", "%" -> {
                if (expression.isEmpty()) {
                    if (key == "-") expression = "-"
                } else {
                    val last = expression.last()
                    expression = if (last in listOf('+', '-', '×', '÷', '%')) {
                        expression.dropLast(1) + key
                    } else {
                        expression + key
                    }
                }
            }
            "." -> {
                val lastPart = expression.split('+', '-', '×', '÷', '%').lastOrNull() ?: ""
                if (!lastPart.contains('.')) {
                    expression += if (lastPart.isEmpty()) "0." else "."
                }
            }
            else -> {
                expression += key
                evalMathExpression(expression)?.let { resultText = it }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF131D31))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = expression.ifEmpty { " " },
                style = TextStyle(
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8)
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = resultText,
                style = TextStyle(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = Color.White
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        val rows = listOf(
            listOf("C", "DEL", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "=")
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    row.forEach { key ->
                        val isOperator = key in listOf("÷", "×", "-", "+", "%")
                        val isEquals = key == "="
                        val isClear = key == "C" || key == "DEL"
                        val bg = when {
                            isEquals -> Color(0xFF0EA5E9)
                            isOperator -> Color(0xFF1E3A8A)
                            isClear -> Color(0xFF334155)
                            else -> Color(0xFF1E293B)
                        }
                        val weight = if (key == "0") 2f else 1f
                        Box(
                            modifier = Modifier
                                .weight(weight)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg)
                                .clickable { onKey(key) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (key == "DEL") {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Text(
                                    text = key,
                                    fontFamily = PlusJakartaSansFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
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

@Composable
private fun MiniStickyNoteBody(
    noteText: String,
    isKeyboardFocusable: Boolean,
    onNoteChange: (String) -> Unit,
    onRequestKeyboard: () -> Unit
) {
    val context = LocalContext.current
    val copiedMsg = stringResource(R.string.mini_note_copied)
    val requestKbState by rememberUpdatedState(onRequestKeyboard)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isKeyboardFocusable) {
                    stringResource(R.string.mini_focus_on)
                } else {
                    stringResource(R.string.mini_focus_off)
                },
                fontSize = 10.sp,
                color = if (isKeyboardFocusable) Color(0xFF34D399) else Color(0xFF94A3B8),
                modifier = Modifier
                    .weight(1f)
                    .clickable { requestKbState() },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MiniHeaderIconBtn(
                    icon = Icons.Rounded.ContentCopy,
                    tint = Color(0xFF38BDF8),
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Note", noteText))
                        Toast.makeText(context, copiedMsg, Toast.LENGTH_SHORT).show()
                    }
                )
                MiniHeaderIconBtn(
                    icon = Icons.Rounded.DeleteOutline,
                    tint = Color(0xFFFB7185),
                    onClick = { onNoteChange("") }
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFFEF3C7).copy(alpha = 0.12f))
                .border(1.dp, Color(0xFFFBBF24).copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        requestKbState()
                    }
                }
                .padding(10.dp)
        ) {
            if (noteText.isEmpty()) {
                Text(
                    text = stringResource(R.string.mini_note_hint),
                    fontSize = 13.sp,
                    color = Color(0xFF94A3B8)
                )
            }
            BasicTextField(
                value = noteText,
                onValueChange = onNoteChange,
                textStyle = TextStyle(
                    fontFamily = PlusJakartaSansFamily,
                    fontSize = 13.5.sp,
                    color = Color(0xFFFEF9C3),
                    lineHeight = 19.sp
                ),
                cursorBrush = SolidColor(Color(0xFFFBBF24)),
                modifier = Modifier
                    .fillMaxSize()
                    .onFocusChanged { if (it.isFocused) requestKbState() }
            )
        }
    }
}


private enum class ConverterCategory(val titleRes: Int) {
    LENGTH(R.string.mini_conv_length),
    WEIGHT(R.string.mini_conv_weight),
    TEMP(R.string.mini_conv_temp),
    SPEED(R.string.mini_conv_speed),
    DATA(R.string.mini_conv_data)
}

private data class UnitDef(val label: String, val toBaseFactor: Double)

@Composable
private fun MiniUnitConverterBody() {
    var category by remember { mutableStateOf(ConverterCategory.LENGTH) }
    var inputStr by remember { mutableStateOf("1") }
    var fromIdx by remember { mutableIntStateOf(0) }
    var toIdx by remember { mutableIntStateOf(1) }

    val units = remember(category) {
        when (category) {
            ConverterCategory.LENGTH -> listOf(
                UnitDef("km", 1000.0),
                UnitDef("m", 1.0),
                UnitDef("cm", 0.01),
                UnitDef("mi", 1609.344),
                UnitDef("ft", 0.3048)
            )
            ConverterCategory.WEIGHT -> listOf(
                UnitDef("kg", 1000.0),
                UnitDef("g", 1.0),
                UnitDef("lb", 453.59237),
                UnitDef("oz", 28.34952)
            )
            ConverterCategory.TEMP -> listOf(
                UnitDef("°C", 1.0),
                UnitDef("°F", 1.0),
                UnitDef("K", 1.0)
            )
            ConverterCategory.SPEED -> listOf(
                UnitDef("km/h", 1.0 / 3.6),
                UnitDef("m/s", 1.0),
                UnitDef("mph", 0.44704)
            )
            ConverterCategory.DATA -> listOf(
                UnitDef("GB", 1024.0 * 1024.0),
                UnitDef("MB", 1024.0),
                UnitDef("KB", 1.0),
                UnitDef("TB", 1024.0 * 1024.0 * 1024.0)
            )
        }
    }

    val safeFrom = fromIdx.coerceIn(0, units.lastIndex)
    val safeTo = toIdx.coerceIn(0, units.lastIndex)

    val outputText = remember(category, inputStr, safeFrom, safeTo) {
        val raw = inputStr.toDoubleOrNull() ?: 0.0
        val res = if (category == ConverterCategory.TEMP) {
            val celsius = when (safeFrom) {
                0 -> raw
                1 -> (raw - 32.0) * 5.0 / 9.0
                else -> raw - 273.15
            }
            when (safeTo) {
                0 -> celsius
                1 -> celsius * 9.0 / 5.0 + 32.0
                else -> celsius + 273.15
            }
        } else {
            val baseVal = raw * units[safeFrom].toBaseFactor
            baseVal / units[safeTo].toBaseFactor
        }
        val bd = BigDecimal.valueOf(res).setScale(4, RoundingMode.HALF_UP).stripTrailingZeros()
        bd.toPlainString()
    }

    fun onKey(k: String) {
        when (k) {
            "C" -> inputStr = "0"
            "DEL" -> inputStr = if (inputStr.length <= 1) "0" else inputStr.dropLast(1)
            "." -> if (!inputStr.contains('.')) inputStr += "."
            "±" -> inputStr = if (inputStr.startsWith("-")) inputStr.drop(1) else if (inputStr != "0") "-$inputStr" else inputStr
            else -> inputStr = if (inputStr == "0") k else if (inputStr.length < 10) inputStr + k else inputStr
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            ConverterCategory.entries.forEach { cat ->
                val selected = category == cat
                Text(
                    text = stringResource(cat.titleRes),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected) Color(0xFF38BDF8) else Color(0xFF94A3B8),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) Color(0xFF38BDF8).copy(alpha = 0.2f) else Color(0xFF1E293B))
                        .clickable {
                            category = cat
                            fromIdx = 0
                            toIdx = 1
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Conversion Display
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF131D31))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { fromIdx = (safeFrom + 1) % units.size }
            ) {
                Text(
                    text = units[safeFrom].label,
                    fontSize = 10.5.sp,
                    color = Color(0xFF38BDF8),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = inputStr,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1E293B))
                    .clickable {
                        val tmp = safeFrom
                        fromIdx = safeTo
                        toIdx = tmp
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwapVert,
                    contentDescription = stringResource(R.string.mini_conv_swap),
                    tint = Color(0xFF38BDF8),
                    modifier = Modifier.size(16.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { toIdx = (safeTo + 1) % units.size },
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = units[safeTo].label,
                    fontSize = 10.5.sp,
                    color = Color(0xFF34D399),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = outputText,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF34D399),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Compact Numeric Pad
        val rows = listOf(
            listOf("7", "8", "9", "DEL"),
            listOf("4", "5", "6", "C"),
            listOf("1", "2", "3", "±"),
            listOf("0", ".", "00")
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    row.forEach { key ->
                        val bg = when (key) {
                            "C", "DEL" -> Color(0xFF334155)
                            "±" -> Color(0xFF1E3A8A)
                            else -> Color(0xFF1E293B)
                        }
                        Box(
                            modifier = Modifier
                                .weight(if (key == "0") 2f else 1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(bg)
                                .clickable { onKey(key) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = key,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniChecklistBody(
    tasks: List<MiniTaskItem>,
    isKeyboardFocusable: Boolean,
    onTasksChange: (List<MiniTaskItem>) -> Unit,
    onRequestKeyboard: () -> Unit
) {
    var draftTask by remember { mutableStateOf("") }
    val requestKbState by rememberUpdatedState(onRequestKeyboard)

    fun submitTask() {
        val clean = draftTask.trim()
        if (clean.isNotEmpty()) {
            val newTask = MiniTaskItem(id = UUID.randomUUID().toString(), text = clean, done = false)
            onTasksChange(listOf(newTask) + tasks)
            draftTask = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1E293B))
                    .border(
                        1.dp,
                        if (isKeyboardFocusable) Color(0xFF34D399) else Color.White.copy(alpha = 0.14f),
                        RoundedCornerShape(10.dp)
                    )
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            requestKbState()
                        }
                    }
                    .padding(horizontal = 8.dp, vertical = 7.dp)
            ) {
                if (draftTask.isEmpty()) {
                    Text(
                        text = stringResource(R.string.mini_task_hint),
                        fontSize = 11.5.sp,
                        color = Color(0xFF94A3B8),
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = draftTask,
                    onValueChange = { draftTask = it.take(80) },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 12.sp, color = Color.White),
                    cursorBrush = SolidColor(Color(0xFF38BDF8)),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submitTask() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { if (it.isFocused) requestKbState() }
                )
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0EA5E9))
                    .clickable { submitTask() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.mini_task_add),
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (tasks.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.mini_task_empty),
                    fontSize = 11.5.sp,
                    color = Color(0xFF94A3B8)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(5.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(tasks, key = { it.id }) { task ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF131D31))
                            .clickable {
                                onTasksChange(tasks.map { if (it.id == task.id) it.copy(done = !it.done) else it })
                            }
                            .padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (task.done) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                            contentDescription = null,
                            tint = if (task.done) Color(0xFF34D399) else Color(0xFF38BDF8),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = task.text,
                            fontSize = 12.sp,
                            color = if (task.done) Color(0xFF64748B) else Color.White,
                            textDecoration = if (task.done) TextDecoration.LineThrough else null,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = Color(0xFFFB7185),
                            modifier = Modifier
                                .size(15.dp)
                                .clickable {
                                    onTasksChange(tasks.filterNot { it.id == task.id })
                                }
                        )
                    }
                }
            }
        }

        if (tasks.any { it.done }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color(0xFF1E293B))
                    .clickable { onTasksChange(tasks.filterNot { it.done }) }
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.mini_task_clear_done),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFFDA4AF)
                )
            }
        }
    }
}

private fun evalMathExpression(raw: String): String? {
    val clean = raw.replace('×', '*').replace('÷', '/').trim()
    if (clean.isEmpty()) return null
    return try {
        val tokens = mutableListOf<String>()
        var i = 0
        while (i < clean.length) {
            val ch = clean[i]
            if (ch.isDigit() || ch == '.' || (ch == '-' && (tokens.isEmpty() || tokens.last() in listOf("+", "-", "*", "/", "%")))) {
                val sb = StringBuilder()
                sb.append(ch)
                i++
                while (i < clean.length && (clean[i].isDigit() || clean[i] == '.')) {
                    sb.append(clean[i])
                    i++
                }
                tokens.add(sb.toString())
            } else if (ch in listOf('+', '-', '*', '/', '%')) {
                tokens.add(ch.toString())
                i++
            } else {
                i++
            }
        }
        if (tokens.isEmpty()) return null
        if (tokens.last() in listOf("+", "-", "*", "/", "%")) {
            tokens.removeAt(tokens.lastIndex)
        }
        if (tokens.isEmpty()) return null

        val highPrec = mutableListOf<String>()
        var idx = 0
        while (idx < tokens.size) {
            val tok = tokens[idx]
            if (tok in listOf("*", "/", "%") && highPrec.isNotEmpty() && idx + 1 < tokens.size) {
                val left = BigDecimal(highPrec.removeAt(highPrec.lastIndex))
                val right = BigDecimal(tokens[idx + 1])
                val evaluated = when (tok) {
                    "*" -> left.multiply(right)
                    "%" -> left.multiply(right).divide(BigDecimal(100), 8, RoundingMode.HALF_UP)
                    "/" -> {
                        if (right.compareTo(BigDecimal.ZERO) == 0) return null
                        left.divide(right, 8, RoundingMode.HALF_UP)
                    }
                    else -> left
                }
                highPrec.add(evaluated.stripTrailingZeros().toPlainString())
                idx += 2
            } else {
                highPrec.add(tok)
                idx++
            }
        }

        var total = BigDecimal(highPrec[0])
        var j = 1
        while (j + 1 < highPrec.size) {
            val op = highPrec[j]
            val rhs = BigDecimal(highPrec[j + 1])
            total = if (op == "+") total.add(rhs) else total.subtract(rhs)
            j += 2
        }
        total.stripTrailingZeros().toPlainString()
    } catch (_: Exception) {
        null
    }
}
