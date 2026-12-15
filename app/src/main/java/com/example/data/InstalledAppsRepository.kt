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

    fun launchPackageFreeform(
        packageName: String,
        activityName: String = "",
        windowSize: com.example.model.FreeformWindowSize = com.example.model.FreeformWindowSize.MEDIUM
    ): Boolean {
        return launchShortcut(
            shortcut = ShortcutApp(packageName = packageName, label = packageName, activityName = activityName),
            freeformMode = true,
            windowSize = windowSize
        )
    }

    fun launchShortcut(
        shortcut: ShortcutApp,
        freeformMode: Boolean = false,
        windowSize: com.example.model.FreeformWindowSize = com.example.model.FreeformWindowSize.MEDIUM
    ): Boolean {
        val baseIntent = buildLaunchIntent(shortcut) ?: return false

        if (freeformMode) {
            val metrics = context.resources.displayMetrics
            val width = metrics.widthPixels
            val height = metrics.heightPixels
            val (wRatio, hRatio) = when (windowSize) {
                com.example.model.FreeformWindowSize.SMALL -> 0.50f to 0.44f
                com.example.model.FreeformWindowSize.MEDIUM -> 0.64f to 0.56f
                com.example.model.FreeformWindowSize.LARGE -> 0.78f to 0.68f
            }
            val winW = (width * wRatio).roundToInt().coerceAtLeast(320)
            val winH = (height * hRatio).roundToInt().coerceAtLeast(420)
            val left = ((width - winW) / 2).coerceAtLeast(16)
            val top = ((height - winH) / 4).coerceAtLeast(64)
            val bounds = Rect(left, top, left + winW, top + winH)

            // 1) Try Xiaomi HyperOS / MIUI native freeform ActivityOptions first
            val miuiLaunched = runCatching {
                val miuiOptions = buildMiuiFreeformOptions(shortcut.packageName, bounds)
                    ?: return@runCatching false
                val miuiIntent = Intent(baseIntent).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
                }
                context.startActivity(miuiIntent, miuiOptions.toBundle())
                true
            }.getOrDefault(false)
            if (miuiLaunched) return true

            // 2) Standard Android / Samsung / AOSP Freeform Window (WINDOWING_MODE_FREEFORM = 5)
            val aospLaunched = runCatching {
                val options = ActivityOptions.makeBasic().apply {
                    setLaunchBounds(bounds)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        setLaunchDisplayId(android.view.Display.DEFAULT_DISPLAY)
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        @Suppress("DEPRECATION")
                        setPendingIntentBackgroundActivityStartMode(
                            ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
                        )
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

            if (aospLaunched) return true
        }

        return runCatching {
            context.startActivity(baseIntent)
            true
        }.getOrDefault(false)
    }

    private fun buildMiuiFreeformOptions(packageName: String, bounds: Rect): ActivityOptions? {
        return runCatching {
            val cls = Class.forName("android.util.MiuiMultiWindowUtils")
            val opt = runCatching {
                cls.getMethod(
                    "getActivityOptions",
                    Context::class.java,
                    String::class.java,
                    Boolean::class.javaPrimitiveType,
                    Boolean::class.javaPrimitiveType
                ).invoke(null, context, packageName, true, false) as? ActivityOptions
            }.getOrNull() ?: runCatching {
                cls.getMethod(
                    "getActivityOptions",
                    Context::class.java,
                    String::class.java,
                    Boolean::class.javaPrimitiveType
                ).invoke(null, context, packageName, true) as? ActivityOptions
            }.getOrNull() ?: runCatching {
                cls.getMethod(
                    "getActivityOptions",
                    Context::class.java,
                    String::class.java
                ).invoke(null, context, packageName) as? ActivityOptions
            }.getOrNull()

            opt?.apply {
                setLaunchBounds(bounds)
                runCatching {
                    ActivityOptions::class.java
                        .getMethod("setLaunchWindowingMode", Int::class.javaPrimitiveType)
                        .invoke(this, 5)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    @Suppress("DEPRECATION")
                    setPendingIntentBackgroundActivityStartMode(
                        ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
                    )
                }
            }
        }.getOrNull()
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
