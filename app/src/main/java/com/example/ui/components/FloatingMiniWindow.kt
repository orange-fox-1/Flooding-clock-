package com.example.ui.components

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.view.ViewGroup
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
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
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ExposurePlus1
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Minimize
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.model.MiniAppType
import com.example.model.MiniTaskItem
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlusJakartaSansFamily
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

@Composable
fun FloatingMiniWindow(
    activeApp: MiniAppType,
    noteText: String,
    counterValue: Int,
    counterTarget: Int,
    tasks: List<MiniTaskItem>,
    hapticEnabled: Boolean,
    isKeyboardFocusable: Boolean,
    isMinimized: Boolean,
    opacity: Float,
    onSelectApp: (MiniAppType) -> Unit,
    onNoteChange: (String) -> Unit,
    onCounterChange: (Int) -> Unit,
    onCounterTargetChange: (Int) -> Unit,
    onTasksChange: (List<MiniTaskItem>) -> Unit,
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

    if (isMinimized) {
        val bubbleIcon = miniAppIconFor(activeApp)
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
            Icon(
                imageVector = bubbleIcon,
                contentDescription = stringResource(R.string.section_mini_apps),
                tint = Color(0xFF38BDF8),
                modifier = Modifier.size(26.dp)
            )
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
                        text = stringResource(miniAppTitleRes(activeApp)),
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

            // Row 2: Dedicated Scrollable Mini-App Switcher Bar (no drag interception)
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
                    MiniAppTabChip(
                        selected = activeApp == appType,
                        icon = miniAppIconFor(appType),
                        label = stringResource(miniAppTitleRes(appType)),
                        onClick = { onSelectApp(appType) }
                    )
                }
            }

            // Active Mini-App Body
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (activeApp) {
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
                    MiniAppType.TALLY_COUNTER -> MiniCounterBody(
                        counterValue = counterValue,
                        counterTarget = counterTarget,
                        hapticEnabled = hapticEnabled,
                        onCounterChange = onCounterChange,
                        onTargetChange = onCounterTargetChange
                    )
                    MiniAppType.CHECKLIST -> MiniChecklistBody(
                        tasks = tasks,
                        isKeyboardFocusable = isKeyboardFocusable,
                        onTasksChange = onTasksChange,
                        onRequestKeyboard = { currentRequestKeyboard() }
                    )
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
        MiniAppType.CALCULATOR -> Icons.Rounded.Calculate
        MiniAppType.STICKY_NOTE -> Icons.Rounded.EditNote
        MiniAppType.MINI_BROWSER -> Icons.Rounded.Language
        MiniAppType.UNIT_CONVERTER -> Icons.Rounded.SwapHoriz
        MiniAppType.TALLY_COUNTER -> Icons.Rounded.ExposurePlus1
        MiniAppType.CHECKLIST -> Icons.Rounded.Checklist
    }
}

fun miniAppTitleRes(appType: MiniAppType): Int {
    return when (appType) {
        MiniAppType.CALCULATOR -> R.string.mini_app_calc
        MiniAppType.STICKY_NOTE -> R.string.mini_app_notes
        MiniAppType.MINI_BROWSER -> R.string.mini_app_browser
        MiniAppType.UNIT_CONVERTER -> R.string.mini_app_converter
        MiniAppType.TALLY_COUNTER -> R.string.mini_app_counter
        MiniAppType.CHECKLIST -> R.string.mini_app_checklist
    }
}

