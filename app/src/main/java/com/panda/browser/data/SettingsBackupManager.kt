package com.panda.browser.data

import android.content.Context
import com.panda.browser.util.HapticsManager
import org.json.JSONArray
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Manager responsible for exporting and importing all Panda Browser settings and tweaks.
 *
 * Privacy Guarantee:
 * This backup engine strictly excludes all sensitive user data, passwords, logins,
 * cookies, autofill credentials, and payment details. Only browser preferences, UI tweaks,
 * custom search engines, quick links, and site permissions are exported.
 */
object SettingsBackupManager {

    private const val BACKUP_VERSION_NAME = "3.2.0 (Alpha)"
    private const val MAGIC_HEADER = "PANDA_ENC_V1"
    private const val ITERATIONS = 10_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_LENGTH_BYTES = 16
    private const val IV_LENGTH_BYTES = 12
    private const val GCM_TAG_LENGTH_BITS = 128

    // Privacy Denylist: Strict guarantee that sensitive user data is NEVER exported or imported
    private val PRIVACY_DENYLIST = listOf(
        "password", "login", "credential", "cookie", "token", "auth",
        "session", "history", "tab", "secret", "payment", "card", "cvv", "autofill"
    )

    private fun isKeyDenied(key: String): Boolean {
        val lower = key.lowercase()
        return PRIVACY_DENYLIST.any { lower.contains(it) }
    }

    data class ExportOptions(
        val includeGeneral: Boolean = true,
        val includeHome: Boolean = true,
        val includeSearchEngines: Boolean = true,
        val includeSiteSettings: Boolean = true,
        val includeBookmarks: Boolean = false,
        val password: String = ""
    )

    sealed class ImportResult {
        data class Success(val message: String, val importedSections: List<String>) : ImportResult()
        object PasswordRequired : ImportResult()
        object InvalidPassword : ImportResult()
        data class Error(val error: String) : ImportResult()
    }

    /**
     * Checks if the backup stream or string is encrypted without decrypting it.
     */
    fun isEncryptedBackup(content: String): Boolean {
        return content.trimStart().startsWith(MAGIC_HEADER)
    }

