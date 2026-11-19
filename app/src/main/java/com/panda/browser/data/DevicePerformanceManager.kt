package com.panda.browser.data

import android.app.ActivityManager
import android.content.ComponentCallbacks2
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.view.WindowManager
import coil.Coil
import java.lang.ref.WeakReference
import java.util.concurrent.atomic.AtomicBoolean

enum class AnimationPreset(val id: String, val title: String, val description: String) {
    OFF("OFF", "Animations Off", "Minimal resource consumption for ultra-budget hardware"),
    SMOOTH_STANDARD("SMOOTH_STANDARD", "Smooth 60-90Hz", "Fluid standard animations for balanced 60-90Hz displays"),
    ULTRA_SMOOTH("ULTRA_SMOOTH", "Ultra Smooth 120Hz+", "High-refresh physics curves for flagship 120Hz/144Hz displays")
}

/**
 * Silent, 100% automatic device hardware tier detection and RAM optimization manager.
 * No user-facing settings or toggles.
 *
 * Threshold: 4_200_000_000L bytes (~4.2 GB)
 * Budget Tier (<= 4 GB RAM):
 *  - Aggressively preserves fluidity by keeping up to 2 live WebViews in LRU pool.
 *  - Background tab freezing via saveState(Bundle) + destroy() to prevent LMK pressure.
 *  - offscreenPreRaster = false.
 * Mid-range / High-RAM Tier (> 4 GB RAM, e.g. 6GB, 8GB, 12GB+ devices):
 *  - Keeps up to 5 live WebViews in LRU pool for instant 0ms tab switching.
 *  - Pre-warms 1 spare hidden WebView via IdleHandler.
 *  - offscreenPreRaster = true ONLY on foreground active tab (false on background tabs).
 *  - Inactive tabs in pool suspended via onPause() so foreground tab retains 100% CPU.
 */
@Suppress("DEPRECATION")
object DevicePerformanceManager : ComponentCallbacks2 {

    private const val RAM_THRESHOLD_BYTES = 4_200_000_000L

    var isHighRamTier: Boolean = false
        private set

    var maxLiveWebViews: Int = 5
        private set

    private val initialized = AtomicBoolean(false)
    private var appContext: Context? = null
    private var tabManagerRef: WeakReference<TabManager>? = null

    fun initialize(context: Context, tabManager: TabManager) {
        tabManagerRef = WeakReference(tabManager)
        if (initialized.compareAndSet(false, true)) {
            val app = context.applicationContext
            appContext = app
            app.registerComponentCallbacks(this)

            val activityManager = app.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val memInfo = ActivityManager.MemoryInfo()
            activityManager?.getMemoryInfo(memInfo)

            val totalMem = memInfo.totalMem
            isHighRamTier = totalMem > RAM_THRESHOLD_BYTES
            maxLiveWebViews = if (isHighRamTier) 5 else 2
        }
    }

    fun detectDeviceAnimationPreset(context: Context): AnimationPreset {
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        val refreshRate = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                context.display?.refreshRate ?: 60f
            } catch (_: Throwable) {
                60f
            }
        } else {
            @Suppress("DEPRECATION")
            windowManager?.defaultDisplay?.refreshRate ?: 60f
        }

        val actMan = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        actMan?.getMemoryInfo(memInfo)
        val totalRamGb = memInfo.totalMem / (1024.0 * 1024.0 * 1024.0)

        return when {
            totalRamGb < 3.2 -> AnimationPreset.OFF
            refreshRate > 95f || totalRamGb >= 6.0 -> AnimationPreset.ULTRA_SMOOTH
            else -> AnimationPreset.SMOOTH_STANDARD
        }
    }

    override fun onTrimMemory(level: Int) {
        if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
            // Silently freeze background pooled WebViews down to the active tab to free native RAM
            tabManagerRef?.get()?.trimBackgroundWebViewsToActive()

            // Clear Coil image memory cache
            appContext?.let { ctx ->
                try {
                    Coil.imageLoader(ctx).memoryCache?.clear()
                } catch (_: Exception) {}
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {}

    @Deprecated("Deprecated in Java", ReplaceWith("onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_COMPLETE)"))
    override fun onLowMemory() {
        onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_COMPLETE)
    }
}
