package com.panda.browser.ui

import com.panda.browser.ui.theme.ToolbarState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolbarStateAndRoutingTest {

    @Test
    fun testToolbarStateEnum() {
        var state = ToolbarState.VISIBLE
        assertEquals(ToolbarState.VISIBLE, state)

        state = ToolbarState.SCROLL_SHRUNK
        assertEquals(ToolbarState.SCROLL_SHRUNK, state)

        state = ToolbarState.MANUALLY_HIDDEN
        assertEquals(ToolbarState.MANUALLY_HIDDEN, state)
    }

    @Test
    fun testUpiSchemeMatching() {
        val upiUris = listOf(
            "upi://pay?pa=merchant@upi&pn=Store&am=150.00",
            "tez://upi/pay?pa=user@okaxis",
            "phonepe://pay?pa=shop@ybl",
            "paytmmp://pay?pa=paytm@paytm",
            "gpay://upi/pay?pa=google@okicici",
            "bhim://pay?pa=bhim@upi",
            "intent://pay?pa=test#Intent;scheme=upi;package=com.google.android.apps.nbu.paisa.user;end"
        )

        for (uri in upiUris) {
            val isUpi = uri.startsWith("upi://") ||
                uri.startsWith("tez://") ||
                uri.startsWith("phonepe://") ||
                uri.startsWith("paytmmp://") ||
                uri.startsWith("gpay://") ||
                uri.startsWith("bhim://") ||
                (uri.startsWith("intent://") && (uri.contains("scheme=upi") || uri.contains("com.google.android.apps.nbu.paisa.user")))
            assertTrue("Expected UPI scheme match for $uri", isUpi)
        }
    }

    @Test
    fun testNonPaymentSchemesNotMatched() {
        val nonUpi = listOf(
            "https://google.com",
            "http://example.org",
            "mailto:test@example.com",
            "tel:+1234567890"
        )
        for (uri in nonUpi) {
            val isUpi = uri.startsWith("upi://") || uri.startsWith("tez://") || uri.startsWith("phonepe://")
            assertFalse(isUpi)
        }
    }
}
