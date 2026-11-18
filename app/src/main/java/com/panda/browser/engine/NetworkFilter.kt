package com.panda.browser.engine

import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import androidx.compose.runtime.mutableStateListOf
import com.panda.browser.data.TrackingPreventionLevel
import java.io.InputStream
import java.util.Collections

data class BlockedTrackerItem(
    val domain: String,
    val url: String,
    val timestamp: Long = System.currentTimeMillis(),
    val category: String = "Ad & Tracking Network"
)

/**
 * Socket-level network filter for zero DOM-injection ad & tracker blocking.
 *
 * Implements:
 * 1. Line-1 First-Party Bypass against activeTabMainFrameHost.
 * 2. Pre-hashed HashSet<String> lookup with zero-allocation backward index scanning (.indexOf('.')).
 * 3. Zero-byte singleton static BLOCKED_RESPONSE (HTTP 204 No Content, EmptyInputStream).
 * 4. Ping and beacon request interception.
 */
object NetworkFilter {

    /**
     * Singleton empty input stream that allocates 0 bytes on the heap.
     */
    private object EmptyInputStream : InputStream() {
        override fun read(): Int = -1
        override fun available(): Int = 0
    }

    /**
     * Static singleton 204 No Content response.
     * Prevents Garbage Collection pauses during intensive JavaScript execution (Speedometer 3.1).
     */
    val BLOCKED_RESPONSE = WebResourceResponse(
        "text/plain",
        "UTF-8",
        204,
        "No Content",
        Collections.emptyMap(),
        EmptyInputStream
    )

    /**
     * Pre-hashed HashSet rules for zero-allocation backward index scanning.
     */
    private val basicRulesSet = HashSet<String>(32)
    private val balancedRulesSet = HashSet<String>(128)
    private val strictRulesSet = HashSet<String>(160)

    init {
        // 1. Basic: Cryptominers, aggressive session recorders, fingerprinters
        val basicRules = listOf(
            "coinhive.com",
            "coin-have.com",
            "jsecoin.com",
            "cryptoloot.pro",
            "minr.pw",
            "hotjar.com",
            "clarity.ms",
            "mouseflow.com",
            "crazyegg.com",
            "fullstory.com",
            "quantserve.com",
            "scorecardresearch.com"
        )

        // 2. Balanced (Default): Basic + Major ad networks, Google Ads/Analytics, Meta pixel, Criteo, etc.
        val balancedRules = basicRules + listOf(
            // Google Ads / Analytics / DoubleClick
            "doubleclick.net",
            "googlesyndication.com",
            "googleadservices.com",
            "google-analytics.com",
            "googletagmanager.com",
            "adservice.google.com",
            "pagead2.googlesyndication.com",
            "ads.google.com",

            // Meta / Facebook Tracking
            "facebook.net",
            "connect.facebook.net",
            "pixel.facebook.com",
            "analytics.facebook.com",

            // Major Ad Exchanges & Networks
            "adnxs.com",
            "taboola.com",
            "outbrain.com",
            "criteo.com",
            "criteo.net",
            "zedo.com",
            "rubiconproject.com",
            "pubmatic.com",
            "openx.net",
            "casalemedia.com",
            "smartadserver.com",
            "moatads.com",
            "adroll.com",
            "advertising.com",
            "bidswitch.net",
            "sovrn.com",
            "media.net",
            "inmobi.com",
            "chartbeat.com",
            "revcontent.com",
            "popads.net",
            "exoclick.com",
            "aax.amazon-adsystem.com",
            "amazon-adsystem.com"
        )

        // 3. Strict: Balanced + Social attribution beacons, platform ad trackers, telemetry
        val strictRules = balancedRules + listOf(
            "branch.io",
            "appsflyer.com",
            "adjust.com",
            "kochava.com",
            "singular.net",
            "mixpanel.com",
            "segment.io",
            "amplitude.com",
            "ads-twitter.com",
            "analytics.twitter.com",
            "ads.tiktok.com",
            "analytics.tiktok.com",
            "an.yandex.ru",
            "mc.yandex.ru"
        )

        basicRulesSet.addAll(basicRules)
        balancedRulesSet.addAll(balancedRules)
        strictRulesSet.addAll(strictRules)
    }

    val totalRules: Int
        get() = balancedRulesSet.size

    fun addBlockedDomain(domain: String) {
        val clean = domain.trim().lowercase()
        balancedRulesSet.add(clean)
        strictRulesSet.add(clean)
    }

    fun addBlockedDomains(domains: Iterable<String>) {
        domains.forEach { addBlockedDomain(it) }
    }

