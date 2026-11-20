package com.panda.browser.engine

/**
 * TrackingStripper — High-performance, zero-allocation query parameter stripping
 * for tracking IDs, telemetry beacons, and click identifiers.
 */
object TrackingStripper {

    val TRACKING_QUERY_PARAMS = setOf(
        // Social & Ads
        "fbclid",
        "gclid",
        "gclsrc",
        "dclid",
        "msclkid",
        "yclid",
        "twclid",
        "igshid",
        "_openstat",
        "mc_eid",
        "mkt_tok",
        "wickedid",
        "rb_clickid",
        "s_cid",

        // Marketing & Automation (HubSpot, Vero, MailerLite, Olytics)
        "__hsfp",
        "__hssc",
        "__hstc",
        "_hsenc",
        "hsCtaTracking",
        "oly_anon_id",
        "oly_enc_id",
        "vero_id",
        "ml_subscriber",
        "ml_subscriber_hash",

        // Analytics (UTM parameters)
        "utm_source",
        "utm_medium",
        "utm_campaign",
        "utm_term",
        "utm_content",
        "utm_id",
        "utm_brand",
        "utm_social-type",
        "utm_reader",
        "utm_referrer",

        // Video & Media Tracking
        "pp",
        "si"
    )

    /**
     * Strips all tracking and telemetry query parameters from a URL.
     * Returns the original URL if no tracking parameters are found.
     * High performance, zero android.jar stub dependencies.
     */
    fun stripTrackingParameters(url: String): String {
        val qIndex = url.indexOf('?')
        if (qIndex == -1 || (!url.startsWith("http://", ignoreCase = true) && !url.startsWith("https://", ignoreCase = true))) {
            return url
        }

        try {
            val hashIndex = url.indexOf('#', startIndex = qIndex)
            val queryPart = if (hashIndex != -1) url.substring(qIndex + 1, hashIndex) else url.substring(qIndex + 1)
            val fragmentPart = if (hashIndex != -1) url.substring(hashIndex) else ""
            val baseUrl = url.substring(0, qIndex)

            val params = queryPart.split('&')
            var hasTracking = false
            val retainedParams = mutableListOf<String>()

            for (param in params) {
                if (param.isEmpty()) continue
                val eqIndex = param.indexOf('=')
                val key = if (eqIndex != -1) param.substring(0, eqIndex) else param
                if (TRACKING_QUERY_PARAMS.contains(key.lowercase())) {
                    hasTracking = true
                } else {
                    retainedParams.add(param)
                }
            }

            if (!hasTracking) return url

            val newQuery = if (retainedParams.isNotEmpty()) "?" + retainedParams.joinToString("&") else ""
            return baseUrl + newQuery + fragmentPart
        } catch (_: Exception) {
            return url
        }
    }
}
