package com.panda.browser.engine

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkFilterTest {

    @Test
    fun testDefaultFilterBlocking() {
        // Tracker URLs
        assertTrue(NetworkFilter.shouldBlockRequest("https://pagead2.googlesyndication.com/pagead/js/adsbygoogle.js"))
        assertTrue(NetworkFilter.shouldBlockRequest("https://connect.facebook.net/en_US/fbevents.js"))
        assertTrue(NetworkFilter.shouldBlockRequest("https://secure.adnxs.com/seg?add=1"))
        assertTrue(NetworkFilter.shouldBlockRequest("https://c.amazon-adsystem.com/aax2/apstag.js"))
        assertTrue(NetworkFilter.shouldBlockRequest("https://static.hotjar.com/c/hotjar-123.js"))

        // Legitimate URLs
        assertFalse(NetworkFilter.shouldBlockRequest("https://browserbench.org/Speedometer3.0/"))
        assertFalse(NetworkFilter.shouldBlockRequest("https://duckduckgo.com/?q=kotlin"))
        assertFalse(NetworkFilter.shouldBlockRequest("https://en.wikipedia.org/wiki/Main_Page"))
        assertFalse(NetworkFilter.shouldBlockRequest("https://github.com/"))
    }

    @Test
    fun testDynamicRuleAddition() {
        assertFalse(NetworkFilter.shouldBlockRequest("https://custom-tracking-host.org/pixel.gif"))
        NetworkFilter.addBlockedDomain("custom-tracking-host.org")
        assertTrue(NetworkFilter.shouldBlockRequest("https://custom-tracking-host.org/pixel.gif"))
        assertTrue(NetworkFilter.shouldBlockRequest("https://sub.custom-tracking-host.org/pixel.gif"))
    }

    @Test
    fun testTrackingPreventionTiers() {
        // Hotjar is a session recorder / fingerprinter, blocked on all tiers
        assertTrue(NetworkFilter.shouldBlockRequest("https://static.hotjar.com/hotjar.js", com.panda.browser.data.TrackingPreventionLevel.BASIC))
        assertTrue(NetworkFilter.shouldBlockRequest("https://static.hotjar.com/hotjar.js", com.panda.browser.data.TrackingPreventionLevel.BALANCED))
        assertTrue(NetworkFilter.shouldBlockRequest("https://static.hotjar.com/hotjar.js", com.panda.browser.data.TrackingPreventionLevel.STRICT))

        // Google Ads is blocked in Balanced and Strict
        assertTrue(NetworkFilter.shouldBlockRequest("https://pagead2.googlesyndication.com/ads.js", com.panda.browser.data.TrackingPreventionLevel.BALANCED))
        assertTrue(NetworkFilter.shouldBlockRequest("https://pagead2.googlesyndication.com/ads.js", com.panda.browser.data.TrackingPreventionLevel.STRICT))

        // Legitimate site is never blocked on any tier
        assertFalse(NetworkFilter.shouldBlockRequest("https://duckduckgo.com/", com.panda.browser.data.TrackingPreventionLevel.STRICT))
    }
}
