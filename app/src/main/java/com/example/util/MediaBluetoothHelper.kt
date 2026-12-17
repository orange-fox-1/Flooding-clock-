package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.view.KeyEvent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.service.MessageNotificationListenerService
import kotlin.math.roundToInt

data class BluetoothAudioState(
    val isBluetoothConnected: Boolean = false,
    val deviceName: String? = null,
    val isAdapterEnabled: Boolean = false,
    val hasBtPermission: Boolean = true
)

data class MediaPlaybackInfo(
    val isPlaying: Boolean = false,
    val title: String = "",
    val artist: String = "",
    val albumArt: Bitmap? = null,
    val appPackage: String = "",
    val appLabel: String = "",
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val hasRichSessionAccess: Boolean = false,
    val hasActiveSession: Boolean = false
)

object MediaBluetoothHelper {

    fun hasBluetoothConnectPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    @SuppressLint("MissingPermission")
    fun readBluetoothAudioState(context: Context): BluetoothAudioState {
        val hasPerm = hasBluetoothConnectPermission(context)
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter = btManager?.adapter

        val adapterEnabled = runCatching { adapter?.isEnabled == true }.getOrDefault(false)

        // 1. Primary zero-permission detection via AudioManager output devices
        val btAudioDevice: AudioDeviceInfo? = runCatching {
            val outputs = audioManager?.getDevices(AudioManager.GET_DEVICES_OUTPUTS).orEmpty()
            outputs.firstOrNull { device ->
                isBluetoothAudioDeviceType(device.type)
            }
        }.getOrNull()

        var connected = btAudioDevice != null
        var deviceName = btAudioDevice?.productName?.toString()?.trim()?.takeIf { it.isNotBlank() }

        // 2. Fallback / enrichment via BluetoothAdapter profile states (if permitted)
        if (hasPerm && adapter != null && adapterEnabled) {
            runCatching {
                val a2dpState = adapter.getProfileConnectionState(BluetoothProfile.A2DP)
                val headsetState = adapter.getProfileConnectionState(BluetoothProfile.HEADSET)
                val leAudioState = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    adapter.getProfileConnectionState(BluetoothProfile.LE_AUDIO)
                } else {
                    BluetoothProfile.STATE_DISCONNECTED
                }
                if (a2dpState == BluetoothProfile.STATE_CONNECTED ||
                    headsetState == BluetoothProfile.STATE_CONNECTED ||
                    leAudioState == BluetoothProfile.STATE_CONNECTED
                ) {
                    connected = true
                }
                if (deviceName.isNullOrBlank() && connected) {
                    val bonded = adapter.bondedDevices.orEmpty()
                    val activeBonded = bonded.firstOrNull { dev ->
                        runCatching {
                            val m = dev.javaClass.getMethod("isConnected")
                            (m.invoke(dev) as? Boolean) == true
                        }.getOrDefault(false)
                    }
                    deviceName = activeBonded?.name?.trim()?.takeIf { it.isNotBlank() }
                }
            }
        }

