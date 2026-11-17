package com.panda.browser.data

import android.os.Bundle
import java.util.UUID

/**
 * Model representing an open browser tab with state preservation.
 */
data class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val url: String = "https://duckduckgo.com",
    val title: String = "Home",
    val loadProgress: Int = 0,
    val blockedCount: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val savedState: Bundle? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false,
    val isFrozen: Boolean = false
)