    /**
     * Serializes all preferences dynamically into JSON (and encrypts if password provided).
     * Backwards-compatible with v3.0.x schema while preserving exact typed preferences.
     */
    fun exportSettingsToJson(
        context: Context? = null,
        settings: BrowserSettings,
        options: ExportOptions
    ): String {
        context?.let { settings.saveToPreferences(it) }

        val root = JSONObject().apply {
            put("type", "panda_settings_backup")
            put("schema_version", 2)
            put("app_version", BACKUP_VERSION_NAME)
            put("timestamp", System.currentTimeMillis())
            put("privacy_notice", "No passwords, logins, autofill credentials, cookies, or payment data are included.")

            val sections = JSONObject()

            // 1. General & Shield Settings (Structured schema for human-readable / backward compat)
            if (options.includeGeneral) {
                val general = JSONObject().apply {
                    put("theme_mode", settings.themeMode)
                    put("is_amoled_black", settings.isAmoledBlack)
                    put("color_style", settings.colorStyle)
                    put("custom_accent_color_r", settings.customAccentColorR)
                    put("custom_accent_color_g", settings.customAccentColorG)
                    put("custom_accent_color_b", settings.customAccentColorB)
                    put("custom_hex_input", settings.customHexInput)
                    put("haptic_intensity", settings.hapticIntensity.name)
                    put("animation_speed", settings.animationSpeed.name)
                    put("animation_preset", settings.animationPreset.id)
                    put("swipe_to_close_tabs", settings.swipeToCloseTabs)
                    put("close_all_tabs_action", settings.closeAllTabsAction)
                    put("auto_freeze_background_tabs", settings.autoFreezeBackgroundTabs)
                    put("tab_double_tap_to_new_tab", settings.tabDoubleTapToNewTab)
                    put("tab_swipe_to_switch_tabs", settings.tabSwipeToSwitchTabs)
                    put("startup_behavior", settings.startupBehavior)
                    put("new_tab_startup_instance", settings.newTabStartupInstance)
                    put("keep_browsing_history", settings.keepBrowsingHistory)
                    put("tracking_prevention_level", settings.trackingPreventionLevel.name)
                    put("send_do_not_track", settings.sendDoNotTrack)
                    put("cookie_policy", settings.cookiePolicy.name)
                    put("home_url_type", settings.homeUrlType)
                    put("custom_home_url", settings.customHomeUrl)
                    put("toolbar_position", settings.toolbarPosition.id)
                    put("toolbar_actions_csv", settings.toolbarActions.joinToString(",") { it.id })
                    put("use_notch_area", settings.useNotchArea)
                    put("hide_status_bar_in_webpage", settings.hideStatusBarInWebpage)
                    put("selected_language_code", settings.selectedLanguageCode)
                    put("media_background_play", settings.isBackgroundPlayEnabled)
                    put("media_drm_enabled", settings.isDrmProtectedContentEnabled)
                    put("media_sponsor_block", settings.isSponsorBlockEnabled)
                    put("media_ryd_enabled", settings.isReturnYouTubeDislikeEnabled)
                    put("media_youtube_enhancer", settings.isYouTubeEnhancerEnabled)
                    put("media_yt_wifi_res", settings.youtubeWifiResolution)
                    put("media_yt_cellular_res", settings.youtubeCellularResolution)
                    put("download_parallel_downloading", settings.downloadSettings.parallelDownloading)
                    put("download_show_progress_notification", settings.downloadSettings.showProgressNotification)
                    put("dev_web_inspector_enabled", settings.isWebInspectorEnabled)
                    put("dev_usb_debugging_enabled", settings.isUsbDebuggingEnabled)
                }
                sections.put("general", general)
            }

            // 2. Panda Home Screen Settings
            if (options.includeHome) {
                val home = settings.pandaHomeSettings
                val homeObj = JSONObject().apply {
                    put("show_clock_date", home.showClockAndDate)
                    put("show_weather", home.showWeather)
                    put("show_quotes", home.showQuotes)
                    put("show_bg_wallpaper", home.showBackgroundWallpaper)
                    put("use_12h_clock", home.use12HourClock)
                    put("update_frequency", home.updateFrequency)
                    put("search_bar_opacity", home.searchBarOpacity.toDouble())
                    put("search_bar_size_fraction", home.searchBarSizeFraction.toDouble())
                    put("clock_scale", home.clockScale.toDouble())
                    put("background_blur_dp", home.backgroundBlurDp.toDouble())
                    put("custom_wallpaper_url", home.customWallpaperUrl)
                    put("weather_location", home.weatherLocation)
                    put("weather_source", home.weatherSource)

                    val qlArray = JSONArray()
                    for (ql in home.quickLinks) {
                        qlArray.put(JSONObject().apply {
                            put("id", ql.id)
                            put("title", ql.title)
                            put("url", ql.url)
                            put("emoji", ql.iconEmoji)
                        })
                    }
                    put("quick_links", qlArray)
                }
                sections.put("home", homeObj)
            }

            // 3. Search Engines
            if (options.includeSearchEngines) {
                val seArray = JSONArray()
                for (se in settings.searchEngines) {
                    seArray.put(JSONObject().apply {
                        put("id", se.id)
                        put("name", se.name)
                        put("url", se.queryUrlTemplate)
                        put("is_custom", se.isCustom)
                    })
                }
                val seObj = JSONObject().apply {
                    put("selected_engine_id", settings.selectedSearchEngine.id)
                    put("engines", seArray)
                }
                sections.put("search_engines", seObj)
            }

            // 4. Site Permissions & Storage Rules
            if (options.includeSiteSettings) {
                val site = settings.siteSettings
                val siteObj = JSONObject().apply {
                    put("popups_redirects", site.popupsAndRedirects)
                    put("motion_sensors", site.motionSensors)
                    put("background_media_play", site.backgroundMediaPlay)
                    put("allow_site_data", site.allowSiteDataOnDevice)
                    put("javascript_allowed", site.javascriptAllowed)
                    put("auto_revoke_unused", site.autoRevokeUnused)
                    put("location", site.location.name)
                    put("camera", site.camera.name)
                    put("microphone", site.microphone.name)
                    put("notifications", site.notifications.name)
                    put("nfc", site.nfc.name)
                    put("usb", site.usb.name)
                    put("serial_port", site.serialPort.name)
                    put("file_editing", site.fileEditing.name)

                    val excArray = JSONArray()
                    for (exc in site.siteDataExceptions) {
                        excArray.put(JSONObject().apply {
                            put("domain", exc.domain)
                            put("allowed", exc.isAllowed)
                        })
                    }
                    put("site_data_exceptions", excArray)
                }
                sections.put("site_settings", siteObj)
            }

            // 5. Bookmarks (Optional)
            if (options.includeBookmarks && context != null) {
                val dbHelper = BrowserDatabaseHelper(context)
                val bmList = dbHelper.getBookmarks(null)
                val bmArray = JSONArray()
                for (bm in bmList) {
                    bmArray.put(JSONObject().apply {
                        put("id", bm.id)
                        put("title", bm.title)
                        put("url", bm.url)
                        put("folder", bm.folder)
                        put("created_at", bm.createdAt)
                    })
                }
                sections.put("bookmarks", bmArray)
            }

            put("sections", sections)

            // Dynamic Typed SharedPreferences Dump (Captures all non-sensitive keys exactly)
            if (context != null) {
                val prefs = context.getSharedPreferences("panda_browser_settings", Context.MODE_PRIVATE)
                val typedDump = JSONArray()
                for ((key, value) in prefs.all) {
                    if (isKeyDenied(key)) continue
                    val entry = JSONObject().apply {
                        put("key", key)
                        when (value) {
                            is Boolean -> {
                                put("type", "BOOLEAN")
                                put("val", value)
                            }
                            is Int -> {
                                put("type", "INT")
                                put("val", value)
                            }
                            is Long -> {
                                put("type", "LONG")
                                put("val", value)
                            }
                            is Float -> {
                                put("type", "FLOAT")
                                put("val", value.toDouble())
                            }
                            is String -> {
                                put("type", "STRING")
                                put("val", value)
                            }
                            is Set<*> -> {
                                put("type", "SET")
                                val arr = JSONArray()
                                for (item in value) {
                                    if (item is String) arr.put(item)
                                }
                                put("val", arr)
                            }
                        }
                    }
                    typedDump.put(entry)
                }
                put("preferences_dump", typedDump)
            }
        }

        val jsonString = root.toString(2)

        return if (options.password.isNotBlank()) {
            encryptPayload(jsonString, options.password)
        } else {
            jsonString
        }
    }