        return BluetoothAudioState(
            isBluetoothConnected = connected,
            deviceName = deviceName,
            isAdapterEnabled = adapterEnabled,
            hasBtPermission = hasPerm
        )
    }

    private fun isBluetoothAudioDeviceType(type: Int): Boolean {
        if (type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
            type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
            type == AudioDeviceInfo.TYPE_HEARING_AID
        ) {
            return true
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                type == AudioDeviceInfo.TYPE_BLE_SPEAKER
            ) {
                return true
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (type == AudioDeviceInfo.TYPE_BLE_BROADCAST) {
                return true
            }
        }
        return false
    }

    fun buildBluetoothSettingsIntent(): Intent {
        return Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun getActiveMediaControllers(context: Context): List<MediaController> {
        if (!PermissionUtils.hasNotificationListenerAccess(context)) return emptyList()
        return runCatching {
            val msm = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
                ?: return emptyList()
            val listener = ComponentName(context, MessageNotificationListenerService::class.java)
            msm.getActiveSessions(listener)
        }.getOrDefault(emptyList())
    }

    fun readCurrentMediaInfo(context: Context): MediaPlaybackInfo {
        val hasAccess = PermissionUtils.hasNotificationListenerAccess(context)
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val controllers = getActiveMediaControllers(context)

        val preferred = controllers.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PAUSED ||
                it.playbackState?.state == PlaybackState.STATE_BUFFERING
        } ?: controllers.firstOrNull()

        if (preferred != null) {
            val meta = preferred.metadata
            val pbState = preferred.playbackState
            val stateCode = pbState?.state ?: PlaybackState.STATE_NONE
            val playing = stateCode == PlaybackState.STATE_PLAYING ||
                stateCode == PlaybackState.STATE_BUFFERING
            val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
                ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
                ?: ""
            val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
                ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
                ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)
                ?: ""
            val art = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
                ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
            val duration = (meta?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L).coerceAtLeast(0L)
            val basePos = (pbState?.position ?: 0L).coerceAtLeast(0L)
            val livePos = if (playing && pbState != null && pbState.lastPositionUpdateTime > 0L) {
                val elapsed = (SystemClock.elapsedRealtime() - pbState.lastPositionUpdateTime).coerceAtLeast(0L)
                val speed = pbState.playbackSpeed.takeIf { it > 0f } ?: 1f
                (basePos + (elapsed * speed).toLong()).let { pos ->
                    if (duration > 0L) pos.coerceAtMost(duration) else pos
                }
            } else {
                basePos
            }
            val pkg = preferred.packageName.orEmpty()
            val label = resolveAppLabel(context, pkg)

            return MediaPlaybackInfo(
                isPlaying = playing,
                title = title.trim(),
                artist = artist.trim(),
                albumArt = art,
                appPackage = pkg,
                appLabel = label,
                positionMs = livePos,
                durationMs = duration,
                hasRichSessionAccess = hasAccess,
                hasActiveSession = true
            )
        }

        val fallbackPlaying = runCatching { audioManager?.isMusicActive == true }.getOrDefault(false)
        return MediaPlaybackInfo(
            isPlaying = fallbackPlaying,
            hasRichSessionAccess = hasAccess,
            hasActiveSession = fallbackPlaying
        )
    }

    fun togglePlayPause(context: Context): Boolean {
        val controllers = getActiveMediaControllers(context)
        val controller = controllers.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers.firstOrNull()

        if (controller != null) {
            val state = controller.playbackState?.state
            val handled = runCatching {
                if (state == PlaybackState.STATE_PLAYING) {
                    controller.transportControls.pause()
                } else {
                    controller.transportControls.play()
                }
                true
            }.getOrDefault(false)
            if (handled) return true
        }
        return dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
    }

    fun skipNext(context: Context): Boolean {
        val controller = getActiveMediaControllers(context).firstOrNull()
        if (controller != null) {
            val handled = runCatching {
                controller.transportControls.skipToNext()
                true
            }.getOrDefault(false)
            if (handled) return true
        }
        return dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_NEXT)
    }

    fun skipPrevious(context: Context): Boolean {
        val controller = getActiveMediaControllers(context).firstOrNull()
        if (controller != null) {
            val handled = runCatching {
                controller.transportControls.skipToPrevious()
                true
            }.getOrDefault(false)
            if (handled) return true
        }
        return dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
    }

    fun seekTo(context: Context, positionMs: Long) {
        val controller = getActiveMediaControllers(context).firstOrNull() ?: return
        runCatching { controller.transportControls.seekTo(positionMs.coerceAtLeast(0L)) }
    }

    fun getMediaVolumePercent(context: Context): Int {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return 50
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val current = am.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(0, max)
        return ((current * 100f) / max).roundToInt().coerceIn(0, 100)
    }

    fun setMediaVolumePercent(context: Context, percent: Int) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = ((percent.coerceIn(0, 100) / 100f) * max).roundToInt().coerceIn(0, max)
        runCatching { am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0) }
    }

    private fun dispatchMediaKey(context: Context, keyCode: Int): Boolean {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        return runCatching {
            val eventTime = SystemClock.uptimeMillis()
            am.dispatchMediaKeyEvent(KeyEvent(eventTime, eventTime, KeyEvent.ACTION_DOWN, keyCode, 0))
            am.dispatchMediaKeyEvent(KeyEvent(eventTime, eventTime, KeyEvent.ACTION_UP, keyCode, 0))
            true
        }.getOrDefault(false)
    }

    private fun resolveAppLabel(context: Context, pkg: String): String {
        if (pkg.isBlank()) return ""
        return runCatching {
            val pm = context.packageManager
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getApplicationInfo(pkg, 0)
            }
            pm.getApplicationLabel(info).toString()
        }.getOrElse { pkg.substringAfterLast('.') }
    }
}

@Composable
fun rememberBluetoothAudioState(): BluetoothAudioState {
    val context = LocalContext.current
    var state by remember { mutableStateOf(MediaBluetoothHelper.readBluetoothAudioState(context)) }

    DisposableEffect(context) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val refresh = { state = MediaBluetoothHelper.readBluetoothAudioState(context) }

        val deviceCallback = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) = refresh()
            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) = refresh()
        }
        runCatching { am?.registerAudioDeviceCallback(deviceCallback, Handler(Looper.getMainLooper())) }

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) = refresh()
        }
        val filter = IntentFilter().apply {
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(BluetoothAdapter.ACTION_CONNECTION_STATE_CHANGED)
            addAction(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
        }
        runCatching {
            ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
        }

        refresh()
        onDispose {
            runCatching { am?.unregisterAudioDeviceCallback(deviceCallback) }
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    return state
}
