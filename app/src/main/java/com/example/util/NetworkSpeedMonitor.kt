package com.example.util

import android.net.TrafficStats
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun rememberLiveNetSpeed(enabled: Boolean = true): String {
    var bytesPerSec by remember { mutableLongStateOf(0L) }

    LaunchedEffect(enabled) {
        if (!enabled) {
            bytesPerSec = 0L
            return@LaunchedEffect
        }
        var lastTotal = safeTotalBytes()
        var lastTimeMs = System.currentTimeMillis()
        while (true) {
            delay(1_000L)
            val nowTotal = safeTotalBytes()
            val nowMs = System.currentTimeMillis()
            val dtMs = (nowMs - lastTimeMs).coerceAtLeast(1L)
            if (lastTotal >= 0L && nowTotal >= lastTotal) {
                bytesPerSec = ((nowTotal - lastTotal) * 1000L) / dtMs
            } else {
                bytesPerSec = 0L
            }
            lastTotal = nowTotal
            lastTimeMs = nowMs
        }
    }

    return formatNetSpeed(bytesPerSec)
}

private fun safeTotalBytes(): Long {
    val rx = TrafficStats.getTotalRxBytes()
    val tx = TrafficStats.getTotalTxBytes()
    if (rx == TrafficStats.UNSUPPORTED.toLong() || tx == TrafficStats.UNSUPPORTED.toLong()) {
        return -1L
    }
    return (rx.coerceAtLeast(0L)) + (tx.coerceAtLeast(0L))
}

fun formatNetSpeed(bytesPerSec: Long): String {
    val safe = bytesPerSec.coerceAtLeast(0L)
    return when {
        safe < 1024L -> "${safe}B/s"
        safe < 1024L * 1024L -> String.format(Locale.US, "%.1fK/s", safe / 1024.0)
        else -> String.format(Locale.US, "%.1fM/s", safe / (1024.0 * 1024.0))
    }
}
