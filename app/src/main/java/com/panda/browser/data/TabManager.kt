package com.panda.browser.data

import android.content.Context
import android.os.Bundle
import android.webkit.WebView
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject

/**
 * Manages the multi-tab state, tab switching, and WebView lifecycle pool.
 * Implements silent automatic LRU tab freezing and spare pre-warming based on DevicePerformanceManager.
 */
class TabManager(initialHomeUrl: String = "panda://home") {

    var defaultHomeUrl: String = initialHomeUrl

    var onTabCreatedListener: (() -> Unit)? = null

    val tabs = mutableStateListOf<BrowserTab>()
    val archivedTabs = mutableStateListOf<BrowserTab>()

    var activeTabId by mutableStateOf("")
        private set

    // In-memory pool of active WebViews
    private val webViewPool = mutableMapOf<String, WebView>()

    // Access order tracking for LRU eviction/freezing
    private val accessOrder = mutableListOf<String>()

    init {
        val initialTab = BrowserTab(
            url = defaultHomeUrl,
            title = "Home"
        )
        tabs.add(initialTab)
        activeTabId = initialTab.id
        accessOrder.add(initialTab.id)
    }

    val activeTab: BrowserTab?
        get() = tabs.find { it.id == activeTabId }

    fun selectTab(tabId: String) {
        if (activeTabId == tabId) return
        val tab = tabs.find { it.id == tabId }
        if (tab != null) {
            saveActiveTabState()
            recordAccess(tabId)
            if (tab.isFrozen) {
                unfreezeTab(tabId)
            }
            activeTabId = tabId
            enforceLruLimit()
            updateRendererPrioritiesAndRaster()
        }
    }

    fun selectNextTab() {
        if (tabs.size <= 1) return
        val currentIndex = tabs.indexOfFirst { it.id == activeTabId }
        if (currentIndex != -1) {
            val nextIndex = (currentIndex + 1) % tabs.size
            selectTab(tabs[nextIndex].id)
        }
    }

    fun selectPreviousTab() {
        if (tabs.size <= 1) return
        val currentIndex = tabs.indexOfFirst { it.id == activeTabId }
        if (currentIndex != -1) {
            val prevIndex = if (currentIndex - 1 < 0) tabs.size - 1 else currentIndex - 1
            selectTab(tabs[prevIndex].id)
        }
    }

    fun createTab(
        url: String = defaultHomeUrl,
        title: String = "New Tab",
        select: Boolean = true,
        isPrivate: Boolean = false
    ): BrowserTab {
        saveActiveTabState()
        val newTab = BrowserTab(url = url, title = title, isPrivate = isPrivate)
        tabs.add(newTab)
        onTabCreatedListener?.invoke()
        if (select) {
            recordAccess(newTab.id)
            activeTabId = newTab.id
            enforceLruLimit()
            updateRendererPrioritiesAndRaster()
        }
        return newTab
    }

    data class ClosedTabInfo(
        val tab: BrowserTab,
        val index: Int
    )

    val recentlyClosedTabs = mutableStateListOf<ClosedTabInfo>()

    fun undoCloseTab(): BrowserTab? {
        if (recentlyClosedTabs.isEmpty()) return null
        val closedInfo = recentlyClosedTabs.removeAt(recentlyClosedTabs.lastIndex)
        val restoredIndex = closedInfo.index.coerceAtLeast(0).coerceAtMost(tabs.size)
        val restoredTab = closedInfo.tab.copy(
            id = java.util.UUID.randomUUID().toString(),
            loadProgress = 0
        )
        tabs.add(restoredIndex, restoredTab)
        activeTabId = restoredTab.id
        recordAccess(restoredTab.id)
        updateRendererPrioritiesAndRaster()
        return restoredTab
    }

    fun closeTab(tabId: String, fallbackUrl: String? = null, dbHelper: BrowserDatabaseHelper? = null) {
        val index = tabs.indexOfFirst { it.id == tabId }
        if (index == -1) return

        val targetTab = tabs[index]
        if (!targetTab.isPrivate && targetTab.url.isNotBlank() && targetTab.url != "about:blank" && targetTab.url != "panda://home") {
            dbHelper?.addClosedTab(title = targetTab.title, url = targetTab.url)
        }

        recentlyClosedTabs.add(ClosedTabInfo(tab = targetTab, index = index))
        if (recentlyClosedTabs.size > 20) {
            recentlyClosedTabs.removeAt(0)
        }

        accessOrder.remove(tabId)

        if (!targetTab.isPrivate) {
            try {
                android.webkit.CookieManager.getInstance().flush()
            } catch (_: Throwable) {}
        }

        // Free WebView resource
        webViewPool.remove(tabId)?.apply {
            stopLoading()
            destroy()
        }

        tabs.removeAt(index)

        // If the active tab was closed, switch to the adjacent tab or create a new one
        if (activeTabId == tabId) {
            if (tabs.isNotEmpty()) {
                val nextIndex = (index - 1).coerceAtLeast(0).coerceAtMost(tabs.lastIndex)
                val nextTabId = tabs[nextIndex].id
                recordAccess(nextTabId)
                activeTabId = nextTabId
                updateRendererPrioritiesAndRaster()
            } else {
                val newTab = createTab(url = fallbackUrl ?: defaultHomeUrl)
                recordAccess(newTab.id)
                activeTabId = newTab.id
                updateRendererPrioritiesAndRaster()
            }
        } else if (tabs.isEmpty()) {
            val newTab = createTab(url = fallbackUrl ?: defaultHomeUrl)
            recordAccess(newTab.id)
            activeTabId = newTab.id
            updateRendererPrioritiesAndRaster()
        }
    }

