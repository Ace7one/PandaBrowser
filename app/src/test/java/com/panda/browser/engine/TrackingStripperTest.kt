package com.panda.browser.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class TrackingStripperTest {

    @Test
    fun testStripMarketingAndSocialTrackingParameters() {
        val input = "https://example.com/article?title=news&fbclid=IwAR123&utm_source=twitter&utm_medium=social#section"
        val expected = "https://example.com/article?title=news#section"
        assertEquals(expected, TrackingStripper.stripTrackingParameters(input))
    }

    @Test
    fun testStripGoogleAndAdClickIds() {
        val input = "https://shop.com/product?id=992&gclid=Cj0KCQiA&gclsrc=aw.ds&dclid=12345"
        val expected = "https://shop.com/product?id=992"
        assertEquals(expected, TrackingStripper.stripTrackingParameters(input))
    }

    @Test
    fun testPreserveLegitimateParameters() {
        val input = "https://www.google.com/search?q=kotlin+coroutines&hl=en&page=2"
        assertEquals(input, TrackingStripper.stripTrackingParameters(input))
    }

    @Test
    fun testUrlWithoutQueryParameters() {
        val input = "https://wikipedia.org/wiki/Android"
        assertEquals(input, TrackingStripper.stripTrackingParameters(input))
    }

    @Test
    fun testStripAllParamsWhenAllAreTrackers() {
        val input = "https://tracker.com/landing?utm_source=newsletter&utm_campaign=winter_sale"
        val expected = "https://tracker.com/landing"
        assertEquals(expected, TrackingStripper.stripTrackingParameters(input))
    }
}
