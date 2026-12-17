package com.example.ui.components

import android.app.ActivityManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.speech.tts.TextToSpeech
import android.text.format.DateUtils
import android.view.Choreographer
import android.view.Display
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MarkChatRead
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ScreenshotMonitor
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CapturedMessage
import com.example.data.MessageNotificationStore
import com.example.service.ScreenReaderAccessibilityService
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.util.GoogleTranslateClient
import com.example.util.PermissionUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

private data class TranslateLang(val code: String, val name: String, val shortLabel: String)

private val SOURCE_LANGS = listOf(
    TranslateLang("auto", "Auto Detect", "Auto"),
    TranslateLang("ar", "العربية", "AR"),
    TranslateLang("en", "English", "EN"),
    TranslateLang("fr", "Français", "FR"),
    TranslateLang("es", "Español", "ES"),
    TranslateLang("de", "Deutsch", "DE"),
    TranslateLang("tr", "Türkçe", "TR"),
    TranslateLang("ru", "Русский", "RU"),
    TranslateLang("ja", "日本語", "JA")
)

private val TARGET_LANGS = SOURCE_LANGS.filter { it.code != "auto" }

@Composable
internal fun rememberTtsHelper(): Pair<Boolean, TextToSpeech> {
    val context = LocalContext.current
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = engine?.setLanguage(Locale.forLanguageTag("ar"))
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine?.setLanguage(Locale.getDefault())
                }
                ttsReady = true
            }
        }
        engine
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                tts.stop()
                tts.shutdown()
            }
        }
    }
    return ttsReady to tts
}

internal fun speakText(tts: TextToSpeech, ready: Boolean, text: String, langCode: String? = null) {
    if (!ready || text.isBlank()) return
    val detectedTag = langCode?.takeIf { it != "auto" }
        ?: if (text.any { it in '\u0600'..'\u06FF' }) "ar" else "en"
    runCatching {
        val res = tts.setLanguage(Locale.forLanguageTag(detectedTag))
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts.setLanguage(Locale.getDefault())
        }
        tts.speak(text.take(600), TextToSpeech.QUEUE_FLUSH, null, "tts_${System.currentTimeMillis()}")
    }
}

