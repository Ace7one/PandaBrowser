package com.panda.browser.data

import android.app.ActivityManager
import android.content.ComponentCallbacks2
import android.content.Context
import android.content.res.Configuration
import coil.Coil
import java.lang.ref.WeakReference
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Silent, 100% automatic device hardware tier detection and RAM optimization manager.
 * No user-facing settings or toggles.
 *
 * Threshold: 6_200_000_000L bytes (~6.2 GB)
 * Standard Tier (<= 6.2 GB RAM):
 *  - Up to 3 live WebViews in LRU pool.
 *  - Background tab freezing via saveState(Bundle) + destroy().
 *  - offscreenPreRaster = false.
 * High-RAM Tier (> 6.2 GB RAM, 8GB/12GB+ devices):
 *  - Up to 5 live WebViews in LRU pool.
 *  - Pre-warms 1 spare hidden WebView via IdleHandler.
 *  - offscreenPreRaster = true ONLY on foreground active tab (false on background tabs).
 */
@Suppress("DEPRECATION")
object DevicePerformanceManager : ComponentCallbacks2 {

    private const val RAM_THRESHOLD_BYTES = 6_200_000_000L

    var isHighRamTier: Boolean = false
        private set

    var maxLiveWebViews: Int = 3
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
            maxLiveWebViews = if (isHighRamTier) 5 else 3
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
