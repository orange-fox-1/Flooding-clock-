package com.example.ui.components

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.view.ViewGroup
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.Brush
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.InstalledAppsRepository
import com.example.data.MessageNotificationStore
import com.example.model.FreeformWindowSize
import com.example.model.InstalledAppInfo
import com.example.model.ShortcutApp
import com.example.util.GoogleTranslateClient
import com.example.util.PermissionUtils
import kotlinx.coroutines.launch
import org.json.JSONTokener

private enum class WhatsAppTab {
    CHATS,
    WEB,
    QUICK_SEND
}

private val WHATSAPP_GREEN = Color(0xFF25D366)
private val WHATSAPP_TEAL = Color(0xFF075E54)
private val TIKTOK_CYAN = Color(0xFF25F4EE)
private val TIKTOK_ROSE = Color(0xFFFE2C55)

private fun applyMiniWebDarkMode(view: WebView?, enabled: Boolean) {
    if (view == null) return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        runCatching { view.settings.isAlgorithmicDarkeningAllowed = enabled }
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        @Suppress("DEPRECATION")
        runCatching {
            view.settings.forceDark = if (enabled) {
                WebSettings.FORCE_DARK_ON
            } else {
                WebSettings.FORCE_DARK_OFF
            }
        }
    }
}

private fun launchFirstInstalledFreeform(
    context: Context,
    appsRepository: InstalledAppsRepository,
    packages: List<String>,
    windowSize: FreeformWindowSize
): Boolean {
    val pm = context.packageManager
    val targetPkg = packages.firstOrNull { pkg ->
        runCatching { pm.getLaunchIntentForPackage(pkg) != null }.getOrDefault(false)
    } ?: return false
    return appsRepository.launchPackageFreeform(
        packageName = targetPkg,
        activityName = "",
        windowSize = windowSize
    )
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MiniWhatsAppBody(
    windowSize: FreeformWindowSize,
    targetLang: String,
    isKeyboardFocusable: Boolean,
    onRequestKeyboard: () -> Unit,
    onMinimizeWindow: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val requestKbState by rememberUpdatedState(onRequestKeyboard)
    val appsRepo = remember(context) { InstalledAppsRepository(context) }
    val allMessages by MessageNotificationStore.messages.collectAsState()
    val (ttsReady, tts) = rememberTtsHelper()

    var activeTab by remember { mutableStateOf(WhatsAppTab.CHATS) }
    var hasNotifAccess by remember { mutableStateOf(PermissionUtils.hasNotificationListenerAccess(context)) }
    val waMessages = remember(allMessages) {
        allMessages.filter { msg ->
            msg.packageName.contains("whatsapp", ignoreCase = true) ||
                msg.appName.contains("whatsapp", ignoreCase = true)
        }
    }
    val translations = remember { mutableStateMapOf<String, String>() }
    val translating = remember { mutableStateMapOf<String, Boolean>() }

    // Quick send state
    var phoneInput by remember { mutableStateOf("") }
    var msgInput by remember { mutableStateOf("") }

    // WhatsApp Web state
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var progress by remember { mutableIntStateOf(0) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    var darkWebMode by remember { mutableStateOf(true) }
    var rendererCrashed by remember { mutableStateOf(false) }
    var webNonce by remember { mutableIntStateOf(0) }

    val notInstalledMsg = stringResource(R.string.mini_wa_not_installed)
    val copiedMsg = stringResource(R.string.mini_msg_copied)

    DisposableEffect(webNonce) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                webChromeClient = null
                destroy()
            }
            webViewRef = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        // 1. Sleek WhatsApp App Header Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF111B21))
                .border(1.dp, WHATSAPP_GREEN.copy(alpha = 0.42f), RoundedCornerShape(14.dp))
                .padding(horizontal = 9.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(WHATSAPP_GREEN.copy(alpha = 0.20f))
                        .border(1.dp, WHATSAPP_GREEN.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Chat,
                        contentDescription = null,
                        tint = WHATSAPP_GREEN,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.mini_app_whatsapp),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(WHATSAPP_TEAL)
                        .border(1.dp, WHATSAPP_GREEN.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                        .clickable {
                            val launched = launchFirstInstalledFreeform(
                                context = context,
                                appsRepository = appsRepo,
                                packages = listOf("com.whatsapp", "com.whatsapp.w4b"),
                                windowSize = windowSize
                            )
                            if (launched) {
                                onMinimizeWindow()
                            } else {
                                Toast.makeText(context, notInstalledMsg, Toast.LENGTH_SHORT).show()
                            }
                        }
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                        .testTag("mini_wa_open_floating"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = WHATSAPP_GREEN,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = stringResource(R.string.island_open_freeform),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            // Tab Strip: Chats | WhatsApp Web | Quick Send
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1F2C34))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val tabs = listOf(
                    WhatsAppTab.CHATS to R.string.mini_wa_tab_chats,
                    WhatsAppTab.WEB to R.string.mini_wa_tab_web,
                    WhatsAppTab.QUICK_SEND to R.string.mini_wa_tab_send
                )
                tabs.forEach { (tab, labelRes) ->
                    val selected = activeTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) WHATSAPP_TEAL else Color.Transparent)
                            .clickable { activeTab = tab }
                            .padding(vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(labelRes),
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) WHATSAPP_GREEN else Color(0xFF94A3B8),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 2. Body Viewport matching Browser/Translator rounded card frame
        when (activeTab) {
            WhatsAppTab.CHATS -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF0E1721))
                        .border(1.dp, WHATSAPP_GREEN.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                        .padding(8.dp)
                ) {
                    if (!hasNotifAccess && waMessages.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = WHATSAPP_GREEN,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.mini_msg_perm_desc),
                                fontSize = 11.sp,
                                color = Color(0xFFCBD5E1),
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = stringResource(R.string.mini_msg_enable_btn),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF081C15),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(WHATSAPP_GREEN)
                                        .clickable {
                                            hasNotifAccess = PermissionUtils.hasNotificationListenerAccess(context)
                                            context.startActivity(PermissionUtils.buildNotificationListenerSettingsIntent())
                                        }
                                        .padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                                Text(
                                    text = stringResource(R.string.mini_wa_tab_web),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(Color(0xFF1F2C34))
                                        .clickable { activeTab = WhatsAppTab.WEB }
                                        .padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
                        }
                    } else if (waMessages.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(R.string.mini_wa_empty_chats),
                                fontSize = 11.5.sp,
                                color = Color(0xFF94A3B8)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = stringResource(R.string.mini_wa_tab_web),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF081C15),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(WHATSAPP_GREEN)
                                        .clickable { activeTab = WhatsAppTab.WEB }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                                Text(
                                    text = stringResource(R.string.mini_wa_tab_send),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(Color(0xFF1F2C34))
                                        .clickable { activeTab = WhatsAppTab.QUICK_SEND }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            items(waMessages, key = { it.id }) { msg ->
                                val trKey = "${msg.id}:$targetLang"
                                val translated = translations[trKey]
                                val isBusy = translating[trKey] == true
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF1F2C34))
                                        .border(0.8.dp, WHATSAPP_GREEN.copy(alpha = 0.22f), RoundedCornerShape(12.dp))
                                        .padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = msg.sender,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = WHATSAPP_GREEN,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        SmallMsgActionChip(
                                            icon = Icons.Rounded.Translate,
                                            tint = Color(0xFF38BDF8),
                                            contentDesc = stringResource(R.string.mini_app_translate),
                                            onClick = {
                                                if (!isBusy) {
                                                    translating[trKey] = true
                                                    scope.launch {
                                                        GoogleTranslateClient.translate(msg.body, "auto", targetLang)
                                                            .onSuccess { res -> translations[trKey] = res.translatedText }
                                                        translating[trKey] = false
                                                    }
                                                }
                                            }
                                        )
                                        SmallMsgActionChip(
                                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                            tint = WHATSAPP_GREEN,
                                            contentDesc = stringResource(R.string.mini_msg_speak),
                                            onClick = { speakText(tts, ttsReady, translated ?: msg.body, null) }
                                        )
                                        SmallMsgActionChip(
                                            icon = Icons.Rounded.ContentCopy,
                                            tint = Color(0xFFCBD5E1),
                                            contentDesc = stringResource(R.string.mini_msg_copy),
                                            onClick = {
                                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                cm.setPrimaryClip(ClipData.newPlainText("WhatsApp", translated ?: msg.body))
                                                Toast.makeText(context, copiedMsg, Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                    }
                                    Text(
                                        text = msg.body,
                                        fontSize = 11.5.sp,
                                        color = Color.White,
                                        lineHeight = 16.sp
                                    )
                                    if (!translated.isNullOrBlank()) {
                                        Text(
                                            text = translated,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFFA7F3D0),
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            WhatsAppTab.WEB -> {
                if (progress in 1..99) {
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .clip(CircleShape),
                        color = WHATSAPP_GREEN,
                        trackColor = Color(0xFF1F2C34)
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF0E1721))
                        .border(1.dp, WHATSAPP_GREEN.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                requestKbState()
                            }
                        }
                ) {
                    if (rendererCrashed) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(R.string.mini_browser_crashed),
                                fontSize = 11.5.sp,
                                color = Color(0xFFFDA4AF)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.mini_browser_reload),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF081C15),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(WHATSAPP_GREEN)
                                    .clickable {
                                        rendererCrashed = false
                                        webNonce++
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    } else {
                        key(webNonce) {
                            AndroidView(
                                factory = { ctx ->
                                    WebView(ctx).apply {
                                        layoutParams = ViewGroup.LayoutParams(
                                            ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.MATCH_PARENT
                                        )
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                            setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
                                        }
                                        settings.javaScriptEnabled = true
                                        settings.domStorageEnabled = true
                                        settings.useWideViewPort = true
                                        settings.loadWithOverviewMode = true
                                        settings.setSupportZoom(true)
                                        settings.builtInZoomControls = true
                                        settings.displayZoomControls = false
                                        // Desktop User-Agent so web.whatsapp.com loads the linked devices view
                                        settings.userAgentString =
                                            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"
                                        applyMiniWebDarkMode(this, darkWebMode)
                                        webViewClient = object : WebViewClient() {
                                            override fun onPageFinished(view: WebView?, url: String?) {
                                                canGoBack = view?.canGoBack() == true
                                                canGoForward = view?.canGoForward() == true
                                            }

                                            override fun onRenderProcessGone(
                                                view: WebView?,
                                                detail: RenderProcessGoneDetail?
                                            ): Boolean {
                                                rendererCrashed = true
                                                return true
                                            }
                                        }
                                        webChromeClient = object : WebChromeClient() {
                                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                                progress = newProgress
                                            }
                                        }
                                        loadUrl("https://web.whatsapp.com")
                                        webViewRef = this
                                    }
                                },
                                update = { view ->
                                    applyMiniWebDarkMode(view, darkWebMode)
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                // Bottom Mobile Web Bar matching MiniBrowserBody
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(13.dp))
                        .background(Color(0xFF111B21))
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MiniBrowserBarBtn(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        enabled = canGoBack,
                        active = false,
                        onClick = { webViewRef?.goBack() }
                    )
                    MiniBrowserBarBtn(
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        enabled = canGoForward,
                        active = false,
                        onClick = { webViewRef?.goForward() }
                    )
                    MiniBrowserBarBtn(
                        icon = Icons.Rounded.DarkMode,
                        enabled = true,
                        active = darkWebMode,
                        onClick = { darkWebMode = !darkWebMode }
                    )
                    MiniBrowserBarBtn(
                        icon = Icons.Rounded.Refresh,
                        enabled = true,
                        active = false,
                        onClick = { webViewRef?.reload() }
                    )
                }
            }

            WhatsAppTab.QUICK_SEND -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF111B21))
                        .border(1.dp, WHATSAPP_GREEN.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(11.dp))
                            .background(Color(0xFF1F2C34))
                            .border(
                                1.dp,
                                if (isKeyboardFocusable) WHATSAPP_GREEN else Color.White.copy(alpha = 0.1f),
                                RoundedCornerShape(11.dp)
                            )
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                    requestKbState()
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        if (phoneInput.isEmpty()) {
                            Text(
                                text = stringResource(R.string.mini_wa_phone_hint),
                                fontSize = 11.5.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                        BasicTextField(
                            value = phoneInput,
                            onValueChange = { phoneInput = it.take(24) },
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 12.5.sp, color = Color.White),
                            cursorBrush = SolidColor(WHATSAPP_GREEN),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { if (it.isFocused) requestKbState() }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1F2C34))
                            .border(
                                1.dp,
                                if (isKeyboardFocusable) WHATSAPP_GREEN else Color.White.copy(alpha = 0.1f),
                                RoundedCornerShape(12.dp)
                            )
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                    requestKbState()
                                }
                            }
                            .padding(10.dp)
                    ) {
                        if (msgInput.isEmpty()) {
                            Text(
                                text = stringResource(R.string.mini_wa_msg_hint),
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                        BasicTextField(
                            value = msgInput,
                            onValueChange = { msgInput = it.take(800) },
                            textStyle = TextStyle(fontSize = 12.5.sp, color = Color.White, lineHeight = 18.sp),
                            cursorBrush = SolidColor(WHATSAPP_GREEN),
                            modifier = Modifier
                                .fillMaxSize()
                                .onFocusChanged { if (it.isFocused) requestKbState() }
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(WHATSAPP_GREEN)
                            .clickable {
                                val cleanPhone = phoneInput.replace(Regex("[^0-9+]"), "").removePrefix("+")
                                val uri = if (cleanPhone.isNotBlank()) {
                                    Uri.parse("https://wa.me/$cleanPhone?text=${Uri.encode(msgInput)}")
                                } else {
                                    Uri.parse("https://wa.me/?text=${Uri.encode(msgInput)}")
                                }
                                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                runCatching { context.startActivity(intent) }.onFailure {
                                    Toast.makeText(context, notInstalledMsg, Toast.LENGTH_SHORT).show()
                                }
                            }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = null,
                            tint = Color(0xFF081C15),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.mini_wa_send_btn),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF081C15)
                        )
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MiniTikTokBody(
    windowSize: FreeformWindowSize,
    targetLang: String,
    isKeyboardFocusable: Boolean,
    onRequestKeyboard: () -> Unit,
    onMinimizeWindow: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val requestKbState by rememberUpdatedState(onRequestKeyboard)
    val appsRepo = remember(context) { InstalledAppsRepository(context) }
    val (ttsReady, tts) = rememberTtsHelper()

    var searchQuery by remember { mutableStateOf("") }
    var activeUrl by remember { mutableStateOf("https://www.tiktok.com") }
    var progress by remember { mutableIntStateOf(0) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    var darkWebMode by remember { mutableStateOf(true) }

    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var rendererCrashed by remember { mutableStateOf(false) }
    var webNonce by remember { mutableIntStateOf(0) }

    var showCaptionTranslation by remember { mutableStateOf(false) }
    var isTranslatingCaptions by remember { mutableStateOf(false) }
    var translatedCaptions by remember { mutableStateOf("") }
    var captionError by remember { mutableStateOf<String?>(null) }

    val noTextMsg = stringResource(R.string.mini_translate_no_screen_text)
    val translateErrMsg = stringResource(R.string.mini_translate_error)
    val copiedMsg = stringResource(R.string.mini_translate_copied)
    val notInstalledMsg = stringResource(R.string.mini_tiktok_not_installed)

    fun loadTikTokUrl(url: String) {
        activeUrl = url
        showCaptionTranslation = false
        if (rendererCrashed) {
            rendererCrashed = false
            webNonce++
        } else {
            webViewRef?.loadUrl(url)
        }
    }

    fun translateVisibleCaptions() {
        val wv = webViewRef ?: return
        showCaptionTranslation = true
        isTranslatingCaptions = true
        captionError = null
        wv.evaluateJavascript(
            "(function(){return ((document.body&&document.body.innerText)||document.title||'').trim().slice(0,1100);})();"
        ) { rawJson ->
            val extracted = runCatching {
                val parsed = JSONTokener(rawJson ?: "\"\"").nextValue()
                (parsed as? String).orEmpty().trim()
            }.getOrDefault("")
            if (extracted.isBlank()) {
                isTranslatingCaptions = false
                captionError = noTextMsg
            } else {
                scope.launch {
                    val res = GoogleTranslateClient.translate(extracted, "auto", targetLang)
                    isTranslatingCaptions = false
                    res.onSuccess { tr ->
                        translatedCaptions = tr.translatedText
                    }.onFailure {
                        captionError = translateErrMsg
                    }
                }
            }
        }
    }

    DisposableEffect(webNonce) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                webChromeClient = null
                destroy()
            }
            webViewRef = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        // 1. Sleek TikTok Header Card (matches Browser omnibox card styling)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF10131C))
                .border(
                    1.dp,
                    Brush.horizontalGradient(listOf(TIKTOK_CYAN.copy(alpha = 0.55f), TIKTOK_ROSE.copy(alpha = 0.55f))),
                    RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(TIKTOK_CYAN.copy(alpha = 0.28f), TIKTOK_ROSE.copy(alpha = 0.28f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF1A1F2E))
                        .border(
                            1.dp,
                            if (isKeyboardFocusable) TIKTOK_CYAN else Color.Transparent,
                            RoundedCornerShape(10.dp)
                        )
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                requestKbState()
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = stringResource(R.string.mini_tiktok_search_hint),
                            fontSize = 11.sp,
                            color = Color(0xFF64748B),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it.take(60) },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 11.5.sp, color = Color.White),
                        cursorBrush = SolidColor(TIKTOK_CYAN),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                val clean = searchQuery.trim()
                                if (clean.isNotEmpty()) {
                                    loadTikTokUrl("https://www.tiktok.com/search?q=${Uri.encode(clean)}")
                                }
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { if (it.isFocused) requestKbState() }
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(TIKTOK_ROSE.copy(alpha = 0.85f))
                        .clickable {
                            val launched = launchFirstInstalledFreeform(
                                context = context,
                                appsRepository = appsRepo,
                                packages = listOf(
                                    "com.zhiliaoapp.musically",
                                    "com.ss.android.ugc.trill",
                                    "com.zhiliaoapp.musically.go"
                                ),
                                windowSize = windowSize
                            )
                            if (launched) {
                                onMinimizeWindow()
                            } else {
                                Toast.makeText(context, notInstalledMsg, Toast.LENGTH_SHORT).show()
                            }
                        }
                        .padding(horizontal = 7.dp, vertical = 5.dp)
                        .testTag("mini_tiktok_open_floating"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = stringResource(R.string.island_open_freeform),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            // Quick Feed Pills: For You | Explore | Translate Captions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isExplore = activeUrl.contains("/explore")
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (!isExplore) TIKTOK_ROSE.copy(alpha = 0.25f) else Color(0xFF1A1F2E))
                        .clickable { loadTikTokUrl("https://www.tiktok.com") }
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayCircle,
                        contentDescription = null,
                        tint = if (!isExplore) TIKTOK_ROSE else Color(0xFF94A3B8),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = stringResource(R.string.mini_tiktok_tab_foryou),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isExplore) TIKTOK_CYAN.copy(alpha = 0.20f) else Color(0xFF1A1F2E))
                        .clickable { loadTikTokUrl("https://www.tiktok.com/explore") }
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = null,
                        tint = if (isExplore) TIKTOK_CYAN else Color(0xFF94A3B8),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = stringResource(R.string.mini_tiktok_tab_explore),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }

        if (progress in 1..99) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .clip(CircleShape),
                color = TIKTOK_ROSE,
                trackColor = Color(0xFF1A1F2E)
            )
        }

        // Inline Caption / Comment Translator Card (matches MiniBrowserBody)
        AnimatedVisibility(visible = showCaptionTranslation) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 135.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0C2340))
                    .border(1.dp, TIKTOK_CYAN.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .padding(9.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.mini_tiktok_translate_btn),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TIKTOK_CYAN
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        if (translatedCaptions.isNotBlank()) {
                            SmallMsgActionChip(
                                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                tint = Color(0xFF34D399),
                                contentDesc = stringResource(R.string.mini_msg_speak),
                                onClick = { speakText(tts, ttsReady, translatedCaptions, targetLang) }
                            )
                            SmallMsgActionChip(
                                icon = Icons.Rounded.ContentCopy,
                                tint = Color(0xFF7DD3FC),
                                contentDesc = stringResource(R.string.mini_msg_copy),
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("TikTokTranslation", translatedCaptions))
                                    Toast.makeText(context, copiedMsg, Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                        SmallMsgActionChip(
                            icon = Icons.Rounded.Close,
                            tint = Color(0xFFFB7185),
                            contentDesc = stringResource(R.string.mini_cd_close),
                            onClick = { showCaptionTranslation = false }
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    when {
                        isTranslatingCaptions -> {
                            Text(
                                text = "Translating…",
                                fontSize = 11.5.sp,
                                color = Color(0xFF7DD3FC)
                            )
                        }
                        captionError != null -> {
                            Text(
                                text = captionError.orEmpty(),
                                fontSize = 11.sp,
                                color = Color(0xFFFDA4AF)
                            )
                        }
                        else -> {
                            Text(
                                text = translatedCaptions,
                                fontSize = 12.sp,
                                color = Color(0xFFE0F2FE),
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            }
        }

        // 2. Framed Embedded TikTok Player Viewport
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black)
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        requestKbState()
                    }
                }
        ) {
            if (rendererCrashed) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.mini_browser_crashed),
                        fontSize = 11.5.sp,
                        color = Color(0xFFFDA4AF)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.mini_browser_reload),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(TIKTOK_ROSE)
                            .clickable {
                                rendererCrashed = false
                                webNonce++
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            } else {
                key(webNonce) {
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
                                }
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.mediaPlaybackRequiresUserGesture = false
                                settings.useWideViewPort = true
                                settings.loadWithOverviewMode = true
                                applyMiniWebDarkMode(this, darkWebMode)
                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: WebResourceRequest?
                                    ): Boolean {
                                        val url = request?.url?.toString().orEmpty()
                                        return !(url.startsWith("http://") || url.startsWith("https://"))
                                    }

                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        canGoBack = view?.canGoBack() == true
                                        canGoForward = view?.canGoForward() == true
                                    }

                                    override fun onRenderProcessGone(
                                        view: WebView?,
                                        detail: RenderProcessGoneDetail?
                                    ): Boolean {
                                        rendererCrashed = true
                                        return true
                                    }
                                }
                                webChromeClient = object : WebChromeClient() {
                                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                        progress = newProgress
                                    }
                                }
                                loadUrl(activeUrl)
                                webViewRef = this
                            }
                        },
                        update = { view ->
                            applyMiniWebDarkMode(view, darkWebMode)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // 3. Bottom Mobile Action Bar (matches MiniBrowserBody)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(13.dp))
                .background(Color(0xFF10131C))
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MiniBrowserBarBtn(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                enabled = canGoBack,
                active = false,
                onClick = { webViewRef?.goBack() }
            )
            MiniBrowserBarBtn(
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                enabled = canGoForward,
                active = false,
                onClick = { webViewRef?.goForward() }
            )
            MiniBrowserBarBtn(
                icon = Icons.Rounded.Home,
                enabled = true,
                active = false,
                onClick = { loadTikTokUrl("https://www.tiktok.com") }
            )
            MiniBrowserBarBtn(
                icon = Icons.Rounded.Translate,
                enabled = true,
                active = showCaptionTranslation,
                onClick = { translateVisibleCaptions() }
            )
            MiniBrowserBarBtn(
                icon = Icons.Rounded.DarkMode,
                enabled = true,
                active = darkWebMode,
                onClick = { darkWebMode = !darkWebMode }
            )
            MiniBrowserBarBtn(
                icon = Icons.Rounded.Refresh,
                enabled = true,
                active = false,
                onClick = { webViewRef?.reload() }
            )
        }
    }
}