    /**
     * Imports and applies settings from a backup file content string with live rehydration.
     */
    fun importSettingsFromJson(
        context: Context? = null,
        settings: BrowserSettings,
        content: String,
        password: String = ""
    ): ImportResult {
        val rawJson = try {
            val trimmed = content.trim()
            if (trimmed.startsWith(MAGIC_HEADER)) {
                if (password.isBlank()) {
                    return ImportResult.PasswordRequired
                }
                try {
                    decryptPayload(trimmed, password)
                } catch (_: Exception) {
                    return ImportResult.InvalidPassword
                }
            } else {
                trimmed
            }
        } catch (e: Exception) {
            return ImportResult.Error("Failed to decode backup: ${e.message}")
        }

        return try {
            val root = JSONObject(rawJson)
            if (root.optString("type") != "panda_settings_backup") {
                return ImportResult.Error("Invalid backup file: Unrecognized format.")
            }

            val imported = mutableListOf<String>()

            // 1. Dynamic Typed Preferences Import (if present)
            if (context != null && root.has("preferences_dump")) {
                val prefs = context.getSharedPreferences("panda_browser_settings", Context.MODE_PRIVATE)
                val editor = prefs.edit()
                val dump = root.getJSONArray("preferences_dump")
                for (i in 0 until dump.length()) {
                    val entry = dump.getJSONObject(i)
                    val key = entry.getString("key")
                    if (isKeyDenied(key)) continue
                    val type = entry.getString("type")
                    when (type) {
                        "BOOLEAN" -> editor.putBoolean(key, entry.getBoolean("val"))
                        "INT" -> editor.putInt(key, entry.getInt("val"))
                        "LONG" -> editor.putLong(key, entry.getLong("val"))
                        "FLOAT" -> editor.putFloat(key, entry.getDouble("val").toFloat())
                        "STRING" -> editor.putString(key, entry.getString("val"))
                        "SET" -> {
                            val arr = entry.getJSONArray("val")
                            val set = mutableSetOf<String>()
                            for (j in 0 until arr.length()) set.add(arr.getString(j))
                            editor.putStringSet(key, set)
                        }
                    }
                }
                editor.apply()
                imported.add("All Preferences & Tweaks")
            }

            // 2. Legacy Sections Fallback & Explicit Structs (Home Quicklinks, Search Engines, Site Exceptions)
            val sections = root.optJSONObject("sections")
            if (sections != null) {
                // General section fallback (v3.0 backward compatibility)
                sections.optJSONObject("general")?.let { gen ->
                    if (gen.has("theme_mode")) settings.themeMode = gen.getString("theme_mode")
                    if (gen.has("is_amoled_black")) settings.isAmoledBlack = gen.getBoolean("is_amoled_black")
                    if (gen.has("color_style")) settings.colorStyle = gen.getString("color_style")
                    if (gen.has("custom_accent_color_r")) settings.customAccentColorR = gen.getInt("custom_accent_color_r")
                    if (gen.has("custom_accent_color_g")) settings.customAccentColorG = gen.getInt("custom_accent_color_g")
                    if (gen.has("custom_accent_color_b")) settings.customAccentColorB = gen.getInt("custom_accent_color_b")
                    if (gen.has("custom_hex_input")) settings.customHexInput = gen.getString("custom_hex_input")
                    if (gen.has("haptic_intensity")) {
                        try { settings.hapticIntensity = HapticsManager.Intensity.valueOf(gen.getString("haptic_intensity")) } catch (_: Exception) {}
                    }
                    if (gen.has("animation_speed")) {
                        try { settings.animationSpeed = AnimationSpeed.valueOf(gen.getString("animation_speed")) } catch (_: Exception) {}
                    }
                    if (gen.has("swipe_to_close_tabs")) settings.swipeToCloseTabs = gen.getBoolean("swipe_to_close_tabs")
                    if (gen.has("close_all_tabs_action")) settings.closeAllTabsAction = gen.getString("close_all_tabs_action")
                    if (gen.has("auto_freeze_background_tabs")) settings.autoFreezeBackgroundTabs = gen.getBoolean("auto_freeze_background_tabs")
                    if (gen.has("tab_double_tap_to_new_tab")) settings.tabDoubleTapToNewTab = gen.getBoolean("tab_double_tap_to_new_tab")
                    if (gen.has("tab_swipe_to_switch_tabs")) settings.tabSwipeToSwitchTabs = gen.getBoolean("tab_swipe_to_switch_tabs")
                    if (gen.has("startup_behavior")) settings.startupBehavior = gen.getString("startup_behavior")
                    if (gen.has("new_tab_startup_instance")) settings.newTabStartupInstance = gen.getString("new_tab_startup_instance")
                    if (gen.has("keep_browsing_history")) settings.keepBrowsingHistory = gen.getBoolean("keep_browsing_history")
                    if (gen.has("tracking_prevention_level")) {
                        try { settings.trackingPreventionLevel = TrackingPreventionLevel.valueOf(gen.getString("tracking_prevention_level")) } catch (_: Exception) {}
                    }
                    if (gen.has("send_do_not_track")) settings.sendDoNotTrack = gen.getBoolean("send_do_not_track")
                    if (gen.has("cookie_policy")) {
                        try { settings.cookiePolicy = CookiePolicy.valueOf(gen.getString("cookie_policy")) } catch (_: Exception) {}
                    }
                    if (gen.has("home_url_type")) settings.homeUrlType = gen.getString("home_url_type")
                    if (gen.has("custom_home_url")) settings.customHomeUrl = gen.getString("custom_home_url")
                    if (gen.has("toolbar_position")) {
                        val pos = gen.getString("toolbar_position")
                        settings.toolbarPosition = ToolbarPosition.entries.find { it.id == pos } ?: ToolbarPosition.BOTTOM
                    }
                    if (gen.has("use_notch_area")) settings.useNotchArea = gen.getBoolean("use_notch_area")
                    if (gen.has("hide_status_bar_in_webpage")) settings.hideStatusBarInWebpage = gen.getBoolean("hide_status_bar_in_webpage")
                    if (gen.has("selected_language_code")) settings.selectedLanguageCode = gen.getString("selected_language_code")
                    if (!imported.contains("General & Shields")) imported.add("General & Shields")
                }

                // Home quicklinks
                sections.optJSONObject("home")?.let { homeObj ->
                    val home = settings.pandaHomeSettings
                    if (homeObj.has("show_clock_date")) home.showClockAndDate = homeObj.getBoolean("show_clock_date")
                    if (homeObj.has("show_weather")) home.showWeather = homeObj.getBoolean("show_weather")
                    if (homeObj.has("show_quotes")) home.showQuotes = homeObj.getBoolean("show_quotes")
                    if (homeObj.has("show_bg_wallpaper")) home.showBackgroundWallpaper = homeObj.getBoolean("show_bg_wallpaper")
                    if (homeObj.has("use_12h_clock")) home.use12HourClock = homeObj.getBoolean("use_12h_clock")
                    if (homeObj.has("update_frequency")) home.updateFrequency = homeObj.getString("update_frequency")
                    if (homeObj.has("search_bar_opacity")) home.searchBarOpacity = homeObj.getDouble("search_bar_opacity").toFloat()
                    if (homeObj.has("search_bar_size_fraction")) home.searchBarSizeFraction = homeObj.getDouble("search_bar_size_fraction").toFloat()
                    if (homeObj.has("clock_scale")) home.clockScale = homeObj.getDouble("clock_scale").toFloat()
                    if (homeObj.has("background_blur_dp")) home.backgroundBlurDp = homeObj.getDouble("background_blur_dp").toFloat()
                    if (homeObj.has("custom_wallpaper_url")) home.customWallpaperUrl = homeObj.getString("custom_wallpaper_url")
                    if (homeObj.has("weather_location")) home.weatherLocation = homeObj.getString("weather_location")
                    if (homeObj.has("weather_source")) home.weatherSource = homeObj.getString("weather_source")

                    val qlArray = homeObj.optJSONArray("quick_links")
                    if (qlArray != null && qlArray.length() > 0) {
                        home.quickLinks.clear()
                        for (i in 0 until qlArray.length()) {
                            val ql = qlArray.getJSONObject(i)
                            home.quickLinks.add(
                                QuickLinkItem(
                                    id = ql.optString("id", java.util.UUID.randomUUID().toString()),
                                    title = ql.getString("title"),
                                    url = ql.getString("url"),
                                    iconEmoji = ql.optString("emoji", "")
                                )
                            )
                        }
                    }
                    if (!imported.contains("Home Screen & Layout")) imported.add("Home Screen & Layout")
                }

                // Search engines
                sections.optJSONObject("search_engines")?.let { seObj ->
                    val seArray = seObj.optJSONArray("engines")
                    if (seArray != null && seArray.length() > 0) {
                        settings.searchEngines.clear()
                        for (i in 0 until seArray.length()) {
                            val se = seArray.getJSONObject(i)
                            val id = se.getString("id")
                            if (id == "ecosia") continue
                            settings.searchEngines.add(
                                SearchEngine(
                                    id = id,
                                    name = se.getString("name"),
                                    queryUrlTemplate = se.getString("url"),
                                    isCustom = se.optBoolean("is_custom", false)
                                )
                            )
                        }
                    }
                    val selectedId = seObj.optString("selected_engine_id", "")
                    val found = settings.searchEngines.find { it.id == selectedId }
                    if (found != null) {
                        settings.selectedSearchEngine = found
                    }
                    if (!imported.contains("Search Engines")) imported.add("Search Engines")
                }

                // Site permissions
                sections.optJSONObject("site_settings")?.let { siteObj ->
                    val site = settings.siteSettings
                    if (siteObj.has("popups_redirects")) site.popupsAndRedirects = siteObj.getBoolean("popups_redirects")
                    if (siteObj.has("motion_sensors")) site.motionSensors = siteObj.getBoolean("motion_sensors")
                    if (siteObj.has("background_media_play")) site.backgroundMediaPlay = siteObj.getBoolean("background_media_play")
                    if (siteObj.has("allow_site_data")) site.allowSiteDataOnDevice = siteObj.getBoolean("allow_site_data")
                    if (siteObj.has("javascript_allowed")) site.javascriptAllowed = siteObj.getBoolean("javascript_allowed")
                    if (siteObj.has("auto_revoke_unused")) site.autoRevokeUnused = siteObj.getBoolean("auto_revoke_unused")

                    fun parsePerm(key: String, default: SitePermissionState): SitePermissionState {
                        val name = siteObj.optString(key, null) ?: return default
                        return try { SitePermissionState.valueOf(name) } catch (_: Exception) { default }
                    }
                    site.location = parsePerm("location", site.location)
                    site.camera = parsePerm("camera", site.camera)
                    site.microphone = parsePerm("microphone", site.microphone)
                    site.notifications = parsePerm("notifications", site.notifications)
                    site.nfc = parsePerm("nfc", site.nfc)
                    site.usb = parsePerm("usb", site.usb)
                    site.serialPort = parsePerm("serial_port", site.serialPort)
                    site.fileEditing = parsePerm("file_editing", site.fileEditing)

                    val excArray = siteObj.optJSONArray("site_data_exceptions")
                    if (excArray != null) {
                        site.siteDataExceptions.clear()
                        for (i in 0 until excArray.length()) {
                            val exc = excArray.getJSONObject(i)
                            site.siteDataExceptions.add(SiteDataException(exc.getString("domain"), exc.getBoolean("allowed")))
                        }
                    }
                    if (!imported.contains("Site Permissions")) imported.add("Site Permissions")
                }

                // Bookmarks
                sections.optJSONArray("bookmarks")?.let { bmArray ->
                    if (bmArray.length() > 0 && context != null) {
                        val dbHelper = BrowserDatabaseHelper(context)
                        for (i in 0 until bmArray.length()) {
                            val bm = bmArray.getJSONObject(i)
                            dbHelper.addBookmark(
                                title = bm.getString("title"),
                                url = bm.getString("url"),
                                folder = bm.optString("folder", BrowserDatabaseHelper.FOLDER_MOBILE)
                            )
                        }
                        if (!imported.contains("Bookmarks")) imported.add("Bookmarks")
                    }
                }
            }

            // Live Rehydration: Reload all Compose mutableStateOf properties directly from preferences
            if (context != null) {
                settings.loadFromPreferences(context)
                settings.saveToPreferences(context)
            }

            ImportResult.Success(
                message = "Successfully restored ${imported.size} settings categories.",
                importedSections = imported
            )
        } catch (e: Exception) {
            ImportResult.Error("Error parsing backup content: ${e.message}")
        }
    }

