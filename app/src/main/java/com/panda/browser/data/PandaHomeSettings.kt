package com.panda.browser.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Calendar
import java.util.Locale
import java.util.UUID

/**
 * Model representing a user-customizable shortcut tile on the Panda Home Screen.
 */
data class QuickLinkItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String,
    val iconEmoji: String = ""
)

/**
 * Settings and state for the aesthetic Panda Home Screen (New Tab).
 */
class PandaHomeSettings {

    // Content visibility toggles
    var showClockAndDate by mutableStateOf(true)
    var showWeather by mutableStateOf(true)
    var showQuotes by mutableStateOf(true)
    var showBackgroundWallpaper by mutableStateOf(true)

    // Clock formatting: 12-Hour (AM/PM) vs 24-Hour
    var use12HourClock by mutableStateOf(true)

    // Weather state
    var weatherLocation by mutableStateOf("New York")
    var weatherTemperature by mutableStateOf("22°C")
    var weatherCondition by mutableStateOf("Sunny")
    var weatherIcon by mutableStateOf("☀️")
    var weatherSource by mutableStateOf("Open-Meteo") // "Open-Meteo" or "wttr.in"
    var isWeatherLoading by mutableStateOf(false)

    // Customization Sliders
    var searchBarOpacity by mutableFloatStateOf(0.85f)      // 0.2f .. 1.0f
    var searchBarSizeFraction by mutableFloatStateOf(0.92f) // 0.70f .. 1.0f
    var clockScale by mutableFloatStateOf(1.0f)             // 0.75f .. 1.4f
    var backgroundBlurDp by mutableFloatStateOf(12f)        // 0f .. 40f

    // Background Wallpaper & Quotes Sources and Update Frequency
    var updateFrequency by mutableStateOf("EVERY_NEW_TAB") // "EVERY_NEW_TAB", "HOURLY", "DAILY", "MANUAL"
    var wallpaperSourceInfo by mutableStateOf("Unsplash (images.unsplash.com)")
    var customWallpaperUrl by mutableStateOf("")

    var quotesSourceInfo by mutableStateOf("ZenQuotes & Public Philosophy Archive")
    var customQuotesSourceUrl by mutableStateOf("")

    var wallpaperIndex by mutableStateOf(0)
    var manualWallpaperIndex by mutableIntStateOf(0)
    var manualQuoteIndex by mutableIntStateOf(0)
    var newTabRotationCount by mutableIntStateOf(0)

    var unsplashImageUrl by mutableStateOf(
        "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=1200&q=80"
    )

    fun autoRotateWallpaper(context: Context? = null) {
        wallpaperIndex = (wallpaperIndex + 1) % curatedWallpapers.size
        newTabRotationCount = wallpaperIndex
        unsplashImageUrl = curatedWallpapers[wallpaperIndex]
        context?.let { ctx ->
            val prefs = ctx.getSharedPreferences("panda_browser_settings", Context.MODE_PRIVATE)
            prefs.edit()
                .putInt("home_wallpaper_index", wallpaperIndex)
                .putInt("home_new_tab_rotation", newTabRotationCount)
                .apply()
        }
    }

    fun onNewTabOpened(context: Context? = null) {
        if (updateFrequency == "EVERY_NEW_TAB") {
            autoRotateWallpaper(context)
        }
    }

    fun getEffectiveWallpaperUrl(hourKey: Int? = null, dayKey: Int? = null): String {
        val custom = customWallpaperUrl.trim()
        if (custom.isNotBlank()) return custom

        val index = when (updateFrequency) {
            "HOURLY" -> {
                val hour = hourKey ?: run {
                    val cal = Calendar.getInstance()
                    (cal.get(Calendar.DAY_OF_YEAR) * 24) + cal.get(Calendar.HOUR_OF_DAY)
                }
                kotlin.math.abs(hour) % curatedWallpapers.size
            }
            "DAILY" -> {
                val day = dayKey ?: Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
                kotlin.math.abs(day) % curatedWallpapers.size
            }
            "MANUAL" -> {
                kotlin.math.abs(manualWallpaperIndex) % curatedWallpapers.size
            }
            else -> { // "EVERY_NEW_TAB"
                kotlin.math.abs(wallpaperIndex) % curatedWallpapers.size
            }
        }
        return curatedWallpapers[index]
    }

