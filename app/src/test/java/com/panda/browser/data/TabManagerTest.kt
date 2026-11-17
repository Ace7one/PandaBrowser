package com.panda.browser.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TabManagerTest {

    @Test
    fun testInitialTabCreation() {
        val manager = TabManager()
        assertEquals(1, manager.tabs.size)
        assertNotNull(manager.activeTab)
        assertEquals("Home", manager.activeTab?.title)
        assertTrue(manager.activeTab?.url?.contains("google.com") == true)
    }

    @Test
    fun testCreateAndSelectTab() {
        val manager = TabManager()
        val initialTabId = manager.activeTabId

        val newTab = manager.createTab(url = "https://example.com", title = "Example")
        assertEquals(2, manager.tabs.size)
        assertEquals(newTab.id, manager.activeTabId)
        assertNotEquals(initialTabId, manager.activeTabId)

        manager.selectTab(initialTabId)
        assertEquals(initialTabId, manager.activeTabId)
    }

    @Test
    fun testCloseTab() {
        val manager = TabManager()
        val tab1Id = manager.activeTabId
        val tab2 = manager.createTab(url = "https://example.com", title = "Tab 2")

        assertEquals(2, manager.tabs.size)
        assertEquals(tab2.id, manager.activeTabId)

        // Close tab2 (active tab)
        manager.closeTab(tab2.id)
        assertEquals(1, manager.tabs.size)
        assertEquals(tab1Id, manager.activeTabId)

        // Close remaining tab -> should auto-create a fresh home tab with default engine
        manager.closeTab(tab1Id)
        assertEquals(1, manager.tabs.size)
        assertTrue(manager.tabs.first().url.contains("google.com"))
    }

    @Test
    fun testCloseAllTabs() {
        val manager = TabManager()
        manager.createTab(url = "https://site1.com")
        manager.createTab(url = "https://site2.com")
        assertEquals(3, manager.tabs.size)

        manager.closeAllTabs()
        assertEquals(1, manager.tabs.size)
        assertNotNull(manager.activeTab)
    }

    @Test
    fun testArchiveAndUnarchiveTab() {
        val manager = TabManager()
        val tab2 = manager.createTab(url = "https://news.ycombinator.com", title = "Hacker News")
        assertEquals(2, manager.tabs.size)
        assertEquals(0, manager.archivedTabs.size)

        manager.archiveTab(tab2.id)
        assertEquals(1, manager.tabs.size)
        assertEquals(1, manager.archivedTabs.size)
        assertEquals("Hacker News", manager.archivedTabs.first().title)
        assertTrue(manager.archivedTabs.first().isArchived)
        assertTrue(manager.archivedTabs.first().isFrozen)

        manager.unarchiveTab(tab2.id, makeActive = true)
        assertEquals(2, manager.tabs.size)
        assertEquals(0, manager.archivedTabs.size)
        assertEquals(tab2.id, manager.activeTabId)
    }

    @Test
    fun testFreezeAndUnfreezeTab() {
        val manager = TabManager()
        val tab2 = manager.createTab(url = "https://wikipedia.org", title = "Wikipedia")
        manager.freezeTab(tab2.id)

        val frozenTab = manager.tabs.find { it.id == tab2.id }
        assertNotNull(frozenTab)
        assertTrue(frozenTab!!.isFrozen)

        manager.unfreezeTab(tab2.id)
        val unfrozenTab = manager.tabs.find { it.id == tab2.id }
        assertNotNull(unfrozenTab)
        assertTrue(!unfrozenTab!!.isFrozen)
    }

    @Test
    fun testMoveTab() {
        val manager = TabManager()
        val tab1Id = manager.activeTabId
        val tab2 = manager.createTab(url = "https://tab2.com", title = "Tab 2")
        val tab3 = manager.createTab(url = "https://tab3.com", title = "Tab 3")

        assertEquals(listOf(tab1Id, tab2.id, tab3.id), manager.tabs.map { it.id })

        manager.moveTab(0, 2)
        assertEquals(listOf(tab2.id, tab3.id, tab1Id), manager.tabs.map { it.id })
    }

    @Test
    fun testSelectNextAndPreviousTab() {
        val manager = TabManager()
        val tab1Id = manager.activeTabId
        val tab2 = manager.createTab(url = "https://tab2.com", title = "Tab 2")
        val tab3 = manager.createTab(url = "https://tab3.com", title = "Tab 3")

        // Active tab is tab3
        assertEquals(tab3.id, manager.activeTabId)

        // Select next wraps around to tab1
        manager.selectNextTab()
        assertEquals(tab1Id, manager.activeTabId)

        manager.selectNextTab()
        assertEquals(tab2.id, manager.activeTabId)

        // Select previous moves back to tab1
        manager.selectPreviousTab()
        assertEquals(tab1Id, manager.activeTabId)

        // Select previous from tab1 wraps around to tab3
        manager.selectPreviousTab()
        assertEquals(tab3.id, manager.activeTabId)
    }
}
