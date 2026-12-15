package com.example.ui.components

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.util.GoogleTranslateClient
import kotlinx.coroutines.launch
import org.json.JSONTokener

private data class BrowserQuickSite(
    val title: String,
    val url: String,
    val icon: ImageVector,
    val accent: Color
)

private val BROWSER_QUICK_SITES = listOf(
    BrowserQuickSite("Google", "https://www.google.com", Icons.Rounded.Search, Color(0xFF4285F4)),
    BrowserQuickSite("YouTube", "https://m.youtube.com", Icons.Rounded.PlayCircle, Color(0xFFEF4444)),
    BrowserQuickSite("Wikipedia", "https://ar.m.wikipedia.org", Icons.Rounded.MenuBook, Color(0xFF94A3B8)),
    BrowserQuickSite("GitHub", "https://github.com", Icons.Rounded.Code, Color(0xFFA855F7)),
    BrowserQuickSite("DuckDuckGo", "https://duckduckgo.com", Icons.Rounded.Shield, Color(0xFFF97316)),
    BrowserQuickSite("Reddit", "https://www.reddit.com", Icons.Rounded.Forum, Color(0xFFFB7185)),
    BrowserQuickSite("News", "https://news.google.com", Icons.Rounded.Newspaper, Color(0xFF0EA5E9)),
    BrowserQuickSite("Translate", "https://translate.google.com", Icons.Rounded.Translate, Color(0xFF34D399))
)

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MiniBrowserBody(
    isKeyboardFocusable: Boolean,
    onRequestKeyboard: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val requestKbState by rememberUpdatedState(onRequestKeyboard)
    val (ttsReady, tts) = rememberTtsHelper()

    var showHomePage by remember { mutableStateOf(true) }
    var searchInput by remember { mutableStateOf("") }
    var activeUrl by remember { mutableStateOf("https://www.google.com") }
    var pageTitle by remember { mutableStateOf("") }
    var progress by remember { mutableIntStateOf(0) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    var darkWebMode by remember { mutableStateOf(true) }

    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var rendererCrashed by remember { mutableStateOf(false) }
    var webViewNonce by remember { mutableIntStateOf(0) }

    var showPageTranslation by remember { mutableStateOf(false) }
    var isTranslatingPage by remember { mutableStateOf(false) }
    var translatedPageText by remember { mutableStateOf("") }
    var pageTranslationError by remember { mutableStateOf<String?>(null) }

    val recentUrls = remember { mutableStateListOf<String>() }

    val urlCopiedMsg = stringResource(R.string.mini_browser_url_copied)
    val translateCopiedMsg = stringResource(R.string.mini_translate_copied)
    val translateErrMsg = stringResource(R.string.mini_translate_error)
    val noTextMsg = stringResource(R.string.mini_translate_no_screen_text)

    fun normalizeUrl(raw: String): String {
        val trimmed = raw.trim()
        return when {
            trimmed.isEmpty() -> "https://www.google.com"
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> "https://www.google.com/search?q=${Uri.encode(trimmed)}"
        }
    }

    fun navigateTo(raw: String) {
        val finalUrl = normalizeUrl(raw)
        activeUrl = finalUrl
        searchInput = finalUrl
        showHomePage = false
        showPageTranslation = false
        if (!recentUrls.contains(finalUrl)) {
            recentUrls.add(0, finalUrl)
            if (recentUrls.size > 6) recentUrls.removeAt(recentUrls.lastIndex)
        }
        if (rendererCrashed) {
            rendererCrashed = false
            webViewNonce++
        } else {
            webViewRef?.loadUrl(finalUrl)
        }
    }

    fun applyWebDarkSetting(view: WebView?, enabled: Boolean) {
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

    fun translateCurrentPage() {
        val wv = webViewRef
        if (showHomePage || wv == null) return
        showPageTranslation = true
        isTranslatingPage = true
        pageTranslationError = null
        wv.evaluateJavascript(
            "(function(){return ((document.body&&document.body.innerText)||document.title||'').trim().slice(0,1300);})();"
        ) { rawJson ->
            val extracted = runCatching {
                val parsed = JSONTokener(rawJson ?: "\"\"").nextValue()
                (parsed as? String).orEmpty().trim()
            }.getOrDefault("")
            if (extracted.isBlank()) {
                isTranslatingPage = false
                pageTranslationError = noTextMsg
            } else {
                scope.launch {
                    val res = GoogleTranslateClient.translate(extracted, "auto", "ar")
                    isTranslatingPage = false
                    res.onSuccess { tr ->
                        translatedPageText = tr.translatedText
                    }.onFailure {
                        pageTranslationError = translateErrMsg
                    }
                }
            }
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        // 1. Sleek Mobile Omnibox Search Card (matches Translator's header card style)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF131D31))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                .padding(horizontal = 7.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val isHttps = !showHomePage && activeUrl.startsWith("https://")
            Icon(
                imageVector = if (isHttps) Icons.Rounded.Lock else Icons.Rounded.Public,
                contentDescription = null,
                tint = if (isHttps) Color(0xFF34D399) else Color(0xFF38BDF8),
                modifier = Modifier.size(15.dp)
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
                    .padding(horizontal = 9.dp, vertical = 6.dp)
            ) {
                if (searchInput.isEmpty()) {
                    Text(
                        text = stringResource(R.string.mini_browser_url_hint),
                        fontSize = 11.5.sp,
                        color = Color(0xFF64748B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = searchInput,
                    onValueChange = { searchInput = it },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 11.5.sp, color = Color.White),
                    cursorBrush = SolidColor(Color(0xFF38BDF8)),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { navigateTo(searchInput) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { if (it.isFocused) requestKbState() }
                )
            }

            if (searchInput.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = null,
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier
                        .size(15.dp)
                        .clickable { searchInput = "" }
                )
            }

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color(0xFF0284C7))
                    .clickable { navigateTo(searchInput) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = stringResource(R.string.mini_browser_search_go),
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        if (!showHomePage && progress in 1..99 && !rendererCrashed) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .clip(CircleShape),
                color = Color(0xFF38BDF8),
                trackColor = Color(0xFF1E293B)
            )
        }

        // 2. Main Browser Surface: Either Sleek Native Start Dashboard OR Framed Dark WebView
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0E1729))
                .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.30f), RoundedCornerShape(16.dp))
        ) {
            if (showHomePage) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    // Hero Mobile Browser Start Card (accented blue card matching Translator)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(15.dp))
                            .background(Color(0xFF0C2340))
                            .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f), RoundedCornerShape(15.dp))
                            .padding(11.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.mini_browser_home_title),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE0F2FE)
                            )
                        }
                        Text(
                            text = stringResource(R.string.mini_browser_home_sub),
                            fontSize = 10.5.sp,
                            color = Color(0xFF7DD3FC)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            listOf("AI News", "Weather", "Tech", "Sports").forEach { topic ->
                                Text(
                                    text = topic,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFE0F2FE),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF0284C7).copy(alpha = 0.45f))
                                        .clickable { navigateTo(topic) }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // Quick Access App Grid (2 rows x 4 colorful app badges)
                    BROWSER_QUICK_SITES.chunked(4).forEach { rowSites ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowSites.forEach { site ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(Color(0xFF131D31))
                                        .border(
                                            0.8.dp,
                                            Color.White.copy(alpha = 0.08f),
                                            RoundedCornerShape(13.dp)
                                        )
                                        .clickable { navigateTo(site.url) }
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(site.accent.copy(alpha = 0.20f))
                                            .border(1.dp, site.accent.copy(alpha = 0.55f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = site.icon,
                                            contentDescription = site.title,
                                            tint = site.accent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = site.title,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFFE2E8F0),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    // Recent History Strip
                    if (recentUrls.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.mini_browser_recent),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF94A3B8)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            recentUrls.forEach { url ->
                                val host = remember(url) {
                                    runCatching { Uri.parse(url).host?.removePrefix("www.") ?: url }
                                        .getOrDefault(url)
                                }
                                Text(
                                    text = host,
                                    fontSize = 10.sp,
                                    color = Color(0xFF7DD3FC),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF131D31))
                                        .clickable { navigateTo(url) }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            } else if (rendererCrashed) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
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
                                    setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
                                }
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.useWideViewPort = true
                                settings.loadWithOverviewMode = true
                                settings.builtInZoomControls = true
                                settings.displayZoomControls = false
                                applyWebDarkSetting(this, darkWebMode)
                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: WebResourceRequest?
                                    ): Boolean = false

                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        url?.let {
                                            activeUrl = it
                                            searchInput = it
                                        }
                                        canGoBack = view?.canGoBack() == true
                                        canGoForward = view?.canGoForward() == true
                                        pageTitle = view?.title.orEmpty()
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

                                    override fun onReceivedTitle(view: WebView?, title: String?) {
                                        pageTitle = title.orEmpty()
                                    }
                                }
                                loadUrl(activeUrl)
                                webViewRef = this
                            }
                        },
                        update = { view ->
                            applyWebDarkSetting(view, darkWebMode)
                        },
                        onRelease = { view ->
                            view.stopLoading()
                            view.webChromeClient = null
                            view.destroy()
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // 3. Inline Page Translation Sheet (Native Translator Card inside Browser!)
        AnimatedVisibility(visible = showPageTranslation && !showHomePage) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 135.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0C2340))
                    .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.50f), RoundedCornerShape(14.dp))
                    .padding(9.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = pageTitle.ifBlank { stringResource(R.string.mini_app_translate) },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF38BDF8),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        if (translatedPageText.isNotBlank()) {
                            SmallMsgActionChip(
                                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                tint = Color(0xFF34D399),
                                contentDesc = stringResource(R.string.mini_msg_speak),
                                onClick = { speakText(tts, ttsReady, translatedPageText, "ar") }
                            )
                            SmallMsgActionChip(
                                icon = Icons.Rounded.ContentCopy,
                                tint = Color(0xFF7DD3FC),
                                contentDesc = stringResource(R.string.mini_msg_copy),
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("PageTranslation", translatedPageText))
                                    Toast.makeText(context, translateCopiedMsg, Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                        SmallMsgActionChip(
                            icon = Icons.Rounded.Close,
                            tint = Color(0xFFFB7185),
                            contentDesc = stringResource(R.string.mini_cd_close),
                            onClick = { showPageTranslation = false }
                        )
                    }
                }
                if (isTranslatingPage) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp),
                        color = Color(0xFF38BDF8),
                        trackColor = Color(0xFF1E293B)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = pageTranslationError ?: translatedPageText,
                            fontSize = 11.5.sp,
                            color = if (pageTranslationError != null) Color(0xFFFDA4AF) else Color(0xFFE0F2FE),
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // 4. Sleek Mobile Browser Bottom Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF131D31))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MiniHeaderIconBtn(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                tint = if (!showHomePage && canGoBack) Color.White else Color(0xFF64748B),
                onClick = {
                    if (!showHomePage) {
                        if (webViewRef?.canGoBack() == true) {
                            webViewRef?.goBack()
                        } else {
                            showHomePage = true
                            searchInput = ""
                        }
                    }
                }
            )
            MiniHeaderIconBtn(
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                tint = if (!showHomePage && canGoForward) Color.White else Color(0xFF64748B),
                onClick = {
                    if (!showHomePage && webViewRef?.canGoForward() == true) {
                        webViewRef?.goForward()
                    }
                }
            )
            MiniHeaderIconBtn(
                icon = Icons.Rounded.Home,
                tint = if (showHomePage) Color(0xFF38BDF8) else Color(0xFFCBD5E1),
                active = showHomePage,
                contentDesc = stringResource(R.string.mini_browser_home_title),
                onClick = {
                    showHomePage = true
                    showPageTranslation = false
                    searchInput = ""
                }
            )
            MiniHeaderIconBtn(
                icon = Icons.Rounded.Translate,
                tint = if (showPageTranslation) Color(0xFF34D399) else Color(0xFF38BDF8),
                active = showPageTranslation,
                contentDesc = stringResource(R.string.mini_app_translate),
                onClick = { translateCurrentPage() }
            )
            MiniHeaderIconBtn(
                icon = Icons.Rounded.DarkMode,
                tint = if (darkWebMode) Color(0xFFA78BFA) else Color(0xFF94A3B8),
                active = darkWebMode,
                onClick = { darkWebMode = !darkWebMode }
            )
            MiniHeaderIconBtn(
                icon = if (showHomePage) Icons.Rounded.Language else Icons.Rounded.Refresh,
                tint = Color(0xFF38BDF8),
                onClick = {
                    if (showHomePage) {
                        navigateTo(activeUrl)
                    } else {
                        webViewRef?.reload()
                    }
                }
            )
            MiniHeaderIconBtn(
                icon = Icons.Rounded.ContentCopy,
                tint = Color(0xFFCBD5E1),
                contentDesc = stringResource(R.string.mini_msg_copy),
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("URL", activeUrl))
                    Toast.makeText(context, urlCopiedMsg, Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}