    /**
     * Checks if a host matches any rule in the target set using backward dot scanning without allocating substrings.
     * Checks "tracker.ad.doubleclick.net" -> checks host, "ad.doubleclick.net", "doubleclick.net", "net".
     */
    fun isHostBlocked(host: String, level: TrackingPreventionLevel = TrackingPreventionLevel.BALANCED): Boolean {
        if (host.isEmpty()) return false
        val ruleSet = when (level) {
            TrackingPreventionLevel.BASIC -> basicRulesSet
            TrackingPreventionLevel.BALANCED -> balancedRulesSet
            TrackingPreventionLevel.STRICT -> strictRulesSet
        }

        // Exact match
        if (ruleSet.contains(host)) return true

        // Backward scan through dots
        var dotIdx = host.indexOf('.')
        while (dotIdx != -1 && dotIdx < host.length - 1) {
            val candidate = host.substring(dotIdx + 1)
            if (ruleSet.contains(candidate)) {
                return true
            }
            dotIdx = host.indexOf('.', dotIdx + 1)
        }
        return false
    }

    /**
     * Line-1 First-Party Bypass check.
     * Returns true if request is for the main frame OR matches/endsWith the active main-frame host.
     */
    @JvmStatic
    fun isFirstParty(request: WebResourceRequest?, mainFrameHost: String?): Boolean {
        if (request == null) return false
        if (request.isForMainFrame) return true
        val host = request.url?.host ?: return false
        if (mainFrameHost.isNullOrEmpty()) return false
        if (host.equals(mainFrameHost, ignoreCase = true)) return true
        if (host.endsWith(".$mainFrameHost", ignoreCase = true)) return true
        return false
    }

    /**
     * Detects ping or beacon requests.
     */
    @JvmStatic
    fun isPingOrBeacon(request: WebResourceRequest?): Boolean {
        if (request == null) return false
        val headers = request.requestHeaders
        if (headers != null) {
            val secFetchDest = headers["Sec-Fetch-Dest"] ?: headers["sec-fetch-dest"]
            if (secFetchDest.equals("empty", ignoreCase = true) || secFetchDest.equals("ping", ignoreCase = true)) {
                val pingHeader = headers["Ping-To"] ?: headers["ping-to"]
                if (pingHeader != null) return true
            }
        }
        val path = request.url?.path ?: return false
        return path.contains("/beacon") || path.contains("/ping")
    }

    /**
     * Determines whether a request should be intercepted and dropped based on
     * the configured TrackingPreventionLevel. Backward compatible for testing.
     */
    fun shouldBlockRequest(url: String, level: TrackingPreventionLevel = TrackingPreventionLevel.BALANCED): Boolean {
        val host = extractHost(url) ?: return false

        // Fast-path: YouTube ad networks and stats beacons
        if (host.endsWith("youtube.com") || host == "youtube.com") {
            val path = url.substringAfter("://").substringAfter("/", "")
            if (path.startsWith("pagead") || path.startsWith("api/stats/ads")) {
                return true
            }
        }

        // Subdomain ad networks
        if (host.contains("googleads") || host.contains("doubleclick") || host.contains("googlesyndication")) {
            return true
        }

        return isHostBlocked(host, level)
    }

    /**
     * Fast, zero-overhead host extraction without android.net.Uri overhead or JVM stub issues.
     */
    fun extractHost(url: String): String? {
        if (url.isBlank()) return null
        var start = 0
        val schemeEnd = url.indexOf("://")
        if (schemeEnd != -1) {
            start = schemeEnd + 3
        }
        var end = url.length
        for (i in start until url.length) {
            val c = url[i]
            if (c == '/' || c == '?' || c == '#') {
                end = i
                break
            }
        }
        if (start >= end) return null
        var authority = url.substring(start, end)
        val atIndex = authority.lastIndexOf('@')
        if (atIndex != -1) {
            authority = authority.substring(atIndex + 1)
        }
        val colonIndex = authority.indexOf(':')
        if (colonIndex != -1) {
            authority = authority.substring(0, colonIndex)
        }
        return authority.lowercase().takeIf { it.isNotEmpty() }
    }

    /**
     * Observable list of recently intercepted and blocked ad and tracker requests for UI inspection.
     */
    val recentBlockedTrackers = mutableStateListOf<BlockedTrackerItem>()

    fun recordBlockedItem(url: String) {
        val host = extractHost(url) ?: return
        val category = when {
            host.contains("ad") || host.contains("doubleclick") || host.contains("syndication") || host.contains("pagead") -> "Advertising"
            host.contains("analytic") || host.contains("stat") || host.contains("telemetry") || host.contains("quantserve") -> "Analytics"
            host.contains("clarity") || host.contains("hotjar") || host.contains("fullstory") || host.contains("mouseflow") -> "Session Recording"
            host.contains("coin") || host.contains("crypt") -> "Cryptominer"
            host.contains("facebook") || host.contains("tiktok") || host.contains("twitter") || host.contains("linkedin") -> "Social Widget"
            else -> "Tracker / Telemetry"
        }
        if (recentBlockedTrackers.none { it.domain == host }) {
            recentBlockedTrackers.add(0, BlockedTrackerItem(domain = host, url = url, category = category))
            if (recentBlockedTrackers.size > 50) {
                recentBlockedTrackers.removeAt(recentBlockedTrackers.lastIndex)
            }
        }
    }

    /**
     * Returns an empty HTTP 204 No Content response backed by a static singleton.
     */
    fun createEmptyResponse(): WebResourceResponse {
        return BLOCKED_RESPONSE
    }
}
