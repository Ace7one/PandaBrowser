package com.panda.browser.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.panda.browser.util.HapticsManager
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.UUID

/**
 * Three-tier tracking prevention levels.
 */
enum class TrackingPreventionLevel(val label: String, val description: String) {
    BASIC("Basic", "Blocks cryptominers and fingerprinters. Minimal website impact."),
    BALANCED("Balanced", "Blocks third-party trackers, tracking ads, and telemetry. Recommended for privacy and compatibility (Default)."),
    STRICT("Strict", "Blocks virtually all third-party tracking scripts, social trackers, and ads across all sites.")
}

/**
 * Cookie handling policies for privacy and tracking protection.
 */
enum class CookiePolicy(val label: String, val description: String) {
    ESSENTIAL_ONLY("Essential Only", "Accepts first-party session and authentication cookies; rejects non-essential third-party tracking cookies."),
    BLOCK_ALL("Reject All", "Blocks all first-party and third-party cookies across all websites."),
    ALLOW_ALL("Allow All", "Accepts all cookies including first-party and third-party cookies.")
}

/**
 * High refresh rate & display animation profiles.
 */
enum class AnimationSpeed(val label: String, val description: String) {
    OFF("Off", "Disables UI animations for maximum instant performance on low-end devices."),
    SMOOTH("Smooth", "Fluid spring transitions balanced for 60Hz displays (Default)."),
    HYPER_SMOOTH("Hyper Smooth", "Ultra-fluid spring physics tuned for 90Hz, 120Hz, and 144Hz high refresh rate displays.")
}

/**
 * Observable settings holder for search engine configuration, home button destination,
 * theme appearance (Dark/AMOLED/Accent Colors), display notch and status bar adaptation,
 * haptics intensity, parallel downloading, and customizable toolbar layout.
 */
class BrowserSettings {

    val searchEngines = mutableStateListOf<SearchEngine>().apply {
        addAll(SearchEngine.defaultList)
    }

    var selectedSearchEngine by mutableStateOf(SearchEngine.DuckDuckGo)

    var isDesktopSite by mutableStateOf(false)

    // Theme & Appearance: "SYSTEM", "LIGHT", "DARK"
    var themeMode by mutableStateOf("SYSTEM")
    var isAmoledBlack by mutableStateOf(false)

    // Color Palette: "MATERIAL_3" (Material You) or "CUSTOM_ACCENT"
    var colorStyle by mutableStateOf("MATERIAL_3")
    var customAccentColorR by mutableIntStateOf(103)
    var customAccentColorG by mutableIntStateOf(80)
    var customAccentColorB by mutableIntStateOf(164)
    var customHexInput by mutableStateOf("6750A4")

    fun getCustomAccentColor(): Color {
        return Color(customAccentColorR, customAccentColorG, customAccentColorB)
    }

    fun applyHexColor(hex: String): Boolean {
        val clean = hex.trim().removePrefix("#").removePrefix("0x")
        if (clean.length == 6) {
            val r = clean.substring(0, 2).toIntOrNull(16) ?: return false
            val g = clean.substring(2, 4).toIntOrNull(16) ?: return false
            val b = clean.substring(4, 6).toIntOrNull(16) ?: return false
            customAccentColorR = r
            customAccentColorG = g
            customAccentColorB = b
            customHexInput = clean.uppercase()
            return true
        }
        return false
    }

    // Haptic feedback intensity: OFF, SOFT, MODERATE, HARD
    var hapticIntensity by mutableStateOf(HapticsManager.Intensity.MODERATE)

    // Animation Profile: OFF, SMOOTH, HYPER_SMOOTH
    var animationSpeed by mutableStateOf(AnimationSpeed.SMOOTH)

    // Tab Management Settings
    var swipeToCloseTabs by mutableStateOf(true)
    var closeAllTabsAction by mutableStateOf("NEW_TAB") // "NEW_TAB" or "EXIT_BROWSER"
    var autoFreezeBackgroundTabs by mutableStateOf(true)
    var tabDoubleTapToNewTab by mutableStateOf(true)
    var tabSwipeToSwitchTabs by mutableStateOf(true)

    // Startup Behavior: "REMEMBER_LAST_TABS" (Default) vs "OPEN_NEW_TAB"
    var startupBehavior by mutableStateOf("REMEMBER_LAST_TABS") // "REMEMBER_LAST_TABS" or "OPEN_NEW_TAB"
    var newTabStartupInstance by mutableStateOf("KEEP_EXISTING_TABS") // "KEEP_EXISTING_TABS" (Default) or "FRESH_INSTANCE"

    // History Retention Setting: "KEEP_HISTORY" (Default) vs "NEVER_KEEP_HISTORY"
    var keepBrowsingHistory by mutableStateOf(true)