@Composable
fun MiniCustomAppBody(
    app: ShortcutApp,
    appIcon: Drawable?,
    windowSize: FreeformWindowSize,
    targetLang: String,
    onSelectWindowSize: (FreeformWindowSize) -> Unit,
    onLaunchFreeform: () -> Unit,
    onLaunchNormal: () -> Unit,
    onRemoveApp: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val allMessages by MessageNotificationStore.messages.collectAsState()
    val (ttsReady, tts) = rememberTtsHelper()
    val appMessages = remember(allMessages, app.packageName) {
        allMessages.filter { it.packageName == app.packageName }
    }
    val translations = remember { mutableStateMapOf<String, String>() }
    val translating = remember { mutableStateMapOf<String, Boolean>() }
    val iconBitmap = remember(app.packageName, appIcon) { appIcon?.toSafeBitmap(128) }
    val copiedMsg = stringResource(R.string.mini_msg_copied)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 1. Sleek Header Card matching Translator / Browser style
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF131D31))
                .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (iconBitmap != null) {
                Image(
                    bitmap = iconBitmap.asImageBitmap(),
                    contentDescription = app.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E293B)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = app.label,
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.label,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = app.packageName,
                    fontSize = 9.5.sp,
                    color = Color(0xFF94A3B8),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            MiniHeaderIconBtn(
                icon = Icons.Rounded.DeleteOutline,
                tint = Color(0xFFFB7185),
                contentDesc = stringResource(R.string.mini_custom_remove_btn),
                onClick = onRemoveApp
            )
        }

        // 2. Window Size Selector + Floating Launch Actions Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0C2340))
                .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.42f), RoundedCornerShape(16.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val sizes = listOf(
                    FreeformWindowSize.SMALL to R.string.freeform_size_small,
                    FreeformWindowSize.MEDIUM to R.string.freeform_size_medium,
                    FreeformWindowSize.LARGE to R.string.freeform_size_large
                )
                sizes.forEach { (sz, labelRes) ->
                    val selected = windowSize == sz
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) Color(0xFF0EA5E9) else Color(0xFF131D31))
                            .clickable { onSelectWindowSize(sz) }
                            .padding(vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(labelRes),
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color.White else Color(0xFF94A3B8)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1.4f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0EA5E9))
                        .clickable(onClick = onLaunchFreeform)
                        .padding(horizontal = 10.dp, vertical = 9.dp)
                        .testTag("mini_custom_open_floating"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(R.string.mini_custom_open_floating),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E293B))
                        .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .clickable(onClick = onLaunchNormal)
                        .padding(horizontal = 8.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.mini_custom_open_normal),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFE0F2FE),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 3. Recent Live Notifications for This App (with Inline Translate + Speak)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0E1729))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                .padding(9.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(R.string.mini_custom_notifs_title),
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF7DD3FC)
            )
            if (appMessages.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.mini_custom_no_notifs),
                        fontSize = 11.sp,
                        color = Color(0xFF64748B)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    items(appMessages, key = { it.id }) { msg ->
                        val trKey = "${msg.id}:$targetLang"
                        val translated = translations[trKey]
                        val busy = translating[trKey] == true
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(11.dp))
                                .background(Color(0xFF131D31))
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = msg.sender,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF38BDF8),
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                SmallMsgActionChip(
                                    icon = Icons.Rounded.Translate,
                                    tint = Color(0xFF7DD3FC),
                                    contentDesc = stringResource(R.string.mini_app_translate),
                                    onClick = {
                                        if (!busy) {
                                            translating[trKey] = true
                                            scope.launch {
                                                GoogleTranslateClient.translate(msg.body, "auto", targetLang)
                                                    .onSuccess { res -> translations[trKey] = res.translatedText }
                                                translating[trKey] = false
                                            }
                                        }
                                    }
                                )
                                SmallMsgActionChip(
                                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                    tint = Color(0xFF34D399),
                                    contentDesc = stringResource(R.string.mini_msg_speak),
                                    onClick = { speakText(tts, ttsReady, translated ?: msg.body, null) }
                                )
                                SmallMsgActionChip(
                                    icon = Icons.Rounded.ContentCopy,
                                    tint = Color(0xFFCBD5E1),
                                    contentDesc = stringResource(R.string.mini_msg_copy),
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("AppMessage", translated ?: msg.body))
                                        Toast.makeText(context, copiedMsg, Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                            Text(
                                text = msg.body,
                                fontSize = 11.5.sp,
                                color = Color.White,
                                lineHeight = 16.sp
                            )
                            if (!translated.isNullOrBlank()) {
                                Text(
                                    text = translated,
                                    fontSize = 11.5.sp,
                                    color = Color(0xFFA7F3D0),
                                    lineHeight = 16.sp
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
fun MiniAddCustomAppBody(
    pinnedApps: List<ShortcutApp>,
    isKeyboardFocusable: Boolean,
    onRequestKeyboard: () -> Unit,
    onAddApp: (InstalledAppInfo) -> Unit,
    onRemoveApp: (String) -> Unit,
    onOpenPinnedApp: (ShortcutApp) -> Unit
) {
    val context = LocalContext.current
    val requestKbState by rememberUpdatedState(onRequestKeyboard)
    val repo = remember(context) { InstalledAppsRepository(context) }

    var installedApps by remember { mutableStateOf<List<InstalledAppInfo>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var query by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        isLoading = true
        installedApps = repo.getLaunchableApps()
        isLoading = false
    }

    val pinnedPackages = remember(pinnedApps) { pinnedApps.map { it.packageName }.toSet() }
    val filteredApps = remember(installedApps, query) {
        val clean = query.trim().lowercase()
        if (clean.isEmpty()) installedApps
        else installedApps.filter {
            it.label.lowercase().contains(clean) || it.packageName.lowercase().contains(clean)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF131D31))
                .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .padding(9.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(R.string.mini_add_custom_app_title),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = stringResource(R.string.mini_add_custom_app_desc),
                fontSize = 10.sp,
                color = Color(0xFF94A3B8)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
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
                    .padding(horizontal = 9.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = Color(0xFF38BDF8),
                    modifier = Modifier.size(15.dp)
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = stringResource(R.string.mini_freeform_search_hint),
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it.take(40) },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 12.sp, color = Color.White),
                        cursorBrush = SolidColor(Color(0xFF38BDF8)),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { if (it.isFocused) requestKbState() }
                    )
                }
                if (query.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier
                            .size(15.dp)
                            .clickable { query = "" }
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0E1729))
                .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                .padding(7.dp)
        ) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        color = Color(0xFF38BDF8),
                        modifier = Modifier.size(26.dp),
                        strokeWidth = 2.5.dp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        val isPinned = pinnedPackages.contains(app.packageName)
                        val bitmap = remember(app.packageName) { app.icon?.toSafeBitmap(96) }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(11.dp))
                                .background(if (isPinned) Color(0xFF0C2340) else Color(0xFF131D31))
                                .border(
                                    0.8.dp,
                                    if (isPinned) Color(0xFF38BDF8).copy(alpha = 0.5f) else Color.White.copy(alpha = 0.06f),
                                    RoundedCornerShape(11.dp)
                                )
                                .clickable {
                                    if (isPinned) {
                                        onOpenPinnedApp(
                                            ShortcutApp(app.packageName, app.label, app.activityName)
                                        )
                                    } else {
                                        onAddApp(app)
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = app.label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Apps,
                                    contentDescription = app.label,
                                    tint = Color(0xFF38BDF8),
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Text(
                                text = app.label,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isPinned) Color(0xFF059669) else Color(0xFF0EA5E9))
                                    .clickable {
                                        if (isPinned) onRemoveApp(app.packageName) else onAddApp(app)
                                    }
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPinned) Icons.Rounded.Check else Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = stringResource(
                                        if (isPinned) R.string.mini_custom_added else R.string.mini_custom_add_btn
                                    ),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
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
private fun MiniBrowserBarBtn(
    icon: ImageVector,
    enabled: Boolean,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(
                when {
                    active -> Color(0xFF38BDF8).copy(alpha = 0.22f)
                    enabled -> Color.White.copy(alpha = 0.07f)
                    else -> Color.Transparent
                }
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = when {
                active -> Color(0xFF38BDF8)
                enabled -> Color.White
                else -> Color(0xFF475569)
            },
            modifier = Modifier.size(17.dp)
        )
    }
}