    fun refreshWallpaper(context: Context? = null) {
        if (updateFrequency == "EVERY_NEW_TAB") {
            autoRotateWallpaper(context)
        } else {
            manualWallpaperIndex = (manualWallpaperIndex + 1) % curatedWallpapers.size
            wallpaperIndex = manualWallpaperIndex
            unsplashImageUrl = curatedWallpapers[wallpaperIndex]
            context?.let { ctx ->
                val prefs = ctx.getSharedPreferences("panda_browser_settings", Context.MODE_PRIVATE)
                prefs.edit()
                    .putInt("home_manual_wallpaper_index", manualWallpaperIndex)
                    .putInt("home_wallpaper_index", wallpaperIndex)
                    .apply()
            }
        }
    }

    fun refreshQuote(context: Context? = null) {
        if (updateFrequency == "EVERY_NEW_TAB") {
            newTabRotationCount = (newTabRotationCount + 1) % 100_000
        } else {
            manualQuoteIndex = (manualQuoteIndex + 1) % curatedQuotes.size
        }
        context?.let { ctx ->
            val prefs = ctx.getSharedPreferences("panda_browser_settings", Context.MODE_PRIVATE)
            prefs.edit()
                .putInt("home_new_tab_rotation", newTabRotationCount)
                .putInt("home_manual_quote_index", manualQuoteIndex)
                .commit()
        }
    }

    // User Quick Links
    val quickLinks = mutableStateListOf<QuickLinkItem>().apply {
        addAll(defaultQuickLinks)
    }

    fun addQuickLink(title: String, url: String, emoji: String = ""): Boolean {
        val cleanTitle = title.trim()
        val cleanUrl = url.trim()
        if (cleanTitle.isEmpty() || cleanUrl.isEmpty()) return false
        val formattedUrl = if (cleanUrl.startsWith("http://") || cleanUrl.startsWith("https://")) {
            cleanUrl
        } else {
            "https://$cleanUrl"
        }
        quickLinks.add(
            QuickLinkItem(
                title = cleanTitle,
                url = formattedUrl,
                iconEmoji = emoji
            )
        )
        return true
    }

    fun removeQuickLink(id: String) {
        quickLinks.removeAll { it.id == id }
    }

    fun resetQuickLinks() {
        quickLinks.clear()
        quickLinks.addAll(defaultQuickLinks)
    }

    /**
     * Curated minimalist daily quotes rotating deterministically by frequency or manual refresh.
     */
    fun getTodayQuote(hourKey: Int? = null, dayKey: Int? = null): Pair<String, String> {
        val idx = when (updateFrequency) {
            "HOURLY" -> {
                val hour = hourKey ?: run {
                    val cal = Calendar.getInstance()
                    (cal.get(Calendar.DAY_OF_YEAR) * 24) + cal.get(Calendar.HOUR_OF_DAY)
                }
                kotlin.math.abs(hour) % curatedQuotes.size
            }
            "DAILY" -> {
                val day = dayKey ?: Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
                kotlin.math.abs(day) % curatedQuotes.size
            }
            "MANUAL" -> {
                kotlin.math.abs(manualQuoteIndex) % curatedQuotes.size
            }
            else -> { // "EVERY_NEW_TAB"
                kotlin.math.abs(newTabRotationCount) % curatedQuotes.size
            }
        }
        return curatedQuotes[idx]
    }