    fun closeAllTabs(fallbackUrl: String? = null, dbHelper: BrowserDatabaseHelper? = null) {
        val batchId = "batch_${System.currentTimeMillis()}"
        tabs.forEach { targetTab ->
            if (!targetTab.isPrivate && targetTab.url.isNotBlank() && targetTab.url != "about:blank" && targetTab.url != "panda://home") {
                dbHelper?.addClosedTab(title = targetTab.title, url = targetTab.url, batchId = batchId)
            }
        }
        webViewPool.values.forEach { webView ->
            webView.stopLoading()
            webView.destroy()
        }
        webViewPool.clear()
        accessOrder.clear()
        tabs.clear()
        val newTab = createTab(url = fallbackUrl ?: defaultHomeUrl)
        recordAccess(newTab.id)
        activeTabId = newTab.id
        updateRendererPrioritiesAndRaster()
    }

    fun archiveTab(tabId: String) {
        val index = tabs.indexOfFirst { it.id == tabId }
        if (index == -1) return
        val tab = tabs[index]

        accessOrder.remove(tabId)

        // Save state bundle and release WebView memory
        val savedBundle = webViewPool[tabId]?.let { webView ->
            val bundle = Bundle()
            webView.saveState(bundle)
            webView.stopLoading()
            webView.destroy()
            webViewPool.remove(tabId)
            bundle
        } ?: tab.savedState

        val archived = tab.copy(
            isArchived = true,
            isFrozen = true,
            savedState = savedBundle
        )
        tabs.removeAt(index)
        archivedTabs.add(archived)

        // Adjust active tab if active one was archived
        if (activeTabId == tabId) {
            if (tabs.isNotEmpty()) {
                val nextIndex = (index - 1).coerceAtLeast(0).coerceAtMost(tabs.lastIndex)
                val nextTabId = tabs[nextIndex].id
                recordAccess(nextTabId)
                activeTabId = nextTabId
                updateRendererPrioritiesAndRaster()
            } else {
                val newTab = createTab()
                recordAccess(newTab.id)
                activeTabId = newTab.id
                updateRendererPrioritiesAndRaster()
            }
        }
    }

    fun unarchiveTab(tabId: String, makeActive: Boolean = false) {
        val index = archivedTabs.indexOfFirst { it.id == tabId }
        if (index == -1) return
        val tab = archivedTabs.removeAt(index)
        val restored = tab.copy(isArchived = false)
        tabs.add(restored)
        if (makeActive) {
            recordAccess(restored.id)
            activeTabId = restored.id
            enforceLruLimit()
            updateRendererPrioritiesAndRaster()
        }
    }

    fun closeArchivedTab(tabId: String) {
        archivedTabs.removeAll { it.id == tabId }
    }

    fun closeAllArchivedTabs() {
        archivedTabs.clear()
    }

    fun freezeTab(tabId: String) {
        val index = tabs.indexOfFirst { it.id == tabId }
        if (index == -1) return
        val tab = tabs[index]

        // Save state & destroy WebView to release RAM
        val savedBundle = webViewPool[tabId]?.let { webView ->
            val bundle = Bundle()
            webView.saveState(bundle)
            webView.stopLoading()
            webView.destroy()
            webViewPool.remove(tabId)
            bundle
        } ?: tab.savedState

        tabs[index] = tab.copy(
            isFrozen = true,
            savedState = savedBundle
        )
    }

    fun unfreezeTab(tabId: String) {
        val index = tabs.indexOfFirst { it.id == tabId }
        if (index != -1) {
            tabs[index] = tabs[index].copy(isFrozen = false)
        }
    }

    fun moveTab(fromIndex: Int, toIndex: Int) {
        if (fromIndex in tabs.indices && toIndex in tabs.indices && fromIndex != toIndex) {
            val item = tabs.removeAt(fromIndex)
            tabs.add(toIndex, item)
        }
    }

    fun getOrCreateWebView(tabId: String, context: Context, factory: (Context) -> WebView): WebView {
        recordAccess(tabId)
        val existing = webViewPool[tabId]
        if (existing != null) {
            updateRendererPrioritiesAndRaster()
            return existing
        }

        val tab = tabs.find { it.id == tabId }
        val webView = factory(context)

        if (tab?.savedState != null) {
            webView.restoreState(tab.savedState)
        }
        if (tab?.isFrozen == true) {
            unfreezeTab(tabId)
        }

        webViewPool[tabId] = webView
        enforceLruLimit()
        updateRendererPrioritiesAndRaster()

        return webView
    }

