package com.example.service

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.example.MainActivity
import com.example.R
import com.example.data.SettingsRepository
import com.example.util.PermissionUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FloatingClockTileService : TileService() {

    private val tileScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onStartListening() {
        super.onStartListening()
        updateTileState()
    }

    override fun onClick() {
        super.onClick()
        val repository = SettingsRepository.getInstance(applicationContext)
        val currentlyRunning = OverlayStateHolder.isServiceRunning.value

        if (currentlyRunning) {
            tileScope.launch {
                repository.setClockEnabled(false)
                FloatingClockService.stop(applicationContext)
                updateTileState(forceRunning = false)
            }
        } else if (PermissionUtils.canDrawOverlays(applicationContext)) {
            tileScope.launch {
                repository.setClockEnabled(true)
                runCatching {
                    FloatingClockService.start(applicationContext)
                    updateTileState(forceRunning = true)
                }.onFailure {
                    openMainApp()
                }
            }
        } else {
            openMainApp()
        }
    }

    override fun onDestroy() {
        tileScope.cancel()
        super.onDestroy()
    }

    private fun updateTileState(forceRunning: Boolean? = null) {
        val tile = qsTile ?: return
        val active = forceRunning ?: OverlayStateHolder.isServiceRunning.value
        tile.state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = getString(R.string.app_name)
        tile.icon = Icon.createWithResource(this, R.drawable.ic_clock_notif)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = getString(
                if (active) R.string.qs_tile_active else R.string.qs_tile_inactive
            )
        }
        tile.updateTile()
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    private fun openMainApp() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pendingIntent = PendingIntent.getActivity(
                this,
                301,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            startActivityAndCollapse(pendingIntent)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }
}

class LockClockTileService : TileService() {

    private val tileScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onStartListening() {
        super.onStartListening()
        tileScope.launch {
            val settings = SettingsRepository.getInstance(applicationContext).settingsFlow.first()
            updateTile(settings.isPositionLocked)
        }
    }

    override fun onClick() {
        super.onClick()
        tileScope.launch {
            val repo = SettingsRepository.getInstance(applicationContext)
            val current = repo.settingsFlow.first()
            val nextLocked = !current.isPositionLocked
            repo.setPositionLocked(nextLocked)
            updateTile(nextLocked)
        }
    }

    override fun onDestroy() {
        tileScope.cancel()
        super.onDestroy()
    }

    private fun updateTile(locked: Boolean) {
        val tile = qsTile ?: return
        tile.state = if (locked) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = getString(R.string.qs_tile_lock_label)
        tile.icon = Icon.createWithResource(
            this,
            if (locked) R.drawable.ic_lock_tile else R.drawable.ic_lock_open_tile
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = getString(
                if (locked) R.string.qs_tile_locked else R.string.qs_tile_unlocked
            )
        }
        tile.updateTile()
    }
}