    /**
     * Updates weather by geocoding user's specified city/location name using selected source (Open-Meteo or wttr.in).
     */
    suspend fun fetchWeatherForCity(cityName: String) {
        val cleanName = cityName.trim()
        if (cleanName.isBlank()) return
        isWeatherLoading = true
        withContext(Dispatchers.IO) {
            try {
                if (weatherSource == "wttr.in") {
                    fetchWttrWeather(cleanName)
                    return@withContext
                }

                // Default Open-Meteo
                val encodedCity = URLEncoder.encode(cleanName, "UTF-8")
                val geoUrl = "https://geocoding-api.open-meteo.com/v1/search?name=$encodedCity&count=1&language=en&format=json"
                val geoJson = httpGet(geoUrl)
                if (geoJson != null) {
                    val root = JSONObject(geoJson)
                    val results = root.optJSONArray("results")
                    if (results != null && results.length() > 0) {
                        val first = results.getJSONObject(0)
                        val lat = first.getDouble("latitude")
                        val lon = first.getDouble("longitude")
                        val resolvedName = first.optString("name", cleanName)

                        val forecastUrl = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current_weather=true"
                        val forecastJson = httpGet(forecastUrl)
                        if (forecastJson != null) {
                            val forecastRoot = JSONObject(forecastJson)
                            val current = forecastRoot.optJSONObject("current_weather")
                            if (current != null) {
                                val temp = current.getDouble("temperature")
                                val weatherCode = current.optInt("weathercode", 0)
                                val (condition, icon) = decodeWmoWeatherCode(weatherCode)

                                withContext(Dispatchers.Main) {
                                    weatherLocation = resolvedName
                                    weatherTemperature = "${temp.toInt()}°C"
                                    weatherCondition = condition
                                    weatherIcon = icon
                                }
                                return@withContext
                            }
                        }
                    }
                }
                // Fallback if not found or network offline
                withContext(Dispatchers.Main) {
                    weatherLocation = cleanName
                    weatherTemperature = "22°C"
                    weatherCondition = "Clear"
                    weatherIcon = "☀️"
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    weatherLocation = cleanName
                }
            } finally {
                withContext(Dispatchers.Main) {
                    isWeatherLoading = false
                }
            }
        }
    }

    private suspend fun fetchWttrWeather(cityName: String) {
        val encoded = URLEncoder.encode(cityName, "UTF-8")
        val wttrUrl = "https://wttr.in/$encoded?format=j1"
        val jsonStr = httpGet(wttrUrl)
        if (jsonStr != null) {
            try {
                val root = JSONObject(jsonStr)
                val currentArr = root.optJSONArray("current_condition")
                val nearestArr = root.optJSONArray("nearest_area")
                if (currentArr != null && currentArr.length() > 0) {
                    val curr = currentArr.getJSONObject(0)
                    val temp = curr.optString("temp_C", "22")
                    val descArr = curr.optJSONArray("weatherDesc")
                    val desc = if (descArr != null && descArr.length() > 0) {
                        descArr.getJSONObject(0).optString("value", "Clear")
                    } else "Clear"

                    var resolvedCity = cityName
                    if (nearestArr != null && nearestArr.length() > 0) {
                        val area = nearestArr.getJSONObject(0)
                        val areaNameArr = area.optJSONArray("areaName")
                        if (areaNameArr != null && areaNameArr.length() > 0) {
                            resolvedCity = areaNameArr.getJSONObject(0).optString("value", cityName)
                        }
                    }

                    val icon = when {
                        desc.contains("Sunny", ignoreCase = true) || desc.contains("Clear", ignoreCase = true) -> "☀️"
                        desc.contains("Partly", ignoreCase = true) -> "🌤️"
                        desc.contains("Cloud", ignoreCase = true) || desc.contains("Overcast", ignoreCase = true) -> "☁️"
                        desc.contains("Rain", ignoreCase = true) || desc.contains("Drizzle", ignoreCase = true) -> "🌧️"
                        desc.contains("Thunder", ignoreCase = true) -> "⛈️"
                        desc.contains("Snow", ignoreCase = true) -> "🌨️"
                        desc.contains("Fog", ignoreCase = true) || desc.contains("Mist", ignoreCase = true) -> "🌫️"
                        else -> "🌤️"
                    }

                    withContext(Dispatchers.Main) {
                        weatherLocation = resolvedCity
                        weatherTemperature = "${temp}°C"
                        weatherCondition = desc
                        weatherIcon = icon
                    }
                    return
                }
            } catch (_: Exception) {}
        }

        withContext(Dispatchers.Main) {
            weatherLocation = cityName
            weatherTemperature = "22°C"
            weatherCondition = "Clear"
            weatherIcon = "☀️"
        }
    }