    fun getActiveWebView(): WebView? {
        return webViewPool[activeTabId]
    }

    fun saveActiveTabState() {
        val currentTab = activeTab ?: return
        val currentWebView = webViewPool[currentTab.id] ?: return
        val bundle = Bundle()
        currentWebView.saveState(bundle)
        updateTab(currentTab.id) { it.copy(savedState = bundle) }
    }

    fun updateTab(tabId: String, transform: (BrowserTab) -> BrowserTab) {
        val index = tabs.indexOfFirst { it.id == tabId }
        if (index != -1) {
            tabs[index] = transform(tabs[index])
        }
    }

    fun saveTabsState(context: Context) {
        val prefs = context.getSharedPreferences("panda_tabs_state", Context.MODE_PRIVATE)
        val array = JSONArray()
        for (tab in tabs) {
            val obj = JSONObject().apply {
                put("id", tab.id)
                put("url", tab.url)
                put("title", tab.title)
                put("is_archived", tab.isArchived)
            }
            array.put(obj)
        }
        prefs.edit()
            .putString("saved_tabs", array.toString())
            .putString("active_tab_id", activeTabId)
            .apply()
    }

    fun restoreTabsState(context: Context, settings: BrowserSettings) {
        defaultHomeUrl = settings.getEffectiveHomeUrl()
        val prefs = context.getSharedPreferences("panda_tabs_state", Context.MODE_PRIVATE)
        val savedJson = prefs.getString("saved_tabs", null)
        val savedActiveId = prefs.getString("active_tab_id", null)

        if (settings.startupBehavior == "OPEN_NEW_TAB" && settings.newTabStartupInstance == "FRESH_INSTANCE") {
            // User requested a completely fresh instance on startup
            if (tabs.isNotEmpty()) {
                tabs[0] = tabs[0].copy(
                    url = defaultHomeUrl,
                    title = if (defaultHomeUrl == "panda://home") "Panda Home" else "New Tab",
                    loadProgress = if (defaultHomeUrl == "panda://home") 100 else 15
                )
            }
            return
        }

        if (!savedJson.isNullOrBlank()) {
            try {
                val array = JSONArray(savedJson)
                if (array.length() > 0) {
                    tabs.clear()
                    accessOrder.clear()
                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)
                        val id = obj.getString("id")
                        val url = obj.getString("url")
                        val title = obj.getString("title")
                        val isArchived = obj.optBoolean("is_archived", false)
                        val tab = BrowserTab(
                            id = id,
                            url = url,
                            title = title,
                            isArchived = isArchived,
                            isFrozen = i >= DevicePerformanceManager.maxLiveWebViews
                        )
                        tabs.add(tab)
                        accessOrder.add(id)
                    }

                    if (settings.startupBehavior == "OPEN_NEW_TAB" && settings.newTabStartupInstance == "KEEP_EXISTING_TABS") {
                        val newTab = createTab(url = defaultHomeUrl, title = "New Tab", select = true)
                        activeTabId = newTab.id
                    } else {
                        val matched = tabs.find { it.id == savedActiveId }
                        activeTabId = matched?.id ?: tabs.first().id
                        unfreezeTab(activeTabId)
                    }
                    return
                }
            } catch (_: Exception) {}
        }

        // Fresh install / first run: initialize initial tab with defaultHomeUrl
        if (tabs.isNotEmpty()) {
            tabs[0] = tabs[0].copy(
                url = defaultHomeUrl,
                title = if (defaultHomeUrl == "panda://home") "Panda Home" else "New Tab",
                loadProgress = if (defaultHomeUrl == "panda://home") 100 else 15
            )
        }
    }

    /**
     * Records recent access for LRU ordering.
     */
    private fun recordAccess(tabId: String) {
        accessOrder.remove(tabId)
        accessOrder.add(tabId)
    }

    /**
     * Enforces the silent LRU pool limit defined by DevicePerformanceManager.
     * When total live WebViews exceed maxLiveWebViews, freezes the oldest background tab.
     */
    private fun enforceLruLimit() {
        val maxLive = DevicePerformanceManager.maxLiveWebViews
        while (webViewPool.size > maxLive) {
            // Find the least recently used tab that is not currently active
            val oldestBgTabId = accessOrder.firstOrNull { it != activeTabId && webViewPool.containsKey(it) }
                ?: webViewPool.keys.firstOrNull { it != activeTabId }
                ?: break

            freezeTab(oldestBgTabId)
        }
    }

    /**
     * Trims all background WebViews down to the active tab on memory pressure.
     */
    fun trimBackgroundWebViewsToActive() {
        val bgTabIds = webViewPool.keys.filter { it != activeTabId }
        for (bgTabId in bgTabIds) {
            freezeTab(bgTabId)
        }
    }

    /**
     * Configures renderer priority and offscreen pre-rasterization according to hardware tier and focus.
     */
    fun updateRendererPrioritiesAndRaster() {
        webViewPool.forEach { (tabId, webView) ->
            if (tabId == activeTabId) {
                webView.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
            } else {
                webView.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_BOUND, false)
            }
        }
    }
}
