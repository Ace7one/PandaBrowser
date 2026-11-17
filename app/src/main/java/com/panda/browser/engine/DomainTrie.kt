package com.panda.browser.engine

/**
 * High-performance Reverse Domain Trie for O(k) domain blocklist lookups,
 * where k is the number of domain segments (typically 2-4).
 *
 * Example:
 * Rule "doubleclick.net" is stored internally reversed: ["net", "doubleclick"] -> isBlocked = true.
 * Query "ad.doubleclick.net" is traversed reversed: "net" -> "doubleclick" (matches blocked node!) -> returns true.
 *
 * This provides O(k) time complexity completely independent of whether
 * the blocklist contains 10 rules or 100,000 rules, with zero regex and zero DOM injection.
 */
class DomainTrie {

    private class Node {
        val children = HashMap<String, Node>(4)
        var isBlocked: Boolean = false
    }

    private val root = Node()

    var ruleCount: Int = 0
        private set

    /**
     * Inserts a domain rule into the Trie.
     * Leading wildcards or protocols are stripped, and domain is converted to lower-case.
     */
    fun insert(domain: String) {
        val cleanDomain = domain.trim().lowercase()
            .removePrefix("||") // AdBlock style prefix
            .removePrefix("http://")
            .removePrefix("https://")
            .removePrefix("*.")
            .removePrefix(".")
            .substringBefore('/')
            .substringBefore('^')
            .substringBefore(':')

        if (cleanDomain.isEmpty()) return

        val segments = cleanDomain.split('.')
        if (segments.isEmpty()) return

        var current = root
        // Reverse order: "ad.doubleclick.net" -> "net", "doubleclick", "ad"
        for (i in segments.indices.reversed()) {
            val segment = segments[i]
            if (segment.isEmpty()) continue
            current = current.children.getOrPut(segment) { Node() }
        }
        if (!current.isBlocked) {
            current.isBlocked = true
            ruleCount++
        }
    }

    fun insertAll(domains: Iterable<String>) {
        domains.forEach { insert(it) }
    }

    /**
     * Checks if the given hostname (or any of its parent domains) is blocked.
     * e.g., Host "tracker.ad.doubleclick.net" traverses:
     * 1. net -> doubleclick (isBlocked=true -> match!)
     * Returns true in O(k) where k is the number of matched segments.
     */
    fun isBlocked(host: String?): Boolean {
        if (host.isNullOrBlank()) return false
        val cleanHost = host.trim().lowercase().substringBefore(':')

        val segments = cleanHost.split('.')
        var current = root

        for (i in segments.indices.reversed()) {
            val segment = segments[i]
            if (segment.isEmpty()) continue
            val next = current.children[segment] ?: return false
            if (next.isBlocked) {
                return true
            }
            current = next
        }
        return false
    }
}
