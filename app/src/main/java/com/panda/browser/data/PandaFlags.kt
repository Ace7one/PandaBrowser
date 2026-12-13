package com.panda.browser.data

import android.content.Context
import android.content.SharedPreferences

data class PandaFlag(
    val id: String,
    val key: String,
    val title: String,
    val description: String,
    val category: String,
    val options: List<String> = listOf("Default", "Enabled", "Disabled"),
    val defaultValue: String = "Default",
    val requiresRestart: Boolean = true
)

object PandaFlagsManager {
    private const val PREFS_NAME = "panda_flags_prefs"

    val allFlags = listOf(
        PandaFlag(
            id = "#force-enable-zoom",
            key = "flag_force_enable_zoom",
            title = "Force Enable Zoom",
            description = "Overrides website viewport tag meta tags to force pinch-to-zoom capability on all web pages.",
            category = "UI & UX",
            options = listOf("Default", "Enabled", "Disabled"),
            requiresRestart = false
        ),
        PandaFlag(
            id = "#force-dark-pages",
            key = "flag_force_dark_pages",
            title = "Force Dark Mode for Web Contents",
            description = "Automatically renders all web page contents using smart dark color inversion.",
            category = "UI & UX",
            options = listOf("Default", "Enabled", "Disabled"),
            requiresRestart = false
        ),
        PandaFlag(
            id = "#strip-tracking-params",
            key = "flag_strip_tracking_params",
            title = "Strip Tracking Parameters",
            description = "Strips known privacy tracking URL parameters (utm_*, gclid, fbclid, msclkid) before page load.",
            category = "Security & Privacy",
            options = listOf("Default", "Enabled", "Disabled"),
            requiresRestart = false
        ),
        PandaFlag(
            id = "#canvas-fingerprint-noise",
            key = "flag_canvas_fingerprint_noise",
            title = "Canvas Fingerprint Noise Injection",
            description = "Injects subtle, imperceptible noise into HTML5 Canvas readback methods to block device fingerprinting.",
            category = "Security & Privacy",
            options = listOf("Default", "Enabled", "Disabled"),
            requiresRestart = true
        ),
        PandaFlag(
            id = "#strict-mixed-content",
            key = "flag_strict_mixed_content",
            title = "Strict Mixed Content Blocking",
            description = "Blocks all insecure HTTP image, script, and iframe subresources when loading HTTPS pages.",
            category = "Security & Privacy",
            options = listOf("Default", "Enabled", "Disabled"),
            requiresRestart = false
        ),
        PandaFlag(
            id = "#tab-memory-saver",
            key = "flag_tab_memory_saver",
            title = "Tab Memory Saver",
            description = "Frees RAM by discarding DOM trees of inactive background tabs after 15 minutes of inactivity.",
            category = "Performance",
            options = listOf("Default", "Enabled", "Disabled"),
            requiresRestart = false
        ),
        PandaFlag(
            id = "#pull-to-refresh-mode",
            key = "flag_pull_to_refresh_mode",
            title = "Pull-to-Refresh Sensitivity Engine",
            description = "Controls gesture angle dominance and touch deadzone calibration for page reloading.",
            category = "UI & UX",
            options = listOf("Default", "Strict", "Relaxed", "Disabled"),
            requiresRestart = false
        ),
        PandaFlag(
            id = "#parallel-download-threads",
            key = "flag_parallel_download_threads",
            title = "Parallel Download Connection Threads",
            description = "Sets maximum concurrent connection threads for multi-segment file downloads.",
            category = "Performance",
            options = listOf("Default", "4 Threads", "8 Threads", "16 Threads"),
            requiresRestart = false
        ),
        PandaFlag(
            id = "#auto-pip-video",
            key = "flag_auto_pip_video",
            title = "Auto Picture-in-Picture Video",
            description = "Automatically transitions playing web HTML5 video into floating PiP mode when navigating away.",
            category = "Media",
            options = listOf("Default", "Enabled", "Disabled"),
            requiresRestart = false
        ),
        PandaFlag(
            id = "#inspector-quick-bubble",
            key = "flag_inspector_quick_bubble",
            title = "Inspector Quick Floating Bubble",
            description = "Displays a floating dev inspect bubble button over web pages when Web Inspector is active.",
            category = "Developer",
            options = listOf("Default", "Enabled", "Disabled"),
            requiresRestart = false
        )
    )

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getFlagValue(context: Context, flagKey: String, defaultValue: String = "Default"): String {
        return getPrefs(context).getString(flagKey, defaultValue) ?: defaultValue
    }

    fun setFlagValue(context: Context, flagKey: String, value: String) {
        getPrefs(context).edit().putString(flagKey, value).apply()
    }

    fun isEnabled(context: Context, flagKey: String): Boolean {
        val valStr = getFlagValue(context, flagKey)
        return valStr.equals("Enabled", ignoreCase = true) || valStr.startsWith("4") || valStr.startsWith("8") || valStr.startsWith("16")
    }

    fun resetAllFlags(context: Context) {
        getPrefs(context).edit().clear().apply()
    }

    fun getAllFlagValues(context: Context): Map<String, String> {
        val map = mutableMapOf<String, String>()
        for (flag in allFlags) {
            map[flag.key] = getFlagValue(context, flag.key, flag.defaultValue)
        }
        return map
    }

    fun restoreFlagValues(context: Context, values: Map<String, String>) {
        val editor = getPrefs(context).edit()
        for ((key, value) in values) {
            editor.putString(key, value)
        }
        editor.apply()
    }
}
