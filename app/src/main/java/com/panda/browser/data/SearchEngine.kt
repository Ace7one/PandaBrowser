package com.panda.browser.data

import java.net.URLEncoder

/**
 * Model representing a search engine provider.
 */
data class SearchEngine(
    val id: String,
    val name: String,
    val queryUrlTemplate: String,
    val isCustom: Boolean = false
) {
    fun buildSearchUrl(query: String): String {
        val encoded = try {
            URLEncoder.encode(query, "UTF-8")
        } catch (_: Exception) {
            query.replace(" ", "+")
        }

        return if (queryUrlTemplate.contains("%s")) {
            queryUrlTemplate.replace("%s", encoded)
        } else {
            queryUrlTemplate + encoded
        }
    }

    companion object {
        val DuckDuckGo = SearchEngine(
            id = "duckduckgo",
            name = "DuckDuckGo",
            queryUrlTemplate = "https://duckduckgo.com/?q="
        )
        val Google = SearchEngine(
            id = "google",
            name = "Google",
            queryUrlTemplate = "https://www.google.com/search?q="
        )
        val Brave = SearchEngine(
            id = "brave",
            name = "Brave Search",
            queryUrlTemplate = "https://search.brave.com/search?q="
        )
        val Bing = SearchEngine(
            id = "bing",
            name = "Bing",
            queryUrlTemplate = "https://www.bing.com/search?q="
        )
        val Startpage = SearchEngine(
            id = "startpage",
            name = "Startpage",
            queryUrlTemplate = "https://www.startpage.com/sp/search?query="
        )

        val defaultList = listOf(DuckDuckGo, Google, Brave, Bing, Startpage)
    }
}