@Composable
fun MiniGoogleTranslateBody(
    isKeyboardFocusable: Boolean,
    onRequestKeyboard: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val requestKbState by rememberUpdatedState(onRequestKeyboard)
    val serviceConnected by ScreenReaderAccessibilityService.isConnected.collectAsState()
    val (ttsReady, tts) = rememberTtsHelper()

    var sourceLang by remember { mutableStateOf("auto") }
    var targetLang by remember { mutableStateOf("ar") }
    var showSourceMenu by remember { mutableStateOf(false) }
    var showTargetMenu by remember { mutableStateOf(false) }

    var inputText by remember { mutableStateOf("") }
    var translatedText by remember { mutableStateOf("") }
    var detectedLang by remember { mutableStateOf<String?>(null) }
    var isTranslating by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    var capturedSnippets by remember { mutableStateOf<List<String>>(emptyList()) }
    var showScreenPermissionHint by remember { mutableStateOf(false) }

    val noScreenTextMsg = stringResource(R.string.mini_translate_no_screen_text)
    val clipboardEmptyMsg = stringResource(R.string.mini_translate_clipboard_empty)
    val copiedMsg = stringResource(R.string.mini_translate_copied)
    val networkErrorMsg = stringResource(R.string.mini_translate_error)

    suspend fun runTranslation(text: String, sl: String, tl: String) {
        val clean = text.trim()
        if (clean.isEmpty()) {
            translatedText = ""
            detectedLang = null
            errorMsg = null
            isTranslating = false
            return
        }
        isTranslating = true
        errorMsg = null
        val result = GoogleTranslateClient.translate(clean, sl, tl)
        isTranslating = false
        result.onSuccess { res ->
            translatedText = res.translatedText
            detectedLang = res.detectedSourceLang
        }.onFailure {
            errorMsg = networkErrorMsg
        }
    }

    // Native live auto-translate debounce just like Google Translate mobile app
    LaunchedEffect(inputText, sourceLang, targetLang) {
        if (inputText.isBlank()) {
            translatedText = ""
            detectedLang = null
            errorMsg = null
            return@LaunchedEffect
        }
        delay(350L)
        runTranslation(inputText, sourceLang, targetLang)
    }

    fun captureScreenAndTranslate() {
        val enabled = serviceConnected || PermissionUtils.isScreenReaderAccessibilityEnabled(context)
        if (!enabled) {
            showScreenPermissionHint = true
            return
        }
        showScreenPermissionHint = false
        val lines = ScreenReaderAccessibilityService.captureScreenTexts(context.packageName)
        if (lines.isEmpty()) {
            Toast.makeText(context, noScreenTextMsg, Toast.LENGTH_SHORT).show()
            return
        }
        capturedSnippets = lines
        inputText = lines.take(8).joinToString("\n").take(1000)
    }

    val sourceLabel = SOURCE_LANGS.firstOrNull { it.code == sourceLang }?.name ?: sourceLang.uppercase()
    val targetLabel = TARGET_LANGS.firstOrNull { it.code == targetLang }?.name ?: targetLang.uppercase()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        // 1. Mobile App Language Selector Header: [ Source v ]  <=>  [ Target v ]
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF131D31))
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF1E293B))
                        .clickable { showSourceMenu = true }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = sourceLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(14.dp)
                    )
                }
                DropdownMenu(
                    expanded = showSourceMenu,
                    onDismissRequest = { showSourceMenu = false }
                ) {
                    SOURCE_LANGS.forEach { lang ->
                        DropdownMenuItem(
                            text = { Text(lang.name, fontSize = 12.sp) },
                            onClick = {
                                sourceLang = lang.code
                                showSourceMenu = false
                            }
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0EA5E9).copy(alpha = 0.22f))
                    .clickable {
                        val effectiveSource = if (sourceLang == "auto") {
                            detectedLang?.takeIf { code -> TARGET_LANGS.any { it.code == code } } ?: "en"
                        } else {
                            sourceLang
                        }
                        sourceLang = targetLang
                        targetLang = effectiveSource
                        if (translatedText.isNotBlank()) {
                            inputText = translatedText
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwapHoriz,
                    contentDescription = stringResource(R.string.mini_conv_swap),
                    tint = Color(0xFF38BDF8),
                    modifier = Modifier.size(16.dp)
                )
            }

            Box(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0C4A6E).copy(alpha = 0.65f))
                        .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .clickable { showTargetMenu = true }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = targetLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE0F2FE),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = Color(0xFF7DD3FC),
                        modifier = Modifier.size(14.dp)
                    )
                }
                DropdownMenu(
                    expanded = showTargetMenu,
                    onDismissRequest = { showTargetMenu = false }
                ) {
                    TARGET_LANGS.forEach { lang ->
                        DropdownMenuItem(
                            text = { Text(lang.name, fontSize = 12.sp) },
                            onClick = {
                                targetLang = lang.code
                                showTargetMenu = false
                            }
                        )
                    }
                }
            }
        }

        // 2. Direct Action Strip: Translate Screen + Paste + Clear
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color(0xFF0284C7))
                    .clickable { captureScreenAndTranslate() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ScreenshotMonitor,
                    contentDescription = stringResource(R.string.mini_translate_screen_btn),
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = stringResource(R.string.mini_translate_screen_btn),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color(0xFF1E293B))
                    .clickable {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = cm.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()?.trim()
                        if (clip.isNullOrBlank()) {
                            Toast.makeText(context, clipboardEmptyMsg, Toast.LENGTH_SHORT).show()
                        } else {
                            inputText = clip.take(1200)
                        }
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentPaste,
                    contentDescription = stringResource(R.string.mini_translate_paste),
                    tint = Color(0xFF38BDF8),
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = stringResource(R.string.mini_translate_paste),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            if (inputText.isNotEmpty()) {
                MiniHeaderIconBtn(
                    icon = Icons.Rounded.Close,
                    tint = Color(0xFFFB7185),
                    contentDesc = stringResource(R.string.mini_cd_close),
                    onClick = {
                        inputText = ""
                        translatedText = ""
                        detectedLang = null
                        errorMsg = null
                    }
                )
            }
        }

        // Accessibility Permission Prompt when not enabled
        if (showScreenPermissionHint) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color(0xFF172554))
                    .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.4f), RoundedCornerShape(11.dp))
                    .padding(horizontal = 9.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(R.string.mini_translate_perm_prompt),
                    fontSize = 10.sp,
                    color = Color(0xFFDBEAFE),
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.mini_translate_enable_btn),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF0EA5E9))
                        .clickable {
                            showScreenPermissionHint = false
                            context.startActivity(PermissionUtils.buildAccessibilitySettingsIntent())
                        }
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }
        }

        // Captured Screen Snippets Bar
        if (capturedSnippets.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.mini_translate_screen_blocks),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF34D399)
                )
                capturedSnippets.take(12).forEach { snippet ->
                    Text(
                        text = snippet,
                        fontSize = 10.sp,
                        color = Color(0xFFE2E8F0),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .width(116.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1E293B))
                            .clickable { inputText = snippet }
                            .padding(horizontal = 7.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // 3. Source Text Input Card (Native Google Translate App top card)
        Column(
            modifier = Modifier
                .weight(0.92f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF131D31))
                .border(
                    1.dp,
                    if (isKeyboardFocusable) Color(0xFF34D399) else Color.White.copy(alpha = 0.08f),
                    RoundedCornerShape(16.dp)
                )
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        requestKbState()
                    }
                }
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val detectedLabel = detectedLang?.let { code ->
                    SOURCE_LANGS.firstOrNull { it.code == code }?.name ?: code.uppercase()
                }
                Text(
                    text = if (sourceLang == "auto" && !detectedLabel.isNullOrBlank()) {
                        "$sourceLabel • $detectedLabel"
                    } else {
                        sourceLabel
                    },
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF94A3B8)
                )
                if (inputText.isNotBlank()) {
                    SmallMsgActionChip(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        tint = Color(0xFFCBD5E1),
                        contentDesc = stringResource(R.string.mini_msg_speak),
                        onClick = { speakText(tts, ttsReady, inputText, detectedLang ?: sourceLang) }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (inputText.isEmpty()) {
                    Text(
                        text = stringResource(R.string.mini_translate_input_hint),
                        fontSize = 12.5.sp,
                        color = Color(0xFF64748B)
                    )
                }
                BasicTextField(
                    value = inputText,
                    onValueChange = { inputText = it.take(1500) },
                    textStyle = TextStyle(
                        fontSize = 13.5.sp,
                        color = Color.White,
                        lineHeight = 19.sp
                    ),
                    cursorBrush = SolidColor(Color(0xFF38BDF8)),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            scope.launch { runTranslation(inputText, sourceLang, targetLang) }
                        }
                    ),
                    modifier = Modifier
                        .fillMaxSize()
                        .onFocusChanged { if (it.isFocused) requestKbState() }
                )
            }
        }

        if (isTranslating) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .clip(CircleShape),
                color = Color(0xFF38BDF8),
                trackColor = Color(0xFF1E293B)
            )
        }

        // 4. Native Translated Result Card (Google Translate signature blue tint)
        Column(
            modifier = Modifier
                .weight(1.08f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0C2340))
                .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = targetLabel,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF38BDF8)
                )
                if (translatedText.isNotBlank()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SmallMsgActionChip(
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                            tint = Color(0xFF34D399),
                            contentDesc = stringResource(R.string.mini_msg_speak),
                            onClick = { speakText(tts, ttsReady, translatedText, targetLang) }
                        )
                        SmallMsgActionChip(
                            icon = Icons.Rounded.ContentCopy,
                            tint = Color(0xFF7DD3FC),
                            contentDesc = stringResource(R.string.mini_msg_copy),
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Translation", translatedText))
                                Toast.makeText(context, copiedMsg, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                when {
                    errorMsg != null -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = errorMsg.orEmpty(),
                                fontSize = 11.5.sp,
                                color = Color(0xFFFDA4AF),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = stringResource(R.string.mini_translate_retry),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF38BDF8),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF1E293B))
                                    .clickable {
                                        scope.launch { runTranslation(inputText, sourceLang, targetLang) }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    translatedText.isNotBlank() -> {
                        Text(
                            text = translatedText,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFE0F2FE),
                            lineHeight = 21.sp
                        )
                    }
                    else -> {
                        Text(
                            text = stringResource(R.string.mini_translate_output_hint),
                            fontSize = 12.sp,
                            color = Color(0xFF7DD3FC).copy(alpha = 0.55f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MiniMessageReaderBody(
    messageDndEnabled: Boolean = false,
    blockedPackages: Set<String> = emptySet(),
    onToggleDnd: (Boolean) -> Unit = {},
    onBlockApp: (String) -> Unit = {},
    onUnblockApp: (String) -> Unit = {},
    onOpenBlockedAppsSettings: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val messages by MessageNotificationStore.messages.collectAsState()
    val autoSpeak by MessageNotificationStore.autoSpeakEnabled.collectAsState()
    val (ttsReady, tts) = rememberTtsHelper()

    var hasAccess by remember { mutableStateOf(PermissionUtils.hasNotificationListenerAccess(context)) }
    var isSpeaking by remember { mutableStateOf(false) }
    var autoTranslate by remember { mutableStateOf(true) }
    var targetLangIdx by remember { mutableIntStateOf(0) }
    var showBlockedDrawer by remember { mutableStateOf(false) }
    val targetLang = TARGET_LANGS[targetLangIdx % TARGET_LANGS.size]

    // Inline translation cache keyed by "${msg.id}:${targetLang.code}"
    val translationsMap = remember { mutableStateMapOf<String, String>() }
    val translatingKeys = remember { mutableStateMapOf<String, Boolean>() }
    var lastAutoSpokenId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            hasAccess = PermissionUtils.hasNotificationListenerAccess(context)
            delay(1_500L)
        }
    }

    fun triggerInlineTranslation(msg: CapturedMessage) {
        val key = "${msg.id}:${targetLang.code}"
        if (translationsMap.containsKey(key) || translatingKeys[key] == true) return
        translatingKeys[key] = true
        scope.launch {
            val res = GoogleTranslateClient.translate(
                text = msg.body,
                sourceLang = "auto",
                targetLang = targetLang.code
            )
            translatingKeys.remove(key)
            res.onSuccess { tr ->
                if (tr.translatedText.isNotBlank()) {
                    translationsMap[key] = tr.translatedText
                }
            }
        }
    }

    // Auto-translate incoming/visible messages inline WITHOUT opening the translator tab
    LaunchedEffect(messages, autoTranslate, targetLang.code) {
        if (!autoTranslate) return@LaunchedEffect
        messages.take(10).forEach { msg ->
            triggerInlineTranslation(msg)
        }
    }

    LaunchedEffect(messages.firstOrNull()?.id, autoSpeak, ttsReady, messageDndEnabled, blockedPackages) {
        val newest = messages.firstOrNull() ?: return@LaunchedEffect
        if (messageDndEnabled || newest.packageName in blockedPackages) return@LaunchedEffect
        if (autoSpeak && ttsReady && newest.id != lastAutoSpokenId) {
            lastAutoSpokenId = newest.id
            val key = "${newest.id}:${targetLang.code}"
            val spokenBody = if (autoTranslate) translationsMap[key] ?: newest.body else newest.body
            speakText(tts, ttsReady, "${newest.sender}. $spokenBody")
            isSpeaking = true
        }
    }

    val copiedMsg = stringResource(R.string.mini_msg_copied)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        // Header Bar: Count + Inline Auto-Translate + Target Lang + Auto-Speak + Clear
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF131D31))
                    .padding(horizontal = 7.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MarkChatRead,
                    contentDescription = null,
                    tint = Color(0xFF38BDF8),
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "${messages.size}",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = Color.White
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (autoTranslate) Color(0xFF0C4A6E) else Color(0xFF1E293B))
                    .border(
                        1.dp,
                        if (autoTranslate) Color(0xFF38BDF8) else Color.Transparent,
                        RoundedCornerShape(10.dp)
                    )
                    .clickable { autoTranslate = !autoTranslate }
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Translate,
                    contentDescription = stringResource(R.string.mini_msg_auto_translate),
                    tint = if (autoTranslate) Color(0xFF38BDF8) else Color(0xFF94A3B8),
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = stringResource(R.string.mini_msg_auto_translate),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1
                )
            }

            Text(
                text = targetLang.shortLabel,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF38BDF8),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF131D31))
                    .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .clickable { targetLangIdx = (targetLangIdx + 1) % 4 }
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (autoSpeak) Color(0xFF065F46) else Color(0xFF1E293B))
                    .border(
                        1.dp,
                        if (autoSpeak) Color(0xFF34D399) else Color.Transparent,
                        RoundedCornerShape(10.dp)
                    )
                    .clickable { MessageNotificationStore.setAutoSpeak(!autoSpeak) }
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = stringResource(R.string.mini_msg_auto_speak),
                    tint = if (autoSpeak) Color(0xFF34D399) else Color(0xFFCBD5E1),
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = stringResource(R.string.mini_msg_auto_speak),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (messageDndEnabled) Color(0xFF7F1D1D) else Color(0xFF1E293B))
                    .border(
                        1.dp,
                        if (messageDndEnabled) Color(0xFFFB7185) else Color.Transparent,
                        RoundedCornerShape(10.dp)
                    )
                    .clickable { onToggleDnd(!messageDndEnabled) }
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsOff,
                    contentDescription = stringResource(
                        if (messageDndEnabled) R.string.mini_msg_dnd_on else R.string.mini_msg_dnd_off
                    ),
                    tint = if (messageDndEnabled) Color(0xFFFDA4AF) else Color(0xFFCBD5E1),
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = stringResource(
                        if (messageDndEnabled) R.string.mini_msg_dnd_on else R.string.mini_msg_dnd_off
                    ),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1
                )
            }

            if (blockedPackages.isNotEmpty() || onOpenBlockedAppsSettings != null) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (showBlockedDrawer) Color(0xFF78350F) else Color(0xFF1E293B))
                        .border(
                            1.dp,
                            if (blockedPackages.isNotEmpty()) Color(0xFFF59E0B).copy(alpha = 0.6f)
                            else Color.Transparent,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { showBlockedDrawer = !showBlockedDrawer }
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Block,
                        contentDescription = stringResource(R.string.mini_msg_blocked_list),
                        tint = if (blockedPackages.isNotEmpty()) Color(0xFFFBBF24) else Color(0xFF94A3B8),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = if (blockedPackages.isNotEmpty()) {
                            "${stringResource(R.string.mini_msg_blocked_list)} (${blockedPackages.size})"
                        } else {
                            stringResource(R.string.mini_msg_blocked_list)
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }

            if (isSpeaking) {
                MiniHeaderIconBtn(
                    icon = Icons.Rounded.StopCircle,
                    tint = Color(0xFFFBBF24),
                    contentDesc = stringResource(R.string.mini_msg_stop_speak),
                    onClick = {
                        runCatching { tts.stop() }
                        isSpeaking = false
                    }
                )
            }

            MiniHeaderIconBtn(
                icon = Icons.Rounded.DeleteOutline,
                tint = Color(0xFFFB7185),
                contentDesc = stringResource(R.string.mini_msg_clear),
                onClick = { MessageNotificationStore.clearAll() }
            )
        }

        if (messageDndEnabled) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF450A0A))
                    .border(1.dp, Color(0xFFFB7185).copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                    .clickable { onToggleDnd(false) }
                    .padding(horizontal = 9.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsOff,
                    contentDescription = null,
                    tint = Color(0xFFFDA4AF),
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = stringResource(R.string.mini_msg_dnd_banner),
                    fontSize = 10.sp,
                    color = Color(0xFFFECDD3),
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        AnimatedVisibility(visible = showBlockedDrawer) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color(0xFF131D31))
                    .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.45f), RoundedCornerShape(11.dp))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.mini_msg_blocked_list),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFBBF24)
                    )
                    if (onOpenBlockedAppsSettings != null) {
                        Text(
                            text = stringResource(R.string.action_manage_blocked_apps),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF38BDF8),
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .background(Color(0xFF0C4A6E))
                                .clickable { onOpenBlockedAppsSettings() }
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
                if (blockedPackages.isEmpty()) {
                    Text(
                        text = stringResource(R.string.mini_msg_blocked_none),
                        fontSize = 10.sp,
                        color = Color(0xFF94A3B8)
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        blockedPackages.forEach { pkg ->
                            val label = remember(pkg) {
                                runCatching {
                                    val pm = context.packageManager
                                    pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
                                }.getOrElse { pkg.substringAfterLast('.') }
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF1E293B))
                                    .clickable { onUnblockApp(pkg) }
                                    .padding(horizontal = 7.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = label,
                                    tint = Color(0xFFFB7185),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (!hasAccess) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF131D31))
                    .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = Color(0xFF38BDF8),
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.mini_msg_perm_title),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.mini_msg_perm_desc),
                    fontSize = 10.5.sp,
                    color = Color(0xFF94A3B8)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0EA5E9))
                        .clickable {
                            context.startActivity(PermissionUtils.buildNotificationListenerSettingsIntent())
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.mini_msg_enable_btn),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        } else if (messages.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF131D31))
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.mini_msg_empty),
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
                items(messages, key = { it.id }) { msg ->
                    val timeAgo = remember(msg.timestampMs) {
                        DateUtils.getRelativeTimeSpanString(
                            msg.timestampMs,
                            System.currentTimeMillis(),
                            DateUtils.MINUTE_IN_MILLIS,
                            DateUtils.FORMAT_ABBREV_RELATIVE
                        ).toString()
                    }
                    val trKey = "${msg.id}:${targetLang.code}"
                    val inlineTranslation = translationsMap[trKey]
                    val isTranslatingItem = translatingKeys[trKey] == true

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF131D31))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                            .padding(9.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = msg.appName,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF38BDF8),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF38BDF8).copy(alpha = 0.16f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                maxLines = 1
                            )
                            Text(
                                text = timeAgo,
                                fontSize = 9.5.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                        Text(
                            text = msg.sender,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = msg.body,
                            fontSize = 11.5.sp,
                            color = Color(0xFFE2E8F0),
                            lineHeight = 16.sp,
                            maxLines = 5,
                            overflow = TextOverflow.Ellipsis
                        )

                        // Inline Translation Box (renders right inside this message card!)
                        AnimatedVisibility(visible = isTranslatingItem || !inlineTranslation.isNullOrBlank()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(Color(0xFF0C2340))
                                    .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.35f), RoundedCornerShape(9.dp))
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${targetLang.name}",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF38BDF8)
                                    )
                                    if (!inlineTranslation.isNullOrBlank()) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = stringResource(R.string.mini_msg_speak),
                                                tint = Color(0xFF34D399),
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .clickable {
                                                        speakText(tts, ttsReady, inlineTranslation, targetLang.code)
                                                        isSpeaking = true
                                                    }
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.ContentCopy,
                                                contentDescription = stringResource(R.string.mini_msg_copy),
                                                tint = Color(0xFF7DD3FC),
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .clickable {
                                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                        cm.setPrimaryClip(ClipData.newPlainText(msg.sender, inlineTranslation))
                                                        Toast.makeText(context, copiedMsg, Toast.LENGTH_SHORT).show()
                                                    }
                                            )
                                        }
                                    }
                                }
                                if (isTranslatingItem && inlineTranslation.isNullOrBlank()) {
                                    LinearProgressIndicator(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(2.dp),
                                        color = Color(0xFF38BDF8),
                                        trackColor = Color(0xFF1E293B)
                                    )
                                } else if (!inlineTranslation.isNullOrBlank()) {
                                    Text(
                                        text = inlineTranslation,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFFE0F2FE),
                                        lineHeight = 16.5.sp
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SmallMsgActionChip(
                                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                tint = Color(0xFF34D399),
                                contentDesc = stringResource(R.string.mini_msg_speak),
                                onClick = {
                                    speakText(tts, ttsReady, "${msg.sender}. ${msg.body}")
                                    isSpeaking = true
                                }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            SmallMsgActionChip(
                                icon = Icons.Rounded.Translate,
                                tint = Color(0xFF38BDF8),
                                contentDesc = stringResource(R.string.mini_app_translate),
                                onClick = {
                                    if (inlineTranslation != null) {
                                        translationsMap.remove(trKey)
                                    } else {
                                        triggerInlineTranslation(msg)
                                    }
                                }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            SmallMsgActionChip(
                                icon = Icons.Rounded.ContentCopy,
                                tint = Color(0xFFCBD5E1),
                                contentDesc = stringResource(R.string.mini_msg_copy),
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText(msg.sender, msg.body))
                                    Toast.makeText(context, copiedMsg, Toast.LENGTH_SHORT).show()
                                }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            if (msg.packageName.isNotBlank()) {
                                SmallMsgActionChip(
                                    icon = Icons.Rounded.Block,
                                    tint = Color(0xFFFBBF24),
                                    contentDesc = stringResource(R.string.mini_msg_block_app, msg.appName),
                                    onClick = {
                                        onBlockApp(msg.packageName)
                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.mini_msg_blocked_toast, msg.appName),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            SmallMsgActionChip(
                                icon = Icons.Rounded.Close,
                                tint = Color(0xFFFB7185),
                                contentDesc = stringResource(R.string.mini_cd_close),
                                onClick = { MessageNotificationStore.removeById(msg.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun SmallMsgActionChip(
    icon: ImageVector,
    tint: Color,
    contentDesc: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(Color(0xFF1E293B))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = tint,
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
fun rememberLiveFps(): Pair<Int, Int> {
    val context = LocalContext.current
    val refreshRate = remember { readDisplayRefreshRate(context) }
    var currentFps by remember { mutableIntStateOf(refreshRate) }

    DisposableEffect(Unit) {
        val choreographer = Choreographer.getInstance()
        val timestamps = ArrayDeque<Long>()
        var lastPublishNs = 0L

        val callback = object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                timestamps.addLast(frameTimeNanos)
                val cutoff = frameTimeNanos - 1_000_000_000L
                while (timestamps.isNotEmpty() && timestamps.first() < cutoff) {
                    timestamps.removeFirst()
                }
                if (lastPublishNs == 0L || frameTimeNanos - lastPublishNs >= 300_000_000L) {
                    lastPublishNs = frameTimeNanos
                    val spanNs = (frameTimeNanos - (timestamps.firstOrNull() ?: frameTimeNanos)).coerceAtLeast(1L)
                    if (timestamps.size >= 2) {
                        val computed = ((timestamps.size - 1) * 1_000_000_000.0 / spanNs)
                            .roundToInt()
                            .coerceIn(1, refreshRate.coerceAtLeast(60))
                        currentFps = computed
                    }
                }
                choreographer.postFrameCallback(this)
            }
        }
        choreographer.postFrameCallback(callback)
        onDispose {
            choreographer.removeFrameCallback(callback)
        }
    }

    return currentFps to refreshRate
}

@Composable
fun MiniFpsMeterBody(
    showFpsOnClock: Boolean,
    onToggleShowFpsOnClock: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val refreshRate = remember { readDisplayRefreshRate(context) }
    var currentFps by remember { mutableIntStateOf(refreshRate) }
    var minFps by remember { mutableIntStateOf(refreshRate) }
    var maxFps by remember { mutableIntStateOf(0) }
    var avgFps by remember { mutableIntStateOf(refreshRate) }
    var frameTimeMs by remember { mutableFloatStateOf(1000f / refreshRate.coerceAtLeast(60)) }
    val history = remember { mutableStateListOf<Int>() }

    var ramUsedPct by remember { mutableIntStateOf(0) }
    var batteryTempC by remember { mutableFloatStateOf(0f) }
    var thermalStatus by remember { mutableIntStateOf(0) }

    DisposableEffect(Unit) {
        val choreographer = Choreographer.getInstance()
        val timestamps = ArrayDeque<Long>()
        var prevFrameNs = 0L
        var lastPublishNs = 0L
        var totalSamples = 0L
        var fpsAccum = 0L

        val callback = object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                if (prevFrameNs > 0L) {
                    val deltaMs = (frameTimeNanos - prevFrameNs) / 1_000_000f
                    if (deltaMs in 1f..500f) {
                        frameTimeMs = frameTimeMs * 0.7f + deltaMs * 0.3f
                    }
                }
                prevFrameNs = frameTimeNanos

                timestamps.addLast(frameTimeNanos)
                val cutoff = frameTimeNanos - 1_000_000_000L
                while (timestamps.isNotEmpty() && timestamps.first() < cutoff) {
                    timestamps.removeFirst()
                }

                if (lastPublishNs == 0L || frameTimeNanos - lastPublishNs >= 280_000_000L) {
                    lastPublishNs = frameTimeNanos
                    val spanNs = (frameTimeNanos - (timestamps.firstOrNull() ?: frameTimeNanos)).coerceAtLeast(1L)
                    if (timestamps.size >= 2) {
                        val fps = ((timestamps.size - 1) * 1_000_000_000.0 / spanNs)
                            .roundToInt()
                            .coerceIn(1, refreshRate.coerceAtLeast(60))
                        currentFps = fps
                        minFps = minOf(minFps, fps)
                        maxFps = maxOf(maxFps, fps)
                        totalSamples++
                        fpsAccum += fps
                        avgFps = (fpsAccum / totalSamples).toInt()
                        history.add(fps)
                        if (history.size > 34) {
                            history.removeAt(0)
                        }
                    }
                }
                choreographer.postFrameCallback(this)
            }
        }
        choreographer.postFrameCallback(callback)
        onDispose {
            choreographer.removeFrameCallback(callback)
        }
    }

    LaunchedEffect(Unit) {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val pm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        } else null

        while (true) {
            am?.let {
                val info = ActivityManager.MemoryInfo()
                it.getMemoryInfo(info)
                if (info.totalMem > 0L) {
                    val used = info.totalMem - info.availMem
                    ramUsedPct = ((used * 100f) / info.totalMem).roundToInt().coerceIn(0, 100)
                }
            }
            val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
            if (tempTenths > 0) {
                batteryTempC = tempTenths / 10f
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && pm != null) {
                thermalStatus = pm.currentThermalStatus
            }
            delay(1_200L)
        }
    }

    val ratio = currentFps.toFloat() / refreshRate.coerceAtLeast(30).toFloat()
    val fpsColor = when {
        ratio >= 0.85f -> Color(0xFF34D399)
        ratio >= 0.55f -> Color(0xFFFBBF24)
        else -> Color(0xFFFB7185)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Pin FPS right next to Battery on Floating Clock
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(11.dp))
                .background(if (showFpsOnClock) Color(0xFF065F46) else Color(0xFF1E293B))
                .border(
                    1.dp,
                    if (showFpsOnClock) Color(0xFF34D399) else Color.White.copy(alpha = 0.08f),
                    RoundedCornerShape(11.dp)
                )
                .clickable { onToggleShowFpsOnClock(!showFpsOnClock) }
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = if (showFpsOnClock) Color(0xFF34D399) else Color(0xFF38BDF8),
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = stringResource(R.string.mini_fps_pin_clock),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
            Text(
                text = stringResource(if (showFpsOnClock) R.string.freeform_status_on else R.string.freeform_status_off),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (showFpsOnClock) Color(0xFF34D399) else Color(0xFF94A3B8)
            )
        }

        // Main Live Readout Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF131D31))
                .border(1.dp, fpsColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = currentFps.toString(),
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        color = fpsColor
                    )
                    Text(
                        text = "FPS",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        color = fpsColor.copy(alpha = 0.85f),
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }
                Text(
                    text = String.format(Locale.US, "%.1f ms • %d Hz", frameTimeMs, refreshRate),
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    color = Color(0xFF94A3B8)
                )
            }

            MiniHeaderIconBtn(
                icon = Icons.Rounded.Refresh,
                tint = Color(0xFF38BDF8),
                contentDesc = stringResource(R.string.mini_fps_reset),
                onClick = {
                    minFps = currentFps
                    maxFps = currentFps
                    avgFps = currentFps
                    history.clear()
                }
            )
        }

        // Real-Time FPS Sparkline Graph
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF0E1729))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                .padding(8.dp)
        ) {
            val samplesSnapshot = history.toList()
            Canvas(modifier = Modifier.fillMaxSize()) {
                val maxTarget = refreshRate.coerceAtLeast(60).toFloat()
                val targetY = size.height * 0.12f
                drawLine(
                    color = Color(0xFF38BDF8).copy(alpha = 0.35f),
                    start = Offset(0f, targetY),
                    end = Offset(size.width, targetY),
                    strokeWidth = 1.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                )

                val slots = 34
                val gap = 3.dp.toPx()
                val barW = ((size.width - gap * (slots - 1)) / slots).coerceAtLeast(2f)
                val offsetIndex = slots - samplesSnapshot.size

                samplesSnapshot.forEachIndexed { idx, value ->
                    val norm = (value / maxTarget).coerceIn(0.08f, 1f)
                    val barH = (size.height * 0.88f) * norm
                    val x = (offsetIndex + idx) * (barW + gap)
                    val y = size.height - barH
                    val barColor = when {
                        norm >= 0.85f -> Color(0xFF34D399)
                        norm >= 0.55f -> Color(0xFFFBBF24)
                        else -> Color(0xFFFB7185)
                    }
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(x, y),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                }
            }
        }

        // Min / Avg / Max Stats Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FpsStatChip(
                label = stringResource(R.string.mini_fps_min),
                value = minFps.toString(),
                color = Color(0xFFFB7185),
                modifier = Modifier.weight(1f)
            )
            FpsStatChip(
                label = stringResource(R.string.mini_fps_avg),
                value = avgFps.toString(),
                color = Color(0xFF38BDF8),
                modifier = Modifier.weight(1f)
            )
            FpsStatChip(
                label = stringResource(R.string.mini_fps_max),
                value = maxFps.coerceAtLeast(currentFps).toString(),
                color = Color(0xFF34D399),
                modifier = Modifier.weight(1f)
            )
        }

        // Hardware Telemetry Row (RAM + Temp + Thermal)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF131D31))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Memory,
                    contentDescription = null,
                    tint = Color(0xFF38BDF8),
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "RAM $ramUsedPct%",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    color = Color(0xFFE2E8F0)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Thermostat,
                    contentDescription = null,
                    tint = if (batteryTempC >= 40f) Color(0xFFFB7185) else Color(0xFFFBBF24),
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = if (batteryTempC > 0f) String.format(Locale.US, "%.1f°C", batteryTempC) else "--°C",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    color = Color(0xFFE2E8F0)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Speed,
                    contentDescription = null,
                    tint = if (thermalStatus >= 2) Color(0xFFFB7185) else Color(0xFF34D399),
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = if (thermalStatus >= 2) stringResource(R.string.mini_fps_hot) else stringResource(R.string.mini_fps_cool),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (thermalStatus >= 2) Color(0xFFFB7185) else Color(0xFF34D399)
                )
            }
        }
    }
}

@Composable
private fun FpsStatChip(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF131D31))
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 9.5.sp,
            color = Color(0xFF94A3B8)
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp,
            color = color
        )
    }
}

private fun readDisplayRefreshRate(context: Context): Int {
    return runCatching {
        val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        val rate = dm?.getDisplay(Display.DEFAULT_DISPLAY)?.refreshRate ?: 60f
        rate.roundToInt().coerceIn(30, 240)
    }.getOrDefault(60)
}
