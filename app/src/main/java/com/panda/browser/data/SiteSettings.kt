package com.panda.browser.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Tri-state permission model for web site capabilities.
 */
enum class SitePermissionState(val label: String) {
    ASK_FIRST("Ask First"),
    ALLOWED("Allowed"),
    BLOCKED("Blocked")
}

/**
 * Complete, operational site permissions and browser capabilities holder.
 */
class SiteSettings {
    // Hardware & Media Permissions
    var location by mutableStateOf(SitePermissionState.ASK_FIRST)
    var camera by mutableStateOf(SitePermissionState.ASK_FIRST)
    var microphone by mutableStateOf(SitePermissionState.ASK_FIRST)
    var notifications by mutableStateOf(SitePermissionState.ASK_FIRST)

    // Window & Navigation controls
    var popupsAndRedirects by mutableStateOf(true) // On by default to prevent issues with novice users

    // Device Sensors & Connectivity
    var motionSensors by mutableStateOf(true) // On by default
    var nfc by mutableStateOf(SitePermissionState.BLOCKED) // Blocked by default
    var usb by mutableStateOf(SitePermissionState.BLOCKED) // Blocked by default
    var serialPort by mutableStateOf(SitePermissionState.BLOCKED) // Blocked by default

    // Data, Clipboard & XR
    var fileEditing by mutableStateOf(SitePermissionState.BLOCKED) // Blocked by default
    var clipboard by mutableStateOf(SitePermissionState.ASK_FIRST) // Ask first by default (supports Allowed & Blocked)
    var virtualReality by mutableStateOf(SitePermissionState.BLOCKED) // Blocked by default
    var augmentedReality by mutableStateOf(SitePermissionState.BLOCKED) // Blocked by default

    // Protected Media & DRM (Widevine L1/L3 hardware media decryption)
    var protectedContent by mutableStateOf(SitePermissionState.ALLOWED) // Allowed by default for media playback

    // Background Media Playback
    var backgroundMediaPlay by mutableStateOf(true) // Media audio/video keeps playing when backgrounded

    // Stored Site Data (Cookies, Local Storage, WebSQL, IndexedDB)
    var allowSiteDataOnDevice by mutableStateOf(true) // Allow sites to save data on device
    val siteDataExceptions = androidx.compose.runtime.mutableStateListOf<SiteDataException>()

    fun addSiteDataException(domain: String, isAllowed: Boolean) {
        val cleanDomain = domain.lowercase().trim().removePrefix("http://").removePrefix("https://").substringBefore("/")
        siteDataExceptions.removeAll { it.domain.equals(cleanDomain, ignoreCase = true) }
        siteDataExceptions.add(SiteDataException(cleanDomain, isAllowed))
    }

    fun removeSiteDataException(domain: String) {
        val cleanDomain = domain.lowercase().trim().removePrefix("http://").removePrefix("https://").substringBefore("/")
        siteDataExceptions.removeAll { it.domain.equals(cleanDomain, ignoreCase = true) }
    }

    fun isDomainAllowedToSaveData(domain: String): Boolean {
        val cleanDomain = domain.lowercase().trim().removePrefix("http://").removePrefix("https://").substringBefore("/")
        val exc = siteDataExceptions.firstOrNull { cleanDomain.contains(it.domain, ignoreCase = true) }
        return exc?.isAllowed ?: allowSiteDataOnDevice
    }

    // External App Linking
    var appsOnDevice by mutableStateOf(SitePermissionState.ASK_FIRST) // Ask first on by default

    // Scripting Execution
    var javascriptAllowed by mutableStateOf(true) // Allowed by default

    // Permission Lifecycle Maintenance
    var autoRevokeUnused by mutableStateOf(true) // Automatically remove permissions for unused sites, on by default
}

/**
 * Exception rule for site data storage.
 */
data class SiteDataException(
    val domain: String,
    val isAllowed: Boolean
)
