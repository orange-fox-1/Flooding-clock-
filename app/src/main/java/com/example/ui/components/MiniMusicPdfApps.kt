package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PdfReaderStore
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.util.MediaBluetoothHelper
import com.example.util.MediaPlaybackInfo
import com.example.util.PermissionUtils
import com.example.util.rememberBluetoothAudioState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun MiniMusicPlayerBody(
    onOpenBluetoothSettings: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val btState = rememberBluetoothAudioState()
    var mediaInfo by remember { mutableStateOf(MediaBluetoothHelper.readCurrentMediaInfo(context)) }
    var volumePct by remember { mutableIntStateOf(MediaBluetoothHelper.getMediaVolumePercent(context)) }
    var refreshTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(refreshTrigger) {
        while (true) {
            mediaInfo = MediaBluetoothHelper.readCurrentMediaInfo(context)
            volumePct = MediaBluetoothHelper.getMediaVolumePercent(context)
            delay(if (mediaInfo.isPlaying) 650L else 1_200L)
        }
    }

    val btColor = if (btState.isBluetoothConnected) Color(0xFF38BDF8) else Color(0xFF94A3B8)
    val btBg = if (btState.isBluetoothConnected) Color(0xFF0C4A6E).copy(alpha = 0.72f) else Color(0xFF131D31)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 1. Live Bluetooth Audio Connection Banner ("متصل بالبلوتوث مع جهاز آخر")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(btBg)
                .border(
                    1.dp,
                    if (btState.isBluetoothConnected) Color(0xFF38BDF8).copy(alpha = 0.65f)
                    else Color.White.copy(alpha = 0.08f),
                    RoundedCornerShape(12.dp)
                )
                .clickable {
                    if (onOpenBluetoothSettings != null) {
                        onOpenBluetoothSettings()
                    } else {
                        runCatching { context.startActivity(MediaBluetoothHelper.buildBluetoothSettingsIntent()) }
                    }
                }
                .padding(horizontal = 10.dp, vertical = 7.dp)
                .testTag("mini_music_bluetooth_banner"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(btColor.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (btState.isBluetoothConnected) Icons.Rounded.BluetoothConnected else Icons.Rounded.Speaker,
                    contentDescription = null,
                    tint = btColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when {
                        btState.isBluetoothConnected && !btState.deviceName.isNullOrBlank() ->
                            stringResource(R.string.mini_music_bt_connected, btState.deviceName)
                        btState.isBluetoothConnected ->
                            stringResource(R.string.mini_music_bt_connected_generic)
                        else ->
                            stringResource(R.string.mini_music_bt_speaker)
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (btState.isBluetoothConnected) Color(0xFFE0F2FE) else Color(0xFFCBD5E1),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (btState.isBluetoothConnected) {
                    Text(
                        text = stringResource(R.string.mini_music_bt_connected_generic),
                        fontSize = 9.5.sp,
                        color = Color(0xFF7DD3FC),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (btState.isBluetoothConnected) {
                Icon(
                    imageVector = Icons.Rounded.Headphones,
                    contentDescription = null,
                    tint = Color(0xFF34D399),
                    modifier = Modifier.size(16.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Bluetooth,
                    contentDescription = null,
                    tint = Color(0xFF64748B),
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        // 2. Now Playing Card
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF16223A), Color(0xFF0E1728))
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(16.dp))
                .padding(11.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Album Art or Sleek Music Visual
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF1E293B))
                        .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.3f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (mediaInfo.albumArt != null) {
                        Image(
                            bitmap = mediaInfo.albumArt!!.asImageBitmap(),
                            contentDescription = mediaInfo.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = if (mediaInfo.isPlaying) Color(0xFF34D399) else Color(0xFF38BDF8),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (mediaInfo.isPlaying) Color(0xFF34D399) else Color(0xFFFBBF24))
                        )
                        Text(
                            text = if (mediaInfo.isPlaying) {
                                stringResource(R.string.mini_music_playing)
                            } else {
                                stringResource(R.string.mini_music_paused)
                            } + if (mediaInfo.appLabel.isNotBlank()) " • ${mediaInfo.appLabel}" else "",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (mediaInfo.isPlaying) Color(0xFF34D399) else Color(0xFFFBBF24),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = mediaInfo.title.ifBlank { stringResource(R.string.mini_music_no_track) },
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (mediaInfo.artist.isNotBlank()) {
                        Text(
                            text = mediaInfo.artist,
                            fontSize = 11.sp,
                            color = Color(0xFF94A3B8),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Progress bar if duration available
            if (mediaInfo.durationMs > 0L) {
                val frac = (mediaInfo.positionMs.toFloat() / mediaInfo.durationMs.toFloat()).coerceIn(0f, 1f)
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    LinearProgressIndicator(
                        progress = { frac },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape),
                        color = Color(0xFF38BDF8),
                        trackColor = Color(0xFF1E293B)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatMediaDuration(mediaInfo.positionMs),
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 9.5.sp,
                            color = Color(0xFF94A3B8)
                        )
                        Text(
                            text = formatMediaDuration(mediaInfo.durationMs),
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 9.5.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }
            }

            // Playback Transport Buttons: Previous | Play/Pause | Next
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1E293B))
                        .clickable {
                            MediaBluetoothHelper.skipPrevious(context)
                            refreshTrigger++
                        }
                        .testTag("mini_music_prev"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            if (mediaInfo.isPlaying) Color(0xFF10B981) else Color(0xFF0EA5E9)
                        )
                        .clickable {
                            MediaBluetoothHelper.togglePlayPause(context)
                            refreshTrigger++
                        }
                        .testTag("mini_music_play_pause"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (mediaInfo.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1E293B))
                        .clickable {
                            MediaBluetoothHelper.skipNext(context)
                            refreshTrigger++
                        }
                        .testTag("mini_music_next"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // 3. Volume Control + Optional Rich Info Prompt
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF131D31))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = stringResource(R.string.mini_music_volume),
                tint = Color(0xFF38BDF8),
                modifier = Modifier.size(16.dp)
            )
            Slider(
                value = volumePct.toFloat(),
                onValueChange = { next ->
                    val pct = next.toInt()
                    volumePct = pct
                    MediaBluetoothHelper.setMediaVolumePercent(context, pct)
                },
                valueRange = 0f..100f,
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFF38BDF8),
                    activeTrackColor = Color(0xFF38BDF8),
                    inactiveTrackColor = Color(0xFF1E293B)
                ),
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "$volumePct%",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE2E8F0)
            )
        }

        if (!mediaInfo.hasRichSessionAccess) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF172554))
                    .clickable {
                        context.startActivity(PermissionUtils.buildNotificationListenerSettingsIntent())
                    }
                    .padding(horizontal = 9.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.mini_music_rich_hint),
                    fontSize = 9.5.sp,
                    color = Color(0xFFDBEAFE),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.mini_translate_enable_btn),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF38BDF8)
                )
            }
        }
    }
}

