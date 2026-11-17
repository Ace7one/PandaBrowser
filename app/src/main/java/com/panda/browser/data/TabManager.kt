package com.panda.browser.data

import android.content.Context
import android.os.Bundle
import android.webkit.WebView
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Manages the multi-tab state, tab switching, and WebView lifecycle pool.
 */
class TabManager(initialHomeUrl: String = "https://www.google.com") {

    var defaultHomeUrl: String = initialHomeUrl

    val tabs = mutableStateListOf<BrowserTab>()
    val archivedTabs = mutableStateListOf<BrowserTab>()

    var activeTabId by mutableStateOf("")
        private set

    // In-memory pool of active WebViews to ensure zero reloads during tab switches
    private val webViewPool = mutableMapOf<String, WebView>()

    init {
        val initialTab = BrowserTab(
            url = defaultHomeUrl,
            title = "Home"
        )
        tabs.add(initialTab)
        activeTabId = initialTab.id
    }

    val activeTab: BrowserTab?
        get() = tabs.find { it.id == activeTabId }

    fun selectTab(tabId: String) {
        if (activeTabId == tabId) return
        val tab = tabs.find { it.id == tabId }
        if (tab != null) {
            saveActiveTabState()
            if (tab.isFrozen) {
                unfreezeTab(tabId)
            }
            activeTabId = tabId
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
        select: Boolean = true
    ): BrowserTab {
        saveActiveTabState()
        val newTab = BrowserTab(url = url, title = title)
        tabs.add(newTab)
        if (select) {
            activeTabId = newTab.id
        }
        return newTab
    }

    fun closeTab(tabId: String, fallbackUrl: String? = null) {
        val index = tabs.indexOfFirst { it.id == tabId }
        if (index == -1) return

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
                activeTabId = tabs[nextIndex].id
            } else {
                val newTab = createTab(url = fallbackUrl ?: defaultHomeUrl)
                activeTabId = newTab.id
            }
        }
    }

    fun closeAllTabs(fallbackUrl: String? = null) {
        webViewPool.values.forEach { webView ->
            webView.stopLoading()
            webView.destroy()
        }
        webViewPool.clear()
        tabs.clear()
        val newTab = createTab(url = fallbackUrl ?: defaultHomeUrl)
        activeTabId = newTab.id
    }

    fun archiveTab(tabId: String) {
        val index = tabs.indexOfFirst { it.id == tabId }
        if (index == -1) return
        val tab = tabs[index]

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
                activeTabId = tabs[nextIndex].id
            } else {
                val newTab = createTab()
                activeTabId = newTab.id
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
            activeTabId = restored.id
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
        return webViewPool.getOrPut(tabId) {
            factory(context).also { webView ->
                // If the tab was frozen and has saved state, restore it
                val tab = tabs.find { it.id == tabId }
                if (tab?.savedState != null) {
                    webView.restoreState(tab.savedState)
                }
                if (tab?.isFrozen == true) {
                    unfreezeTab(tabId)
                }
            }
        }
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
}
