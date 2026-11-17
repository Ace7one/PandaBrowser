package com.panda.browser.engine

import android.webkit.WebResourceResponse
import androidx.compose.runtime.mutableStateListOf
import com.panda.browser.data.TrackingPreventionLevel
import java.io.ByteArrayInputStream

data class BlockedTrackerItem(
    val domain: String,
    val url: String,
    val timestamp: Long = System.currentTimeMillis(),
    val category: String = "Ad & Tracking Network"
)

/**
 * Socket-level network filter for zero DOM-injection ad & tracker blocking.
 *
 * Uses Reverse Domain Tries with O(k) lookup time (k = domain segments),
 * supporting Basic, Balanced (default), and Strict tracking prevention tiers.
 */
object NetworkFilter {

    private val basicTrie = DomainTrie()
    private val balancedTrie = DomainTrie()
    private val strictTrie = DomainTrie()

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
            "aax.amazon-adsystem.com",
            "amazon-adsystem.com",
            "an.yandex.ru",
            "mc.yandex.ru"
        )

        basicTrie.insertAll(basicRules)
        balancedTrie.insertAll(balancedRules)
        strictTrie.insertAll(strictRules)
    }

    val totalRules: Int
        get() = balancedTrie.ruleCount

    fun addBlockedDomain(domain: String) {
        balancedTrie.insert(domain)
        strictTrie.insert(domain)
    }

    fun addBlockedDomains(domains: Iterable<String>) {
        balancedTrie.insertAll(domains)
        strictTrie.insertAll(domains)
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
     * Determines whether a request should be intercepted and dropped based on
     * the configured TrackingPreventionLevel.
     */
    fun shouldBlockRequest(url: String, level: TrackingPreventionLevel = TrackingPreventionLevel.BALANCED): Boolean {
        val host = extractHost(url) ?: return false

        // Fast-path: YouTube ad networks and stats beacons
        if (host.endsWith("youtube.com") || host == "youtube.com") {
            val path = url.substringAfter("://").substringAfter("/", "")
            if (path.startsWith("pagead") ||
                path.startsWith("api/stats/ads")) {
                return true
            }
        }

        // Subdomain ad networks
        if (host.contains("googleads") || host.contains("doubleclick") || host.contains("googlesyndication")) {
            return true
        }

        return when (level) {
            TrackingPreventionLevel.BASIC -> basicTrie.isBlocked(host)
            TrackingPreventionLevel.BALANCED -> balancedTrie.isBlocked(host)
            TrackingPreventionLevel.STRICT -> strictTrie.isBlocked(host)
        }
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
     * Returns an empty HTTP 200 response backed by a pre-allocated stream,
     * dropping the payload without network latency or DOM alteration.
     */
    fun createEmptyResponse(): WebResourceResponse {
        return WebResourceResponse("text/plain", "UTF-8", ByteArrayInputStream(ByteArray(0)))
    }
}
