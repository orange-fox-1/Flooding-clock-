package com.example.ui.components

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.MotionEvent
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Minimize
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.model.MiniAppType
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlusJakartaSansFamily
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.roundToInt

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun FloatingMiniWindow(
    activeApp: MiniAppType,
    noteText: String,
    isKeyboardFocusable: Boolean,
    isMinimized: Boolean,
    opacity: Float,
    onSelectApp: (MiniAppType) -> Unit,
    onNoteChange: (String) -> Unit,
    onToggleKeyboardFocus: (Boolean) -> Unit,
    onToggleMinimized: (Boolean) -> Unit,
    onCycleOpacity: () -> Unit,
    onMoveStart: () -> Unit,
    onMoveBy: (dx: Int, dy: Int) -> Unit,
    onResizeStart: () -> Unit,
    onResizeBy: (dw: Int, dh: Int) -> Unit,
    onClose: () -> Unit
) {
    var moveDownX by remember { mutableFloatStateOf(0f) }
    var moveDownY by remember { mutableFloatStateOf(0f) }

    var resizeDownX by remember { mutableFloatStateOf(0f) }
    var resizeDownY by remember { mutableFloatStateOf(0f) }

    if (isMinimized) {
        val bubbleIcon = when (activeApp) {
            MiniAppType.CALCULATOR -> Icons.Rounded.Calculate
            MiniAppType.STICKY_NOTE -> Icons.Rounded.EditNote
            MiniAppType.MINI_BROWSER -> Icons.Rounded.Language
        }
        Box(
            modifier = Modifier
                .size(54.dp)
                .shadow(12.dp, CircleShape)
                .clip(CircleShape)
                .background(Color(0xFF0F172A).copy(alpha = 0.94f))
                .border(1.5.dp, Color(0xFF38BDF8), CircleShape)
                .pointerInteropFilter { event ->
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN -> {
                            moveDownX = event.rawX
                            moveDownY = event.rawY
                            onMoveStart()
                            false
                        }
                        MotionEvent.ACTION_MOVE -> {
                            val dx = (event.rawX - moveDownX).roundToInt()
                            val dy = (event.rawY - moveDownY).roundToInt()
                            if (kotlin.math.abs(dx) > 10 || kotlin.math.abs(dy) > 10) {
                                onMoveBy(dx, dy)
                            }
                            false
                        }
                        else -> false
                    }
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
            .shadow(16.dp, cardShape)
            .clip(cardShape)
            .background(Color(0xFF0B1220).copy(alpha = 0.95f))
            .border(1.2.dp, Color(0xFF38BDF8).copy(alpha = 0.55f), cardShape)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Draggable Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF152036))
                    .pointerInteropFilter { event ->
                        when (event.actionMasked) {
                            MotionEvent.ACTION_DOWN -> {
                                moveDownX = event.rawX
                                moveDownY = event.rawY
                                onMoveStart()
                                true
                            }
                            MotionEvent.ACTION_MOVE -> {
                                onMoveBy(
                                    (event.rawX - moveDownX).roundToInt(),
                                    (event.rawY - moveDownY).roundToInt()
                                )
                                true
                            }
                            else -> true
                        }
                    }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DragHandle,
                    contentDescription = null,
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(16.dp)
                )

                // Mini-App Switcher Tabs
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MiniAppTabChip(
                        selected = activeApp == MiniAppType.CALCULATOR,
                        icon = Icons.Rounded.Calculate,
                        label = stringResource(R.string.mini_app_calc),
                        onClick = { onSelectApp(MiniAppType.CALCULATOR) }
                    )
                    MiniAppTabChip(
                        selected = activeApp == MiniAppType.STICKY_NOTE,
                        icon = Icons.Rounded.EditNote,
                        label = stringResource(R.string.mini_app_notes),
                        onClick = { onSelectApp(MiniAppType.STICKY_NOTE) }
                    )
                    MiniAppTabChip(
                        selected = activeApp == MiniAppType.MINI_BROWSER,
                        icon = Icons.Rounded.Language,
                        label = stringResource(R.string.mini_app_browser),
                        onClick = { onSelectApp(MiniAppType.MINI_BROWSER) }
                    )
                }

                // Header Window Controls
                MiniHeaderIconBtn(
                    icon = Icons.Rounded.Keyboard,
                    tint = if (isKeyboardFocusable) Color(0xFF34D399) else Color(0xFFCBD5E1),
                    onClick = { onToggleKeyboardFocus(!isKeyboardFocusable) }
                )
                MiniHeaderIconBtn(
                    icon = Icons.Rounded.Opacity,
                    tint = Color(0xFF60A5FA),
                    onClick = onCycleOpacity
                )
                MiniHeaderIconBtn(
                    icon = Icons.Rounded.Minimize,
                    tint = Color(0xFFFBBF24),
                    onClick = { onToggleMinimized(true) }
                )
                MiniHeaderIconBtn(
                    icon = Icons.Rounded.Close,
                    tint = Color(0xFFFB7185),
                    onClick = onClose
                )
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
                        onRequestKeyboard = { onToggleKeyboardFocus(true) }
                    )
                    MiniAppType.MINI_BROWSER -> MiniBrowserBody(
                        isKeyboardFocusable = isKeyboardFocusable,
                        onRequestKeyboard = { onToggleKeyboardFocus(true) }
                    )
                }
            }
        }

        // Bottom-Right Resize Handle
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(28.dp)
                .clip(RoundedCornerShape(topStart = 12.dp, bottomEnd = 22.dp))
                .background(Color(0xFF38BDF8).copy(alpha = 0.28f))
                .pointerInteropFilter { event ->
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN -> {
                            resizeDownX = event.rawX
                            resizeDownY = event.rawY
                            onResizeStart()
                            true
                        }
                        MotionEvent.ACTION_MOVE -> {
                            onResizeBy(
                                (event.rawX - resizeDownX).roundToInt(),
                                (event.rawY - resizeDownY).roundToInt()
                            )
                            true
                        }
                        else -> true
                    }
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
            .padding(horizontal = 7.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) Color(0xFF38BDF8) else Color(0xFFCBD5E1),
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            fontSize = 10.sp,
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
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.09f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(15.dp)
        )
    }
}

@Composable
private fun MiniCalculatorBody() {
    var expression by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf("0") }

    fun evaluateNow(expr: String): String {
        return evalMathExpression(expr) ?: resultText
    }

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
        // Display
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
                    .clickable { onRequestKeyboard() },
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
                .clickable { onRequestKeyboard() }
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
                modifier = Modifier.fillMaxSize()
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

    fun navigateTo(raw: String) {
        val trimmed = raw.trim()
        val finalUrl = when {
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> "https://www.google.com/search?q=${android.net.Uri.encode(trimmed)}"
        }
        urlInput = finalUrl
        webViewRef?.loadUrl(finalUrl)
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                destroy()
            }
            webViewRef = null
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Quick Bookmark Chips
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

        // Address Bar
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
                    .clickable { onRequestKeyboard() }
                    .padding(horizontal = 8.dp, vertical = 5.dp)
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
                    modifier = Modifier.fillMaxWidth()
                )
            }
            MiniHeaderIconBtn(
                icon = Icons.Rounded.Refresh,
                tint = Color(0xFF38BDF8),
                onClick = { navigateTo(urlInput) }
            )
        }

        if (progress in 1..99) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
                color = Color(0xFF38BDF8)
            )
        }

        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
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
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )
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
