package com.panda.browser.data

import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
    var unsplashImageUrl by mutableStateOf(
        "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=1200&q=80"
    )

    fun getEffectiveWallpaperUrl(): String {
        val custom = customWallpaperUrl.trim()
        return if (custom.isNotBlank()) custom else unsplashImageUrl
    }

    fun refreshWallpaper() {
        wallpaperIndex = (wallpaperIndex + 1) % curatedWallpapers.size
        unsplashImageUrl = curatedWallpapers[wallpaperIndex]
    }

    private var manualQuoteIndex by mutableStateOf<Int?>(null)

    fun refreshQuote() {
        val current = manualQuoteIndex ?: Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        manualQuoteIndex = (current + 1) % curatedQuotes.size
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
     * Curated minimalist daily quotes rotating deterministically by day of the year or manual refresh.
     */
    fun getTodayQuote(): Pair<String, String> {
        val idx = manualQuoteIndex ?: (Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % curatedQuotes.size)
        return curatedQuotes[idx % curatedQuotes.size]
    }

    /**
     * Updates weather by geocoding user's specified city/location name using Open-Meteo.
     */
    suspend fun fetchWeatherForCity(cityName: String) {
        val cleanName = cityName.trim()
        if (cleanName.isBlank()) return
        isWeatherLoading = true
        withContext(Dispatchers.IO) {
            try {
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

                        // Now fetch current weather from Open-Meteo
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

    /**
     * Detects approximate location using device LocationManager and updates weather.
     */
    suspend fun detectApproximateLocation(context: Context) {
        isWeatherLoading = true
        withContext(Dispatchers.IO) {
            try {
                val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                var loc: Location? = null
                if (lm != null) {
                    try {
                        loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                            ?: lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                            ?: lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
                    } catch (_: SecurityException) {}
                }

                if (loc != null) {
                    val lat = loc.latitude
                    val lon = loc.longitude

                    // Reverse geocode city name
                    var cityName = "Local Area"
                    try {
                        val geocoder = Geocoder(context, Locale.getDefault())
                        val addresses = geocoder.getFromLocation(lat, lon, 1)
                        if (!addresses.isNullOrEmpty()) {
                            cityName = addresses[0].locality
                                ?: addresses[0].subAdminArea
                                ?: addresses[0].adminArea
                                ?: "Local Area"
                        }
                    } catch (_: Exception) {}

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
                                weatherLocation = cityName
                                weatherTemperature = "${temp.toInt()}°C"
                                weatherCondition = condition
                                weatherIcon = icon
                            }
                            return@withContext
                        }
                    }
                }

                // If location is unavailable
                withContext(Dispatchers.Main) {
                    weatherLocation = "Local Area"
                    weatherTemperature = "23°C"
                    weatherCondition = "Partly Cloudy"
                    weatherIcon = "⛅"
                }
            } catch (_: Exception) {
            } finally {
                withContext(Dispatchers.Main) {
                    isWeatherLoading = false
                }
            }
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
            "https://images.unsplash.com/photo-1472214103451-9374bd1c798e?auto=format&fit=crop&w=1200&q=80"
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
            "Less is more." to "Ludwig Mies van der Rohe"
        )
    }
}
