package com.panda.browser.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainTrieTest {

    @Test
    fun testExactAndSubdomainBlocking() {
        val trie = DomainTrie()
        trie.insert("doubleclick.net")
        trie.insert("googlesyndication.com")

        // Exact matches
        assertTrue(trie.isBlocked("doubleclick.net"))
        assertTrue(trie.isBlocked("googlesyndication.com"))

        // Subdomain matches
        assertTrue(trie.isBlocked("ad.doubleclick.net"))
        assertTrue(trie.isBlocked("sub.ad.doubleclick.net"))
        assertTrue(trie.isBlocked("pagead2.googlesyndication.com"))

        // Unrelated domains
        assertFalse(trie.isBlocked("google.com"))
        assertFalse(trie.isBlocked("notdoubleclick.net"))
        assertFalse(trie.isBlocked("doubleclick.net.org"))
        assertFalse(trie.isBlocked("example.com"))
        assertFalse(trie.isBlocked(null))
        assertFalse(trie.isBlocked(""))
    }

    @Test
    fun testAdBlockRuleFormatting() {
        val trie = DomainTrie()
        trie.insert("||facebook.net^")
        trie.insert("https://analytics.twitter.com/")
        trie.insert("*.criteo.com")

        assertTrue(trie.isBlocked("facebook.net"))
        assertTrue(trie.isBlocked("connect.facebook.net"))
        assertTrue(trie.isBlocked("analytics.twitter.com"))
        assertTrue(trie.isBlocked("ads.criteo.com"))
        assertTrue(trie.isBlocked("criteo.com"))

        assertFalse(trie.isBlocked("facebook.com"))
        assertFalse(trie.isBlocked("twitter.com"))
    }

    @Test
    fun testRuleCount() {
        val trie = DomainTrie()
        trie.insert("doubleclick.net")
        trie.insert("doubleclick.net") // duplicate should not increase count
        trie.insert("taboola.com")

        assertEquals(2, trie.ruleCount)
    }
}
