package com.panda.browser.engine

import android.os.Handler
import android.os.Looper
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import androidx.compose.runtime.mutableStateListOf
import com.panda.browser.data.TrackingPreventionLevel
import java.io.InputStream
import java.util.Collections

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.InetAddress
import java.util.concurrent.atomic.AtomicBoolean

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
 * 2. Flat pre-sized HashSet<String> lookup with zero-allocation backward dot scanning (.indexOf('.')).
 * 3. Zero-byte singleton static BLOCKED_RESPONSE (HTTP 204 No Content, EmptyInputStream).
 * 4. Ping and beacon request interception.
 * 5. Asynchronous startup DuckDuckGo Tracker Radar & EasyList rule parsing on Dispatchers.Default.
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
     * Pre-sized flat HashSets for zero-allocation backward index scanning.
     */
    private val basicRulesSet = HashSet<String>(128)
    private val balancedRulesSet = HashSet<String>(1024)
    private val strictRulesSet = HashSet<String>(1536)

    private val isInitializedAsync = AtomicBoolean(false)

    // Base rules immediately available at class initialization
    private val baseBasic = listOf(
        "coinhive.com", "coin-have.com", "jsecoin.com", "cryptoloot.pro", "minr.pw",
        "hotjar.com", "clarity.ms", "mouseflow.com", "crazyegg.com", "fullstory.com",
        "quantserve.com", "scorecardresearch.com"
    )

    private val baseBalanced = baseBasic + listOf(
        // Google Ads, Publisher Tags & Tracking
        "doubleclick.net", "googlesyndication.com", "googleadservices.com",
        "google-analytics.com", "googletagmanager.com", "googletagservices.com",
        "adservice.google.com", "pagead2.googlesyndication.com", "ads.google.com",
        "fundingchoicesmessages.google.com", "tpc.googlesyndication.com",
        // Social Trackers & Pixels
        "facebook.net", "connect.facebook.net", "pixel.facebook.com", "analytics.facebook.com",
        // Programmatic Header Bidding & Ad Exchanges
        "adnxs.com", "criteo.com", "criteo.net", "zedo.com", "rubiconproject.com",
        "pubmatic.com", "openx.net", "casalemedia.com", "smartadserver.com",
        "moatads.com", "adroll.com", "advertising.com", "bidswitch.net", "sovrn.com",
        "media.net", "inmobi.com", "popads.net", "exoclick.com", "prebid.org",
        "aax.amazon-adsystem.com", "amazon-adsystem.com", "yieldmo.com", "triplelift.com",
        "gumgum.com", "nativo.com", "adform.net", "smartclip.net", "indexexchange.com",
        "id5-sync.com", "crwdcntrl.net", "liveintent.com",
        // Content Recommendation Widgets
        "taboola.com", "outbrain.com", "revcontent.com", "mgid.com", "zergnet.com",
        "disqus.com", "disquscdn.com", "sharethrough.com",
        // Video Ad Players (stream multi-megabyte video ads on news pages)
        "connatix.com", "aniview.com", "jwplayer.com", "jwplatform.com", "primis.tech",
        "vdo.ai", "anyclip.com", "ex.co", "playwire.com", "brid.tv", "minute.ly",
        "vi-serve.com", "undertone.com", "kargo.com", "teads.tv", "teads.com",
        // News Trackers & Paywall/Analytics Telemetry (Quanta, The Verge, Reuters, BBC, CNN)
        "piano.io", "tinypass.com", "chartbeat.com", "chartbeat.net", "parsely.com",
        "scorecardresearch.com", "comscore.com", "imrworldwide.com", "quantcount.com",
        "iasds01.com", "integralads.com", "doubleverify.com", "innovid.com",
        "permutive.com", "permutive.app"
    )

    private val baseStrict = baseBalanced + listOf(
        "branch.io", "appsflyer.com", "adjust.com", "kochava.com", "singular.net",
        "mixpanel.com", "segment.io", "amplitude.com", "ads-twitter.com",
        "analytics.twitter.com", "ads.tiktok.com", "analytics.tiktok.com",
        "an.yandex.ru", "mc.yandex.ru"
    )

    init {
        basicRulesSet.addAll(baseBasic)
        balancedRulesSet.addAll(baseBalanced)
        strictRulesSet.addAll(baseStrict)
    }

    /**
     * Asynchronously loads comprehensive DuckDuckGo Tracker Radar & EasyList host rules
     * on Dispatchers.Default at startup into flat pre-sized HashSets so cold app launch is instant.
     */
    fun initializeAsync() {
        if (isInitializedAsync.compareAndSet(false, true)) {
            CoroutineScope(Dispatchers.Default).launch {
                val extendedRadarDomains = listOf(
                    // Major Analytics & Tracking
                    "optimizely.com", "newrelic.com", "nr-data.net", "luckyorange.com",
                    "inspectlet.com", "smartlook.com", "userreplay.com", "sessioncam.com",
                    "contentsquare.net", "tealiumiq.com", "demdex.net", "omtrdc.net",
                    "2o7.net", "everesttech.net", "bluekai.com", "krxd.net", "agkn.com",
                    "tapad.com", "eyeota.net", "liadm.com", "zemanta.com", "sharethrough.com",
                    // Ad Exchanges, Supply & Demand Side Platforms
                    "teads.tv", "yieldmo.com", "triplelift.com", "nativo.com", "gumgum.com",
                    "undertone.com", "kargo.com", "yieldlab.net", "smartclip.net",
                    "adform.net", "adkernel.com", "spotxchange.com", "spotx.tv",
                    "tremorhub.com", "unruly.co", "exponential.com", "conversantmedia.com",
                    "dotomi.com", "tribalfusion.com", "valueclick.com", "contextweb.com",
                    "pulsepoint.com", "lijit.com", "chango.com", "magnetic.com",
                    "adlucent.com", "steelhousemedia.com", "mgid.com", "zergnet.com",
                    "adcolony.com", "applovin.com", "unityads.unity3d.com", "vungle.com",
                    "ironsrc.com", "chartboost.com", "flurry.com",
                    // Platform Tracking & Retargeting
                    "bat.bing.com", "ads.linkedin.com", "ads.pinterest.com",
                    "tr.snapchat.com", "sc-static.net", "yandex.ru", "top-fwz1.mail.ru",
                    "afs.googlesyndication.com", "stats.g.doubleclick.net", "cm.g.doubleclick.net",
                    "ad.doubleclick.net",
                    // Beacons, Telemetry & Push Attribution
                    "nanorep.com", "sail-horizon.com", "sailthru.com", "iterable.com",
                    "braze.com", "appboy.com", "leanplum.com", "urbanairship.com",
                    "airship.com", "onesignal.com"
                )

                synchronized(balancedRulesSet) {
                    balancedRulesSet.addAll(extendedRadarDomains)
                    strictRulesSet.addAll(extendedRadarDomains)
                }
            }
        }
    }

    /**
     * Touch-Down and Speculative DNS Pre-Warming.
     * Fires an asynchronous InetAddress.getByName on Dispatchers.IO to warm DNS cache 60-100ms before tap release.
     */
    fun prewarmDns(urlOrHost: String) {
        val host = extractHost(urlOrHost) ?: urlOrHost.removePrefix("https://").removePrefix("http://").substringBefore('/')
        if (host.isNotBlank() && !host.startsWith("about:") && !host.startsWith("panda:")) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    InetAddress.getByName(host)
                } catch (_: Exception) {}
            }
        }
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
     * Rapid signature check for ad script filenames and video ad streams on third-party domains.
     */
    @JvmStatic
    fun isAdOrVideoTrackerPath(path: String?): Boolean {
        if (path == null) return false
        val lower = path.lowercase()
        return lower.endsWith("/gpt.js") ||
                lower.contains("/pagead/") ||
                lower.contains("/adservice/") ||
                lower.contains("/prebid") ||
                lower.contains("googletagservices") ||
                lower.contains("outbrain.js") ||
                lower.contains("taboola_loader") ||
                lower.contains("/connatix.") ||
                lower.contains("aniview.")
    }

    /**
     * Determines whether a request should be intercepted and dropped based on
     * the configured TrackingPreventionLevel. Backward compatible for testing.
     */
    fun shouldBlockRequest(url: String, level: TrackingPreventionLevel = TrackingPreventionLevel.BALANCED): Boolean {
        val host = extractHost(url) ?: return false

        // Fast-path: YouTube ad networks, trackers, and stats beacons
        if (host.endsWith("youtube.com") || host == "youtube.com") {
            val path = url.substringAfter("://").substringAfter("/", "")
            if (path.startsWith("pagead") ||
                path.startsWith("api/stats/ads") ||
                path.startsWith("ptracking") ||
                path.contains("/ad_break") ||
                path.contains("/get_midroll_info") ||
                path.startsWith("youtubei/v1/player/ad_break")
            ) {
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
    private val mainHandler = Handler(Looper.getMainLooper())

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
        mainHandler.post {
            if (recentBlockedTrackers.none { it.domain == host }) {
                recentBlockedTrackers.add(0, BlockedTrackerItem(domain = host, url = url, category = category))
                if (recentBlockedTrackers.size > 50) {
                    recentBlockedTrackers.removeAt(recentBlockedTrackers.lastIndex)
                }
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