    /**
     * Detects approximate location using device LocationManager and updates weather.
     * Checks if location permission is granted and device location (GPS/Network) is enabled.
     * If location is disabled or permission denied, does NOT guess via random cellular IP.
     * Instead, alerts user to turn on location or set city manually in settings.
     */
    suspend fun detectApproximateLocation(context: Context, showFeedback: Boolean = true): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val isGpsEnabled = lm?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true
        val isNetworkEnabled = lm?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true

        if (!hasPermission) {
            if (showFeedback) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        "Location permission is required to auto-detect weather. Please grant permission or set your city manually in settings.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            return false
        }

        if (!isGpsEnabled && !isNetworkEnabled) {
            if (showFeedback) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        "Device location is turned off. Please turn on Location in your phone settings to auto-detect weather.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            return false
        }

        isWeatherLoading = true
        return withContext(Dispatchers.IO) {
            try {
                var detectedCity: String? = null
                var detectedLat: Double? = null
                var detectedLon: Double? = null

                // 1. Try hardware/network LocationManager
                var loc: Location? = null
                if (lm != null) {
                    try {
                        loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                            ?: lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                            ?: lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
                    } catch (_: SecurityException) {}
                }

                if (loc != null) {
                    detectedLat = loc.latitude
                    detectedLon = loc.longitude

                    // Reverse geocode real city name via Android Geocoder
                    try {
                        val geocoder = Geocoder(context, Locale.getDefault())
                        val addresses = geocoder.getFromLocation(loc.latitude, loc.longitude, 1)
                        if (!addresses.isNullOrEmpty()) {
                            detectedCity = addresses[0].locality
                                ?: addresses[0].subAdminArea
                                ?: addresses[0].adminArea
                        }
                    } catch (_: Exception) {}

                    // Fallback reverse geocoder if system Geocoder has no backend
                    if (detectedCity.isNullOrBlank()) {
                        try {
                            val rGeoUrl = "https://api.bigdatacloud.net/data/reverse-geocode-client?latitude=${loc.latitude}&longitude=${loc.longitude}&localityLanguage=en"
                            val rGeoJson = httpGet(rGeoUrl)
                            if (rGeoJson != null) {
                                val rObj = JSONObject(rGeoJson)
                                val c = rObj.optString("city", "").ifBlank {
                                    rObj.optString("locality", "").ifBlank {
                                        rObj.optString("principalSubdivision", "")
                                    }
                                }
                                if (c.isNotBlank()) detectedCity = c
                            }
                        } catch (_: Exception) {}
                    }
                }

                // If GPS/network coordinates or city are missing, do NOT guess via cellular IP
                if (detectedCity.isNullOrBlank() && (detectedLat == null || detectedLon == null)) {
                    if (showFeedback) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                context,
                                "Could not get current location coordinates. Please turn on Location or set city manually.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                    return@withContext false
                }

                val finalCity = detectedCity?.trim().takeIf { !it.isNullOrBlank() && it != "Current Location" }
                    ?: weatherLocation.takeIf { it != "Current Location" }
                    ?: "New York"

                if (weatherSource == "wttr.in") {
                    fetchWttrWeather(finalCity)
                    saveWeatherLocation(context, finalCity)
                    return@withContext true
                }

                if (detectedLat != null && detectedLon != null) {
                    val forecastUrl = "https://api.open-meteo.com/v1/forecast?latitude=$detectedLat&longitude=$detectedLon&current_weather=true"
                    val forecastJson = httpGet(forecastUrl)
                    if (forecastJson != null) {
                        val forecastRoot = JSONObject(forecastJson)
                        val current = forecastRoot.optJSONObject("current_weather")
                        if (current != null) {
                            val temp = current.getDouble("temperature")
                            val weatherCode = current.optInt("weathercode", 0)
                            val (condition, icon) = decodeWmoWeatherCode(weatherCode)

                            withContext(Dispatchers.Main) {
                                weatherLocation = finalCity
                                weatherTemperature = "${temp.toInt()}°C"
                                weatherCondition = condition
                                weatherIcon = icon
                            }
                            saveWeatherLocation(context, finalCity)
                            return@withContext true
                        }
                    }
                }

                if (detectedCity != null) {
                    fetchWeatherForCity(detectedCity)
                    saveWeatherLocation(context, detectedCity)
                    return@withContext true
                }

                false
            } catch (_: Exception) {
                false
            } finally {
                withContext(Dispatchers.Main) {
                    isWeatherLoading = false
                }
            }
        }
    }

    fun saveWeatherLocation(context: Context, city: String) {
        if (city.isNotBlank() && city != "Current Location") {
            try {
                val prefs = context.getSharedPreferences("panda_browser_settings", Context.MODE_PRIVATE)
                prefs.edit().putString("home_weather_location", city).apply()
            } catch (_: Exception) {}
        }
    }

    private fun httpGet(urlString: String): String? {
        return try {
            val url = URL(urlString)
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 4000
            conn.readTimeout = 4000
            conn.requestMethod = "GET"
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else null
        } catch (_: Exception) {
            null
        }
    }

    private fun decodeWmoWeatherCode(code: Int): Pair<String, String> {
        return when (code) {
            0 -> "Clear Sky" to "☀️"
            1, 2 -> "Partly Cloudy" to "🌤️"
            3 -> "Overcast" to "☁️"
            45, 48 -> "Foggy" to "🌫️"
            51, 53, 55 -> "Drizzle" to "🌦️"
            61, 63, 65 -> "Rain" to "🌧️"
            71, 73, 75 -> "Snow" to "🌨️"
            80, 81, 82 -> "Rain Showers" to "🌧️"
            95, 96, 99 -> "Thunderstorm" to "⛈️"
            else -> "Fair" to "🌤️"
        }
    }

    companion object {
        val curatedWallpapers = listOf(
            "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1511497584788-87676104235f?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1441974231531-c6227db76b6e?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1426604966848-d7adac402bff?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1472214103451-9374bd1c798e?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1469474968028-56623f02e42e?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1519681393784-d120267933ba?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1470240731273-7821a6eeb6bd?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1498050108023-c5249f4df085?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1518495973542-4542c06a5843?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1509316975850-ff9c5deb0cd9?auto=format&fit=crop&w=1200&q=80"
        )

        val defaultQuickLinks = listOf(
            QuickLinkItem(title = "Google", url = "https://www.google.com", iconEmoji = "🔍"),
            QuickLinkItem(title = "YouTube", url = "https://www.youtube.com", iconEmoji = "▶️"),
            QuickLinkItem(title = "Wikipedia", url = "https://www.wikipedia.org", iconEmoji = "📚"),
            QuickLinkItem(title = "GitHub", url = "https://www.github.com", iconEmoji = "🐙"),
            QuickLinkItem(title = "Reddit", url = "https://www.reddit.com", iconEmoji = "💬")
        )

        val curatedQuotes = listOf(
            "Simplicity is the soul of efficiency." to "Austin Freeman",
            "The quieter you become, the more you are able to hear." to "Rumi",
            "Make it simple, but significant." to "Don Draper",
            "Focus on being productive instead of busy." to "Tim Ferriss",
            "Live in the sunshine, swim the sea, drink the wild air." to "Ralph Waldo Emerson",
            "Simplicity is prerequisite for reliability." to "Edsger Dijkstra",
            "Stay hungry, stay foolish." to "Steve Jobs",
            "Peace comes from within. Do not seek it without." to "Buddha",
            "Clutter is nothing more than postponed decisions." to "Barbara Hemphill",
            "Less is more." to "Ludwig Mies van der Rohe",
            "Adopt the pace of nature: her secret is patience." to "Ralph Waldo Emerson",
            "It always seems impossible until it's done." to "Nelson Mandela",
            "Act as if what you do makes a difference. It does." to "William James",
            "Happiness depends upon ourselves." to "Aristotle",
            "Turn your wounds into wisdom." to "Oprah Winfrey",
            "Change your thoughts and you change your world." to "Norman Vincent Peale",
            "Everything you can imagine is real." to "Pablo Picasso",
            "Whatever you are, be a good one." to "Abraham Lincoln",
            "Do what you can, with what you have, where you are." to "Theodore Roosevelt",
            "The best way out is always through." to "Robert Frost"
        )
    }
}
