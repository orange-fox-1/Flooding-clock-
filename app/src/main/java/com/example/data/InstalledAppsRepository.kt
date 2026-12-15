package com.example.data

import android.app.ActivityOptions
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.os.Build
import com.example.model.InstalledAppInfo
import com.example.model.ShortcutApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

class InstalledAppsRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager

    suspend fun getLaunchableApps(): List<InstalledAppInfo> = withContext(Dispatchers.IO) {
        val mainIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                mainIntent,
                PackageManager.ResolveInfoFlags.of(0L)
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(mainIntent, 0)
        }

        val selfPackage = context.packageName
        val seenPackages = HashSet<String>()

        resolveInfos
            .asSequence()
            .filter { info ->
                val pkg = info.activityInfo?.packageName
                !pkg.isNullOrBlank() && pkg != selfPackage && seenPackages.add(pkg)
            }
            .mapNotNull { info ->
                val activityInfo = info.activityInfo ?: return@mapNotNull null
                val label = info.loadLabel(packageManager)?.toString()?.trim()
                    ?.takeIf { it.isNotEmpty() } ?: activityInfo.packageName
                val icon = runCatching { info.loadIcon(packageManager) }.getOrNull()
                InstalledAppInfo(
                    packageName = activityInfo.packageName,
                    label = label,
                    activityName = activityInfo.name ?: "",
                    icon = icon
                )
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    fun loadAppIcon(packageName: String): Drawable? {
        return runCatching {
            packageManager.getApplicationIcon(packageName)
        }.getOrNull()
    }

    fun launchShortcut(
        shortcut: ShortcutApp,
        freeformMode: Boolean = false,
        windowSize: com.example.model.FreeformWindowSize = com.example.model.FreeformWindowSize.MEDIUM
    ): Boolean {
        val baseIntent = buildLaunchIntent(shortcut) ?: return false

        if (freeformMode) {
            val freeformLaunched = runCatching {
                val metrics = context.resources.displayMetrics
                val width = metrics.widthPixels
                val height = metrics.heightPixels
                val (wRatio, hRatio) = when (windowSize) {
                    com.example.model.FreeformWindowSize.SMALL -> 0.46f to 0.36f
                    com.example.model.FreeformWindowSize.MEDIUM -> 0.58f to 0.48f
                    com.example.model.FreeformWindowSize.LARGE -> 0.72f to 0.60f
                }
                val winW = (width * wRatio).roundToInt().coerceAtLeast(300)
                val winH = (height * hRatio).roundToInt().coerceAtLeast(360)
                val left = ((width - winW) / 2).coerceAtLeast(16)
                val top = ((height - winH) / 3).coerceAtLeast(48)
                val bounds = Rect(left, top, left + winW, top + winH)

                val options = ActivityOptions.makeBasic().apply {
                    setLaunchBounds(bounds)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        setLaunchDisplayId(android.view.Display.DEFAULT_DISPLAY)
                    }
                    // WindowConfiguration.WINDOWING_MODE_FREEFORM = 5
                    runCatching {
                        ActivityOptions::class.java
                            .getMethod("setLaunchWindowingMode", Int::class.javaPrimitiveType)
                            .invoke(this, 5)
                    }
                }

                val freeformIntent = Intent(baseIntent).apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_MULTIPLE_TASK
                    )
                }
                context.startActivity(freeformIntent, options.toBundle())
                true
            }.getOrDefault(false)

            if (freeformLaunched) return true
        }

        return runCatching {
            context.startActivity(baseIntent)
            true
        }.getOrDefault(false)
    }

    private fun buildLaunchIntent(shortcut: ShortcutApp): Intent? {
        val launchIntent = if (shortcut.activityName.isNotBlank()) {
            Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(shortcut.packageName, shortcut.activityName)
            }
        } else {
            packageManager.getLaunchIntentForPackage(shortcut.packageName)
        } ?: packageManager.getLaunchIntentForPackage(shortcut.packageName)

        return launchIntent?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        }
    }
}