private fun formatMediaDuration(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return String.format(Locale.US, "%d:%02d", mins, secs)
}

@Composable
fun MiniPdfReaderBody(
    onRequestPickPdf: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val activeDoc by PdfReaderStore.activeDoc.collectAsState()
    val recentDocs by PdfReaderStore.recentDocs.collectAsState()
    val currentPage by PdfReaderStore.currentPage.collectAsState()
    val pageCount by PdfReaderStore.pageCount.collectAsState()
    val pageBitmap by PdfReaderStore.pageBitmap.collectAsState()
    val isLoading by PdfReaderStore.isLoading.collectAsState()
    val hasError by PdfReaderStore.hasError.collectAsState()

    var zoomScale by remember { mutableFloatStateOf(1.0f) }
    var nightMode by remember { mutableStateOf(false) }

    val invertColorFilter = remember(nightMode) {
        if (!nightMode) null
        else ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    -1f, 0f, 0f, 0f, 255f,
                    0f, -1f, 0f, 0f, 255f,
                    0f, 0f, -1f, 0f, 255f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(9.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        // Top Toolbar: Open PDF + File Name + Night Mode + Zoom Controls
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
                    .background(Color(0xFF0284C7))
                    .clickable { onRequestPickPdf() }
                    .padding(horizontal = 9.dp, vertical = 6.dp)
                    .testTag("mini_pdf_open_btn"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.FolderOpen,
                    contentDescription = stringResource(R.string.mini_pdf_open_btn),
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = stringResource(R.string.mini_pdf_open_btn),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1
                )
            }

            if (activeDoc != null) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (nightMode) Color(0xFF312E81) else Color(0xFF1E293B))
                        .border(
                            1.dp,
                            if (nightMode) Color(0xFF818CF8) else Color.Transparent,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { nightMode = !nightMode }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DarkMode,
                        contentDescription = null,
                        tint = if (nightMode) Color(0xFFA5B4FC) else Color(0xFFCBD5E1),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = stringResource(R.string.mini_pdf_night_mode),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }

                MiniHeaderIconBtn(
                    icon = Icons.Rounded.ZoomOut,
                    tint = Color(0xFFCBD5E1),
                    onClick = { zoomScale = (zoomScale - 0.25f).coerceAtLeast(1.0f) }
                )
                Text(
                    text = "${(zoomScale * 100).toInt()}%",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    color = Color(0xFF7DD3FC)
                )
                MiniHeaderIconBtn(
                    icon = Icons.Rounded.ZoomIn,
                    tint = Color(0xFF38BDF8),
                    onClick = { zoomScale = (zoomScale + 0.25f).coerceAtMost(2.5f) }
                )
            }
        }

        // Recent PDFs strip if more than 1 or active
        if (recentDocs.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                recentDocs.forEach { doc ->
                    val selected = activeDoc?.uriString == doc.uriString
                    Text(
                        text = doc.name,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) Color.White else Color(0xFF94A3B8),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) Color(0xFF0C4A6E) else Color(0xFF131D31))
                            .clickable {
                                scope.launch { PdfReaderStore.switchToRecent(context, doc) }
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Main PDF Viewer Canvas / Empty State
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(if (nightMode) Color(0xFF090D16) else Color(0xFF131D31))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(
                        color = Color(0xFF38BDF8),
                        modifier = Modifier.size(30.dp)
                    )
                }
                hasError -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.mini_pdf_error),
                            fontSize = 11.5.sp,
                            color = Color(0xFFFDA4AF)
                        )
                        Text(
                            text = stringResource(R.string.mini_pdf_open_btn),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF0284C7))
                                .clickable { onRequestPickPdf() }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                pageBitmap != null -> {
                    val bmp = pageBitmap!!
                    val baseWidthDp = 246f * zoomScale
                    val aspect = bmp.height.toFloat() / bmp.width.coerceAtLeast(1).toFloat()
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .horizontalScroll(rememberScrollState()),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = activeDoc?.name ?: "PDF Page",
                            contentScale = ContentScale.FillWidth,
                            colorFilter = invertColorFilter,
                            modifier = Modifier
                                .width(baseWidthDp.dp)
                                .height((baseWidthDp * aspect).dp)
                        )
                    }
                }
                else -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444).copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PictureAsPdf,
                                contentDescription = null,
                                tint = Color(0xFFFB7185),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.mini_pdf_empty_title),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = stringResource(R.string.mini_pdf_empty_desc),
                            fontSize = 10.5.sp,
                            color = Color(0xFF94A3B8)
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(11.dp))
                                .background(Color(0xFF0284C7))
                                .clickable { onRequestPickPdf() }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FolderOpen,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.mini_pdf_open_btn),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Bottom Page Navigation Bar
        if (pageCount > 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color(0xFF131D31))
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (currentPage > 0) Color(0xFF1E293B) else Color.Transparent)
                        .clickable(enabled = currentPage > 0) {
                            scope.launch { PdfReaderStore.goToPage(context, currentPage - 1) }
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = if (currentPage > 0) Color.White else Color(0xFF475569),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.mini_pdf_page_label, currentPage + 1, pageCount),
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF38BDF8)
                    )
                    activeDoc?.name?.let { name ->
                        Text(
                            text = name,
                            fontSize = 9.sp,
                            color = Color(0xFF94A3B8),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.width(120.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (currentPage < pageCount - 1) Color(0xFF1E293B) else Color.Transparent)
                        .clickable(enabled = currentPage < pageCount - 1) {
                            scope.launch { PdfReaderStore.goToPage(context, currentPage + 1) }
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = if (currentPage < pageCount - 1) Color.White else Color(0xFF475569),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