    // Privacy & Security: Tracking Prevention level (BASIC, BALANCED [default], STRICT)
    var trackingPreventionLevel by mutableStateOf(TrackingPreventionLevel.BALANCED)

    // Privacy & Security: Do Not Track (DNT) header & Sec-GPC (ON by default)
    var sendDoNotTrack by mutableStateOf(true)

    // Privacy & Security: Cookie rejection policy (default: ESSENTIAL_ONLY)
    var cookiePolicy by mutableStateOf(CookiePolicy.ESSENTIAL_ONLY)

    // Privacy & Security: Site Settings permissions & capabilities
    val siteSettings = SiteSettings()

    // Operational Downloads & Network Settings
    val downloadSettings = DownloadSettings()

    // Parallel Downloading (multi-threaded chunked downloads)
    var isParallelDownloadingEnabled: Boolean
        get() = downloadSettings.parallelDownloading
        set(value) { downloadSettings.parallelDownloading = value }

    // Notch / Punchhole area utilization (off by default)
    var useNotchArea by mutableStateOf(false)

    // Hide status bar in webpage for seamless full immersion
    var hideStatusBarInWebpage by mutableStateOf(false)

    // Browser Language Settings (System default by default, English preinstalled)
    var selectedLanguageCode by mutableStateOf("SYSTEM")
    val downloadedLanguageCodes = mutableStateListOf<String>("SYSTEM", "en")

    fun isLanguageDownloaded(code: String): Boolean {
        return downloadedLanguageCodes.contains(code)
    }

    fun markLanguageDownloaded(code: String) {
        if (!downloadedLanguageCodes.contains(code)) {
            downloadedLanguageCodes.add(code)
        }
    }

    fun getSelectedLanguage(): BrowserLanguage {
        return BrowserLanguage.supportedLanguages.find { it.code == selectedLanguageCode }
            ?: BrowserLanguage.SystemDefault
    }

    fun getLanguageCode(): String {
        return if (selectedLanguageCode == "SYSTEM") {
            Locale.getDefault().language.ifBlank { "en" }
        } else {
            selectedLanguageCode
        }
    }

    fun getAcceptLanguageHeader(): String {
        return when (selectedLanguageCode) {
            "SYSTEM" -> {
                val locale = Locale.getDefault()
                val lang = locale.language.ifBlank { "en" }
                val tag = locale.toLanguageTag().ifBlank { "en-US" }
                if (lang.equals("en", ignoreCase = true)) {
                    "en-US,en;q=0.9"
                } else {
                    "$tag,$lang;q=0.9,en-US;q=0.8,en;q=0.7"
                }
            }
            "en" -> "en-US,en;q=0.9"
            else -> {
                val lang = selectedLanguageCode
                "$lang-$lang,$lang;q=0.9,en-US;q=0.8,en;q=0.7"
            }
        }
    }

    // Panda Home Screen (New Tab) Settings
    val pandaHomeSettings = PandaHomeSettings()

    // Home URL configuration: "PANDA_HOME", "SEARCH_ENGINE", or "CUSTOM"
    var homeUrlType by mutableStateOf("PANDA_HOME")
    var customHomeUrl by mutableStateOf("https://duckduckgo.com")

