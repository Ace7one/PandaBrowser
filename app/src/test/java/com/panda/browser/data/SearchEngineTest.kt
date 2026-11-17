package com.panda.browser.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchEngineTest {

    @Test
    fun testDefaultEnginesUrlBuilding() {
        val ddgUrl = SearchEngine.DuckDuckGo.buildSearchUrl("kotlin android")
        assertEquals("https://duckduckgo.com/?q=kotlin+android", ddgUrl)

        val googleUrl = SearchEngine.Google.buildSearchUrl("privacy browser")
        assertEquals("https://www.google.com/search?q=privacy+browser", googleUrl)

        val ecosiaUrl = SearchEngine.Ecosia.buildSearchUrl("trees")
        assertEquals("https://ecosia.org/search?q=trees", ecosiaUrl)

        val braveUrl = SearchEngine.Brave.buildSearchUrl("fast speed")
        assertEquals("https://search.brave.com/search?q=fast+speed", braveUrl)
    }

    @Test
    fun testCustomEngineTemplateWithPlaceholder() {
        val custom = SearchEngine(
            id = "startpage",
            name = "Startpage",
            queryUrlTemplate = "https://www.startpage.com/sp/search?query=%s",
            isCustom = true
        )
        val url = custom.buildSearchUrl("panda browser")
        assertEquals("https://www.startpage.com/sp/search?query=panda+browser", url)
    }

    @Test
    fun testUpdateSearchEngine() {
        val settings = BrowserSettings()
        settings.updateSearchEngine("ecosia", "Ecosia Tree Search", "https://ecosia.org/search?q=")
        val updated = settings.searchEngines.firstOrNull { it.id == "ecosia" }
        assertEquals("Ecosia Tree Search", updated?.name)
        assertEquals("https://ecosia.org/search?q=", updated?.queryUrlTemplate)
    }

    @Test
    fun testRemoveSearchEnginePreservesAtLeastOne() {
        val settings = BrowserSettings()
        val initialCount = settings.searchEngines.size
        assertTrue(initialCount > 1)
        val idToRemove = settings.searchEngines.first().id
        settings.removeSearchEngine(idToRemove)
        assertEquals(initialCount - 1, settings.searchEngines.size)
        assertTrue(settings.searchEngines.none { it.id == idToRemove })
    }
}