    // --- AES-256-GCM Encryption / Decryption Utilities ---

    private fun encryptPayload(plainText: String, password: String): String {
        val random = SecureRandom()
        val salt = ByteArray(SALT_LENGTH_BYTES)
        random.nextBytes(salt)

        val iv = ByteArray(IV_LENGTH_BYTES)
        random.nextBytes(iv)

        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        val secretKey = SecretKeySpec(factory.generateSecret(spec).encoded, "AES")

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))

        val cipherText = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))

        val saltB64 = Base64.getEncoder().encodeToString(salt)
        val ivB64 = Base64.getEncoder().encodeToString(iv)
        val cipherB64 = Base64.getEncoder().encodeToString(cipherText)

        return "$MAGIC_HEADER:$saltB64:$ivB64:$cipherB64"
    }

    private fun decryptPayload(encryptedContent: String, password: String): String {
        val parts = encryptedContent.split(":")
        if (parts.size != 4 || parts[0] != MAGIC_HEADER) {
            throw IllegalArgumentException("Malformed encrypted backup format.")
        }

        val salt = Base64.getDecoder().decode(parts[1])
        val iv = Base64.getDecoder().decode(parts[2])
        val cipherText = Base64.getDecoder().decode(parts[3])

        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        val secretKey = SecretKeySpec(factory.generateSecret(spec).encoded, "AES")

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))

        val plainBytes = cipher.doFinal(cipherText)
        return String(plainBytes, StandardCharsets.UTF_8)
    }
}