    fun getEffectiveHomeUrl(): String {
        return when (homeUrlType) {
            "PANDA_HOME" -> "panda://home"
            "CUSTOM" -> {
                val trimmed = customHomeUrl.trim()
                if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                    trimmed
                } else if (trimmed.isNotBlank()) {
                    "https://$trimmed"
                } else {
                    selectedSearchEngine.buildSearchUrl("")
                }
            }
            else -> selectedSearchEngine.buildSearchUrl("")
        }
    }

    // Toolbar Placement: BOTTOM (Default, thumb-friendly) vs TOP (Classic, avoids blocking bottom site modals)
    var toolbarPosition by mutableStateOf(ToolbarPosition.BOTTOM)

    // Hardware Display & Animation Preset
    var animationPreset by mutableStateOf(AnimationPreset.ULTRA_SMOOTH)

    // Developer Tools & Web Inspector
    var isWebInspectorEnabled by mutableStateOf(false)
    var isUsbDebuggingEnabled by mutableStateOf(false)

    // Media & Content Enhancer (YouTube SponsorBlock, RYD, Resolution & Background Play)
    var isDrmProtectedContentEnabled by mutableStateOf(true)
    var isBackgroundPlayEnabled by mutableStateOf(false)
    var isSponsorBlockEnabled by mutableStateOf(true)
    var isReturnYouTubeDislikeEnabled by mutableStateOf(true)
    var isYouTubeEnhancerEnabled by mutableStateOf(true)
    var youtubeWifiResolution by mutableStateOf("Auto")
    var youtubeCellularResolution by mutableStateOf("480p")
    var isTwitchEnhancerEnabled by mutableStateOf(true)

    // SponsorBlock Customizations
    var sponsorBlockShowMarkers by mutableStateOf(true)
    var sponsorBlockShowNotice by mutableStateOf(true)
    var sponsorBlockSkipSponsors by mutableStateOf(true)
    var sponsorBlockSkipIntros by mutableStateOf(true)
    var sponsorBlockSkipOutros by mutableStateOf(true)
    var sponsorBlockSkipSelfPromo by mutableStateOf(true)

    // YouTube Enhancer Customizations
    var youtubeEnhancerCinemaMode by mutableStateOf(false)
    var youtubeEnhancerBlockAnnotations by mutableStateOf(true)
    var youtubeEnhancerAutoExpandDesc by mutableStateOf(false)

    // Dynamic toolbar actions
    val toolbarActions = mutableStateListOf<ToolbarAction>().apply {
        addAll(ToolbarAction.defaultActions)
    }

    fun isToolbarActionEnabled(action: ToolbarAction): Boolean {
        return toolbarActions.contains(action)
    }

    fun toggleToolbarAction(action: ToolbarAction) {
        if (toolbarActions.contains(action)) {
            // Keep at least one action
            if (toolbarActions.size > 1) {
                toolbarActions.remove(action)
            }
        } else {
            toolbarActions.add(action)
        }
    }

    fun moveToolbarAction(fromIndex: Int, toIndex: Int) {
        if (fromIndex in toolbarActions.indices && toIndex in toolbarActions.indices && fromIndex != toIndex) {
            val item = toolbarActions.removeAt(fromIndex)
            toolbarActions.add(toIndex, item)
        }
    }

    fun addSearchEngine(name: String, queryUrl: String): Boolean {
        val trimmedName = name.trim()
        val trimmedUrl = queryUrl.trim()
        if (trimmedName.isEmpty() || trimmedUrl.isEmpty()) return false

        val formattedUrl = if (trimmedUrl.startsWith("http://") || trimmedUrl.startsWith("https://")) {
            trimmedUrl
        } else {
            "https://$trimmedUrl"
        }

        val engine = SearchEngine(
            id = UUID.randomUUID().toString(),
            name = trimmedName,
            queryUrlTemplate = formattedUrl,
            isCustom = true
        )
        searchEngines.add(engine)
        return true
    }

    fun updateSearchEngine(id: String, newName: String, newUrl: String): Boolean {
        val trimmedName = newName.trim()
        val trimmedUrl = newUrl.trim()
        if (trimmedName.isEmpty() || trimmedUrl.isEmpty()) return false

        val formattedUrl = if (trimmedUrl.startsWith("http://") || trimmedUrl.startsWith("https://")) {
            trimmedUrl
        } else {
            "https://$trimmedUrl"
        }

        val index = searchEngines.indexOfFirst { it.id == id }
        if (index != -1) {
            val existing = searchEngines[index]
            val updated = existing.copy(name = trimmedName, queryUrlTemplate = formattedUrl)
            searchEngines[index] = updated
            if (selectedSearchEngine.id == id) {
                selectedSearchEngine = updated
            }
            return true
        }
        return false
    }

    fun removeSearchEngine(id: String) {
        if (searchEngines.size <= 1) return // Keep at least one search engine
        val index = searchEngines.indexOfFirst { it.id == id }
        if (index != -1) {
            val removed = searchEngines.removeAt(index)
            if (selectedSearchEngine.id == removed.id) {
                selectedSearchEngine = searchEngines.first()
            }
        }
    }

    /**
     * Loads all persistent browser configuration from SharedPreferences.
     */
    fun loadFromPreferences(context: Context) {
        val prefs = context.getSharedPreferences("panda_browser_settings", Context.MODE_PRIVATE)

        // All search engines persistence (default + custom)
        val allEnginesJson = prefs.getString("all_search_engines", null)
        if (!allEnginesJson.isNullOrBlank()) {
            try {
                val array = JSONArray(allEnginesJson)
                if (array.length() > 0) {
                    searchEngines.clear()
                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)
                        val id = obj.getString("id")
                        if (id == "ecosia") continue // Ecosia removed in v1.0.3
                        searchEngines.add(
                            SearchEngine(
                                id = id,
                                name = obj.getString("name"),
                                queryUrlTemplate = obj.getString("url"),
                                isCustom = obj.optBoolean("is_custom", false)
                            )
                        )
                    }
                }
            } catch (_: Exception) {}
        } else {
            // First run: populate standard defaults
            searchEngines.clear()
            searchEngines.addAll(SearchEngine.defaultList)
        }

        // Selected search engine
        val savedEngineId = prefs.getString("selected_search_engine_id", null)
        if (savedEngineId != null && savedEngineId != "ecosia") {
            val engine = searchEngines.find { it.id == savedEngineId }
            if (engine != null) selectedSearchEngine = engine
        } else {
            selectedSearchEngine = searchEngines.firstOrNull() ?: SearchEngine.DuckDuckGo
        }

        // Theme & Appearance
        themeMode = prefs.getString("theme_mode", themeMode) ?: themeMode
        isAmoledBlack = prefs.getBoolean("is_amoled_black", isAmoledBlack)
        colorStyle = prefs.getString("color_style", colorStyle) ?: colorStyle
        customAccentColorR = prefs.getInt("custom_accent_color_r", customAccentColorR)
        customAccentColorG = prefs.getInt("custom_accent_color_g", customAccentColorG)
        customAccentColorB = prefs.getInt("custom_accent_color_b", customAccentColorB)
        customHexInput = prefs.getString("custom_hex_input", customHexInput) ?: customHexInput

        // Haptics & Animation
        val hapticName = prefs.getString("haptic_intensity", null)
        if (hapticName != null) {
            try { hapticIntensity = HapticsManager.Intensity.valueOf(hapticName) } catch (_: Exception) {}
        }
        val animSpeedName = prefs.getString("animation_speed", null)
        if (animSpeedName != null) {
            try { animationSpeed = AnimationSpeed.valueOf(animSpeedName) } catch (_: Exception) {}
        }

        // Tab Management Settings
        swipeToCloseTabs = prefs.getBoolean("swipe_to_close_tabs", swipeToCloseTabs)
        closeAllTabsAction = prefs.getString("close_all_tabs_action", closeAllTabsAction) ?: closeAllTabsAction
        autoFreezeBackgroundTabs = prefs.getBoolean("auto_freeze_background_tabs", autoFreezeBackgroundTabs)
        tabDoubleTapToNewTab = prefs.getBoolean("tab_double_tap_to_new_tab", tabDoubleTapToNewTab)
        tabSwipeToSwitchTabs = prefs.getBoolean("tab_swipe_to_switch_tabs", tabSwipeToSwitchTabs)
        startupBehavior = prefs.getString("startup_behavior", startupBehavior) ?: startupBehavior
        newTabStartupInstance = prefs.getString("new_tab_startup_instance", newTabStartupInstance) ?: newTabStartupInstance
        keepBrowsingHistory = prefs.getBoolean("keep_browsing_history", keepBrowsingHistory)

        // Privacy & Security
        val trackingName = prefs.getString("tracking_prevention_level", null)
        if (trackingName != null) {
            try { trackingPreventionLevel = TrackingPreventionLevel.valueOf(trackingName) } catch (_: Exception) {}
        }
        sendDoNotTrack = prefs.getBoolean("send_do_not_track", sendDoNotTrack)
        val cookiePolicyName = prefs.getString("cookie_policy", null)
        if (cookiePolicyName != null) {
            try { cookiePolicy = CookiePolicy.valueOf(cookiePolicyName) } catch (_: Exception) {}
        }

        // Site Settings
        siteSettings.popupsAndRedirects = prefs.getBoolean("site_popups_redirects", siteSettings.popupsAndRedirects)
        siteSettings.motionSensors = prefs.getBoolean("site_motion_sensors", siteSettings.motionSensors)
        siteSettings.backgroundMediaPlay = prefs.getBoolean("site_background_media_play", siteSettings.backgroundMediaPlay)
        siteSettings.allowSiteDataOnDevice = prefs.getBoolean("site_allow_data_on_device", siteSettings.allowSiteDataOnDevice)
        siteSettings.javascriptAllowed = prefs.getBoolean("site_javascript_allowed", siteSettings.javascriptAllowed)
        siteSettings.autoRevokeUnused = prefs.getBoolean("site_auto_revoke_unused", siteSettings.autoRevokeUnused)

        fun loadPerm(key: String, default: SitePermissionState): SitePermissionState {
            val name = prefs.getString(key, null) ?: return default
            return try { SitePermissionState.valueOf(name) } catch (_: Exception) { default }
        }
        siteSettings.location = loadPerm("site_location", siteSettings.location)
        siteSettings.camera = loadPerm("site_camera", siteSettings.camera)
        siteSettings.microphone = loadPerm("site_microphone", siteSettings.microphone)
        siteSettings.notifications = loadPerm("site_notifications", siteSettings.notifications)
        siteSettings.nfc = loadPerm("site_nfc", siteSettings.nfc)
        siteSettings.usb = loadPerm("site_usb", siteSettings.usb)
        siteSettings.serialPort = loadPerm("site_serial_port", siteSettings.serialPort)
        siteSettings.fileEditing = loadPerm("site_file_editing", siteSettings.fileEditing)
        siteSettings.clipboard = loadPerm("site_clipboard", siteSettings.clipboard)
        siteSettings.virtualReality = loadPerm("site_virtual_reality", siteSettings.virtualReality)
        siteSettings.augmentedReality = loadPerm("site_augmented_reality", siteSettings.augmentedReality)
        siteSettings.protectedContent = loadPerm("site_protected_content", siteSettings.protectedContent)
        siteSettings.appsOnDevice = loadPerm("site_apps_on_device", siteSettings.appsOnDevice)

        // Site Data Exceptions
        val exceptionsJson = prefs.getString("site_data_exceptions", null)
        if (!exceptionsJson.isNullOrBlank()) {
            try {
                val array = JSONArray(exceptionsJson)
                siteSettings.siteDataExceptions.clear()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    siteSettings.siteDataExceptions.add(SiteDataException(obj.getString("domain"), obj.getBoolean("allowed")))
                }
            } catch (_: Exception) {}
        }

        // Download Settings
        downloadSettings.downloadLocation = prefs.getString("download_location", downloadSettings.downloadLocation) ?: downloadSettings.downloadLocation
        downloadSettings.customDownloadPath = prefs.getString("download_custom_path", downloadSettings.customDownloadPath) ?: downloadSettings.customDownloadPath
        downloadSettings.askWhereToSaveFiles = prefs.getBoolean("download_ask_where_to_save", downloadSettings.askWhereToSaveFiles)
        downloadSettings.autoOpenFiles = prefs.getBoolean("download_auto_open_files", downloadSettings.autoOpenFiles)
        downloadSettings.showProgressNotification = prefs.getBoolean("download_show_progress_notification", downloadSettings.showProgressNotification)
        downloadSettings.parallelDownloading = prefs.getBoolean("download_parallel_downloading", downloadSettings.parallelDownloading)

        // Display
        useNotchArea = prefs.getBoolean("use_notch_area", useNotchArea)
        hideStatusBarInWebpage = prefs.getBoolean("hide_status_bar_in_webpage", hideStatusBarInWebpage)

        // Language
        selectedLanguageCode = prefs.getString("selected_language_code", selectedLanguageCode) ?: selectedLanguageCode
        val langCodesSet = prefs.getStringSet("downloaded_languages", null)
        if (langCodesSet != null) {
            downloadedLanguageCodes.clear()
            downloadedLanguageCodes.addAll(langCodesSet)
        }

        // Home destination
        homeUrlType = prefs.getString("home_url_type", homeUrlType) ?: homeUrlType
        customHomeUrl = prefs.getString("custom_home_url", customHomeUrl) ?: customHomeUrl

        // Toolbar position
        val savedPos = prefs.getString("toolbar_position", ToolbarPosition.BOTTOM.id)
        toolbarPosition = ToolbarPosition.entries.find { it.id == savedPos } ?: ToolbarPosition.BOTTOM

        // Animation Preset
        val savedAnimPreset = prefs.getString("animation_preset", null)
        if (savedAnimPreset != null) {
            animationPreset = AnimationPreset.entries.find { it.id == savedAnimPreset } ?: AnimationPreset.ULTRA_SMOOTH
        }

        // Developer tools
        isWebInspectorEnabled = prefs.getBoolean("dev_web_inspector_enabled", false)
        isUsbDebuggingEnabled = prefs.getBoolean("dev_usb_debugging_enabled", false)

        // Media & Content Enhancer
        isDrmProtectedContentEnabled = prefs.getBoolean("media_drm_enabled", isDrmProtectedContentEnabled)
        isBackgroundPlayEnabled = prefs.getBoolean("media_background_play", isBackgroundPlayEnabled)
        isSponsorBlockEnabled = prefs.getBoolean("media_sponsor_block", isSponsorBlockEnabled)
        isReturnYouTubeDislikeEnabled = prefs.getBoolean("media_ryd_enabled", isReturnYouTubeDislikeEnabled)
        isYouTubeEnhancerEnabled = prefs.getBoolean("media_youtube_enhancer", isYouTubeEnhancerEnabled)
        youtubeWifiResolution = prefs.getString("media_yt_wifi_res", youtubeWifiResolution) ?: youtubeWifiResolution
        youtubeCellularResolution = prefs.getString("media_yt_cellular_res", youtubeCellularResolution) ?: youtubeCellularResolution
        isTwitchEnhancerEnabled = prefs.getBoolean("media_twitch_enhancer", isTwitchEnhancerEnabled)
        sponsorBlockShowMarkers = prefs.getBoolean("media_sb_show_markers", sponsorBlockShowMarkers)
        sponsorBlockShowNotice = prefs.getBoolean("media_sb_show_notice", sponsorBlockShowNotice)
        sponsorBlockSkipSponsors = prefs.getBoolean("media_sb_skip_sponsors", sponsorBlockSkipSponsors)
        sponsorBlockSkipIntros = prefs.getBoolean("media_sb_skip_intros", sponsorBlockSkipIntros)
        sponsorBlockSkipOutros = prefs.getBoolean("media_sb_skip_outros", sponsorBlockSkipOutros)
        sponsorBlockSkipSelfPromo = prefs.getBoolean("media_sb_skip_selfpromo", sponsorBlockSkipSelfPromo)
        youtubeEnhancerCinemaMode = prefs.getBoolean("media_yt_cinema_mode", youtubeEnhancerCinemaMode)
        youtubeEnhancerBlockAnnotations = prefs.getBoolean("media_yt_block_annotations", youtubeEnhancerBlockAnnotations)
        youtubeEnhancerAutoExpandDesc = prefs.getBoolean("media_yt_auto_expand_desc", youtubeEnhancerAutoExpandDesc)

        // Toolbar actions
        val savedActions = prefs.getString("toolbar_actions_csv", null)
        if (savedActions != null) {
            val actionIds = savedActions.split(",").filter { it.isNotBlank() }
            val loaded = actionIds.mapNotNull { id -> ToolbarAction.entries.find { it.id == id } }
            if (loaded.isNotEmpty()) {
                toolbarActions.clear()
                toolbarActions.addAll(loaded)
            }
        }

        // Panda Home Settings
        pandaHomeSettings.showClockAndDate = prefs.getBoolean("home_show_clock_date", pandaHomeSettings.showClockAndDate)
        pandaHomeSettings.showWeather = prefs.getBoolean("home_show_weather", pandaHomeSettings.showWeather)
        pandaHomeSettings.showQuotes = prefs.getBoolean("home_show_quotes", pandaHomeSettings.showQuotes)
        pandaHomeSettings.showBackgroundWallpaper = prefs.getBoolean("home_show_bg_wallpaper", pandaHomeSettings.showBackgroundWallpaper)
        pandaHomeSettings.use12HourClock = prefs.getBoolean("home_use_12h_clock", pandaHomeSettings.use12HourClock)
        pandaHomeSettings.updateFrequency = prefs.getString("home_update_frequency", pandaHomeSettings.updateFrequency) ?: pandaHomeSettings.updateFrequency
        pandaHomeSettings.searchBarOpacity = prefs.getFloat("home_search_bar_opacity", pandaHomeSettings.searchBarOpacity)
        pandaHomeSettings.searchBarSizeFraction = prefs.getFloat("home_search_bar_size_fraction", pandaHomeSettings.searchBarSizeFraction)
        pandaHomeSettings.clockScale = prefs.getFloat("home_clock_scale", pandaHomeSettings.clockScale)
        pandaHomeSettings.backgroundBlurDp = prefs.getFloat("home_background_blur_dp", pandaHomeSettings.backgroundBlurDp)
        pandaHomeSettings.customWallpaperUrl = prefs.getString("home_custom_wallpaper_url", pandaHomeSettings.customWallpaperUrl) ?: pandaHomeSettings.customWallpaperUrl
        pandaHomeSettings.wallpaperIndex = prefs.getInt("home_wallpaper_index", pandaHomeSettings.wallpaperIndex)
        pandaHomeSettings.manualWallpaperIndex = prefs.getInt("home_manual_wallpaper_index", pandaHomeSettings.manualWallpaperIndex)
        pandaHomeSettings.manualQuoteIndex = prefs.getInt("home_manual_quote_index", pandaHomeSettings.manualQuoteIndex)
        pandaHomeSettings.newTabRotationCount = prefs.getInt("home_new_tab_rotation", pandaHomeSettings.newTabRotationCount)
        val savedLocation = prefs.getString("home_weather_location", null)
        if (!savedLocation.isNullOrBlank() && savedLocation != "Current Location") {
            pandaHomeSettings.weatherLocation = savedLocation
        }
        pandaHomeSettings.weatherSource = prefs.getString("home_weather_source", pandaHomeSettings.weatherSource) ?: pandaHomeSettings.weatherSource

        // Quicklinks
        val quickLinksJson = prefs.getString("home_quicklinks", null)
        if (!quickLinksJson.isNullOrBlank()) {
            try {
                val array = JSONArray(quickLinksJson)
                pandaHomeSettings.quickLinks.clear()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    pandaHomeSettings.quickLinks.add(
                        QuickLinkItem(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            title = obj.getString("title"),
                            url = obj.getString("url"),
                            iconEmoji = obj.optString("emoji", "")
                        )
                    )
                }
            } catch (_: Exception) {}
        }
    }

    /**
     * Persists all current browser settings to SharedPreferences.
     */
    fun saveToPreferences(context: Context) {
        val prefs = context.getSharedPreferences("panda_browser_settings", Context.MODE_PRIVATE)
        prefs.edit().apply {
            // Save ALL search engines (default + custom) so removals and additions persist
            val allEnginesArray = JSONArray()
            for (e in searchEngines) {
                val obj = JSONObject().apply {
                    put("id", e.id)
                    put("name", e.name)
                    put("url", e.queryUrlTemplate)
                    put("is_custom", e.isCustom)
                }
                allEnginesArray.put(obj)
            }
            putString("all_search_engines", allEnginesArray.toString())

            // Custom search engines (legacy support)
            val customEngines = searchEngines.filter { it.isCustom }
            if (customEngines.isNotEmpty()) {
                val array = JSONArray()
                for (e in customEngines) {
                    val obj = JSONObject().apply {
                        put("id", e.id)
                        put("name", e.name)
                        put("url", e.queryUrlTemplate)
                    }
                    array.put(obj)
                }
                putString("custom_search_engines", array.toString())
            } else {
                remove("custom_search_engines")
            }

            putString("selected_search_engine_id", selectedSearchEngine.id)
            putString("theme_mode", themeMode)
            putBoolean("is_amoled_black", isAmoledBlack)
            putString("color_style", colorStyle)
            putInt("custom_accent_color_r", customAccentColorR)
            putInt("custom_accent_color_g", customAccentColorG)
            putInt("custom_accent_color_b", customAccentColorB)
            putString("custom_hex_input", customHexInput)

            putString("haptic_intensity", hapticIntensity.name)
            putString("animation_speed", animationSpeed.name)

            putBoolean("swipe_to_close_tabs", swipeToCloseTabs)
            putString("close_all_tabs_action", closeAllTabsAction)
            putBoolean("auto_freeze_background_tabs", autoFreezeBackgroundTabs)
            putBoolean("tab_double_tap_to_new_tab", tabDoubleTapToNewTab)
            putBoolean("tab_swipe_to_switch_tabs", tabSwipeToSwitchTabs)
            putString("startup_behavior", startupBehavior)
            putString("new_tab_startup_instance", newTabStartupInstance)
            putBoolean("keep_browsing_history", keepBrowsingHistory)

            putBoolean("swipe_to_close_tabs", swipeToCloseTabs)
            putString("close_all_tabs_action", closeAllTabsAction)
            putBoolean("auto_freeze_background_tabs", autoFreezeBackgroundTabs)
            putBoolean("tab_double_tap_to_new_tab", tabDoubleTapToNewTab)
            putBoolean("tab_swipe_to_switch_tabs", tabSwipeToSwitchTabs)

            putString("tracking_prevention_level", trackingPreventionLevel.name)
            putBoolean("send_do_not_track", sendDoNotTrack)
            putString("cookie_policy", cookiePolicy.name)

            putBoolean("site_popups_redirects", siteSettings.popupsAndRedirects)
            putBoolean("site_motion_sensors", siteSettings.motionSensors)
            putBoolean("site_background_media_play", siteSettings.backgroundMediaPlay)
            putBoolean("site_allow_data_on_device", siteSettings.allowSiteDataOnDevice)
            putBoolean("site_javascript_allowed", siteSettings.javascriptAllowed)
            putBoolean("site_auto_revoke_unused", siteSettings.autoRevokeUnused)

            putString("site_location", siteSettings.location.name)
            putString("site_camera", siteSettings.camera.name)
            putString("site_microphone", siteSettings.microphone.name)
            putString("site_notifications", siteSettings.notifications.name)
            putString("site_nfc", siteSettings.nfc.name)
            putString("site_usb", siteSettings.usb.name)
            putString("site_serial_port", siteSettings.serialPort.name)
            putString("site_file_editing", siteSettings.fileEditing.name)
            putString("site_clipboard", siteSettings.clipboard.name)
            putString("site_virtual_reality", siteSettings.virtualReality.name)
            putString("site_augmented_reality", siteSettings.augmentedReality.name)
            putString("site_protected_content", siteSettings.protectedContent.name)
            putString("site_apps_on_device", siteSettings.appsOnDevice.name)

            // Exceptions
            if (siteSettings.siteDataExceptions.isNotEmpty()) {
                val array = JSONArray()
                for (exc in siteSettings.siteDataExceptions) {
                    val obj = JSONObject().apply {
                        put("domain", exc.domain)
                        put("allowed", exc.isAllowed)
                    }
                    array.put(obj)
                }
                putString("site_data_exceptions", array.toString())
            } else {
                remove("site_data_exceptions")
            }

            putString("download_location", downloadSettings.downloadLocation)
            putString("download_custom_path", downloadSettings.customDownloadPath)
            putBoolean("download_ask_where_to_save", downloadSettings.askWhereToSaveFiles)
            putBoolean("download_auto_open_files", downloadSettings.autoOpenFiles)
            putBoolean("download_show_progress_notification", downloadSettings.showProgressNotification)
            putBoolean("download_parallel_downloading", downloadSettings.parallelDownloading)

            putBoolean("use_notch_area", useNotchArea)
            putBoolean("hide_status_bar_in_webpage", hideStatusBarInWebpage)

            putString("selected_language_code", selectedLanguageCode)
            putStringSet("downloaded_languages", downloadedLanguageCodes.toSet())

            putString("home_url_type", homeUrlType)
            putString("custom_home_url", customHomeUrl)

            putString("toolbar_position", toolbarPosition.id)
            putString("toolbar_actions_csv", toolbarActions.joinToString(",") { it.id })

            putBoolean("dev_web_inspector_enabled", isWebInspectorEnabled)
            putBoolean("dev_usb_debugging_enabled", isUsbDebuggingEnabled)

            putString("animation_preset", animationPreset.id)
            putBoolean("media_drm_enabled", isDrmProtectedContentEnabled)
            putBoolean("media_background_play", isBackgroundPlayEnabled)
            putBoolean("media_sponsor_block", isSponsorBlockEnabled)
            putBoolean("media_ryd_enabled", isReturnYouTubeDislikeEnabled)
            putBoolean("media_youtube_enhancer", isYouTubeEnhancerEnabled)
            putString("media_yt_wifi_res", youtubeWifiResolution)
            putString("media_yt_cellular_res", youtubeCellularResolution)
            putBoolean("media_twitch_enhancer", isTwitchEnhancerEnabled)
            putBoolean("media_sb_show_markers", sponsorBlockShowMarkers)
            putBoolean("media_sb_show_notice", sponsorBlockShowNotice)
            putBoolean("media_sb_skip_sponsors", sponsorBlockSkipSponsors)
            putBoolean("media_sb_skip_intros", sponsorBlockSkipIntros)
            putBoolean("media_sb_skip_outros", sponsorBlockSkipOutros)
            putBoolean("media_sb_skip_selfpromo", sponsorBlockSkipSelfPromo)
            putBoolean("media_yt_cinema_mode", youtubeEnhancerCinemaMode)
            putBoolean("media_yt_block_annotations", youtubeEnhancerBlockAnnotations)
            putBoolean("media_yt_auto_expand_desc", youtubeEnhancerAutoExpandDesc)

            putBoolean("home_show_clock_date", pandaHomeSettings.showClockAndDate)
            putBoolean("home_show_weather", pandaHomeSettings.showWeather)
            putBoolean("home_show_quotes", pandaHomeSettings.showQuotes)
            putBoolean("home_show_bg_wallpaper", pandaHomeSettings.showBackgroundWallpaper)
            putBoolean("home_use_12h_clock", pandaHomeSettings.use12HourClock)
            putString("home_update_frequency", pandaHomeSettings.updateFrequency)
            putFloat("home_search_bar_opacity", pandaHomeSettings.searchBarOpacity)
            putFloat("home_search_bar_size_fraction", pandaHomeSettings.searchBarSizeFraction)
            putFloat("home_clock_scale", pandaHomeSettings.clockScale)
            putFloat("home_background_blur_dp", pandaHomeSettings.backgroundBlurDp)
            putString("home_custom_wallpaper_url", pandaHomeSettings.customWallpaperUrl)
            putInt("home_wallpaper_index", pandaHomeSettings.wallpaperIndex)
            putInt("home_manual_wallpaper_index", pandaHomeSettings.manualWallpaperIndex)
            putInt("home_manual_quote_index", pandaHomeSettings.manualQuoteIndex)
            putInt("home_new_tab_rotation", pandaHomeSettings.newTabRotationCount)
            putString("home_weather_location", pandaHomeSettings.weatherLocation)
            putString("home_weather_source", pandaHomeSettings.weatherSource)

            // Quicklinks
            val qlArray = JSONArray()
            for (ql in pandaHomeSettings.quickLinks) {
                val obj = JSONObject().apply {
                    put("id", ql.id)
                    put("title", ql.title)
                    put("url", ql.url)
                    put("emoji", ql.iconEmoji)
                }
                qlArray.put(obj)
            }
            putString("home_quicklinks", qlArray.toString())

            commit()
        }
    }
}