@Composable
private fun MiniAppTabChip(
    selected: Boolean,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) Color(0xFF38BDF8).copy(alpha = 0.24f) else Color.White.copy(alpha = 0.06f))
            .border(
                width = 1.dp,
                color = if (selected) Color(0xFF38BDF8) else Color.Transparent,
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
            tint = if (selected) Color(0xFF38BDF8) else Color(0xFFCBD5E1),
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
private fun MiniHeaderIconBtn(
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

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun MiniBrowserBody(
    isKeyboardFocusable: Boolean,
    onRequestKeyboard: () -> Unit
) {
    var urlInput by remember { mutableStateOf("https://www.google.com") }
    var progress by remember { mutableIntStateOf(0) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var rendererCrashed by remember { mutableStateOf(false) }
    var webViewNonce by remember { mutableIntStateOf(0) }
    val requestKbState by rememberUpdatedState(onRequestKeyboard)

    fun navigateTo(raw: String) {
        val trimmed = raw.trim()
        val finalUrl = when {
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> "https://www.google.com/search?q=${android.net.Uri.encode(trimmed)}"
        }
        urlInput = finalUrl
        if (rendererCrashed) {
            rendererCrashed = false
            webViewNonce++
        } else {
            webViewRef?.loadUrl(finalUrl)
        }
    }

    DisposableEffect(webViewNonce) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                webChromeClient = null
                destroy()
            }
            webViewRef = null
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0F172A))
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "Google" to "https://www.google.com",
                "YouTube" to "https://m.youtube.com",
                "Translate" to "https://translate.google.com",
                "Wikipedia" to "https://ar.m.wikipedia.org"
            ).forEach { (title, link) ->
                Text(
                    text = title,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF38BDF8),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1E293B))
                        .clickable { navigateTo(link) }
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0F172A))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            MiniHeaderIconBtn(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                tint = Color.White,
                onClick = {
                    if (webViewRef?.canGoBack() == true) webViewRef?.goBack()
                }
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1E293B))
                    .border(
                        1.dp,
                        if (isKeyboardFocusable) Color(0xFF34D399) else Color.Transparent,
                        RoundedCornerShape(10.dp)
                    )
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            requestKbState()
                        }
                    }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                BasicTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontSize = 11.5.sp,
                        color = Color.White
                    ),
                    cursorBrush = SolidColor(Color(0xFF38BDF8)),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { navigateTo(urlInput) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { if (it.isFocused) requestKbState() }
                )
            }
            MiniHeaderIconBtn(
                icon = Icons.Rounded.Refresh,
                tint = Color(0xFF38BDF8),
                onClick = { navigateTo(urlInput) }
            )
        }

        if (progress in 1..99 && !rendererCrashed) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
                color = Color(0xFF38BDF8)
            )
        }

        if (rendererCrashed) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color(0xFF0F172A))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.mini_browser_crashed),
                    fontSize = 12.sp,
                    color = Color(0xFFCBD5E1)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0EA5E9))
                        .clickable {
                            rendererCrashed = false
                            webViewNonce++
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.mini_browser_reload),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        } else {
            key(webViewNonce) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                // Keep renderer active while hosted in a Service overlay window
                                setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
                            }
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.useWideViewPort = true
                            settings.loadWithOverviewMode = true
                            settings.builtInZoomControls = true
                            settings.displayZoomControls = false
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean = false

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    url?.let { urlInput = it }
                                }

                                override fun onRenderProcessGone(
                                    view: WebView?,
                                    detail: RenderProcessGoneDetail?
                                ): Boolean {
                                    rendererCrashed = true
                                    webViewRef = null
                                    view?.let {
                                        it.stopLoading()
                                        (it.parent as? ViewGroup)?.removeView(it)
                                        it.destroy()
                                    }
                                    return true
                                }
                            }
                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    progress = newProgress
                                }
                            }
                            loadUrl(urlInput)
                            webViewRef = this
                        }
                    },
                    onRelease = { view ->
                        view.stopLoading()
                        view.webChromeClient = null
                        view.destroy()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            }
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
private fun MiniCounterBody(
    counterValue: Int,
    counterTarget: Int,
    hapticEnabled: Boolean,
    onCounterChange: (Int) -> Unit,
    onTargetChange: (Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val targets = listOf(33, 99, 100, 0)
    val reached = counterTarget > 0 && counterValue >= counterTarget

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Target Selector Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.mini_counter_target) + ":",
                fontSize = 10.sp,
                color = Color(0xFF94A3B8)
            )
            targets.forEach { target ->
                val selected = counterTarget == target
                Text(
                    text = if (target == 0) stringResource(R.string.mini_counter_free) else target.toString(),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.78f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) Color(0xFF38BDF8).copy(alpha = 0.22f) else Color(0xFF1E293B))
                        .clickable { onTargetChange(target) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        if (counterTarget > 0) {
            val pct = (counterValue.toFloat() / counterTarget.toFloat()).coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = { pct },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape),
                color = if (reached) Color(0xFF34D399) else Color(0xFF38BDF8),
                trackColor = Color(0xFF1E293B)
            )
        }

        // Giant Tap-to-Count Card
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(if (reached) Color(0xFF064E3B).copy(alpha = 0.55f) else Color(0xFF131D31))
                .border(
                    1.2.dp,
                    if (reached) Color(0xFF34D399) else Color(0xFF38BDF8).copy(alpha = 0.45f),
                    RoundedCornerShape(16.dp)
                )
                .clickable {
                    val next = counterValue + 1
                    onCounterChange(next)
                    if (hapticEnabled && (counterTarget == 0 || next == counterTarget || next % 33 == 0)) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = counterValue.toString(),
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    color = if (reached) Color(0xFF34D399) else Color.White
                )
                Text(
                    text = if (reached) {
                        stringResource(R.string.mini_counter_goal_done)
                    } else {
                        stringResource(R.string.mini_counter_tap)
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (reached) Color(0xFF34D399) else Color(0xFF38BDF8)
                )
            }
        }

        // Quick Controls Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "-1" to { onCounterChange((counterValue - 1).coerceAtLeast(0)) },
                "+5" to { onCounterChange(counterValue + 5) },
                "0" to { onCounterChange(0) }
            ).forEach { (label, action) ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (label == "0") Color(0xFF7F1D1D).copy(alpha = 0.55f) else Color(0xFF1E293B))
                        .clickable(onClick = action)
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (label == "0") "Reset" else label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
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
