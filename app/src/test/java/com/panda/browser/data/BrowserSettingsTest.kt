package com.panda.browser.data

import com.panda.browser.util.HapticsManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BrowserSettingsTest {

    @Test
    fun testPrivacyAndSecurityDefaults() {
        val settings = BrowserSettings()
        // Default search engine is DuckDuckGo
        assertEquals(SearchEngine.DuckDuckGo, settings.selectedSearchEngine)

        // Use notch area is OFF by default
        assertEquals(false, settings.useNotchArea)

        // Send Do Not Track request is ON by default
        assertTrue(settings.sendDoNotTrack)

        // Default cookie policy is ESSENTIAL_ONLY (reject non-essential third-party cookies)
        assertEquals(CookiePolicy.ESSENTIAL_ONLY, settings.cookiePolicy)

        // Default Tracking Prevention is BALANCED
        assertEquals(TrackingPreventionLevel.BALANCED, settings.trackingPreventionLevel)

        // Site Settings defaults
        assertTrue(settings.siteSettings.javascriptAllowed)
        assertEquals(true, settings.siteSettings.motionSensors) // Motion sensors allowed (ON) by default
        assertTrue(settings.siteSettings.autoRevokeUnused)
        assertEquals(true, settings.siteSettings.popupsAndRedirects) // Popups and redirects on by default
        assertEquals(SitePermissionState.ASK_FIRST, settings.siteSettings.location)
        assertEquals(SitePermissionState.ASK_FIRST, settings.siteSettings.camera)
        assertEquals(SitePermissionState.ASK_FIRST, settings.siteSettings.microphone)
        assertEquals(SitePermissionState.ASK_FIRST, settings.siteSettings.notifications)
        assertEquals(SitePermissionState.ASK_FIRST, settings.siteSettings.appsOnDevice)

        // Blocked by default capabilities
        assertEquals(SitePermissionState.BLOCKED, settings.siteSettings.fileEditing)
        assertEquals(SitePermissionState.BLOCKED, settings.siteSettings.virtualReality)
        assertEquals(SitePermissionState.BLOCKED, settings.siteSettings.augmentedReality)
        assertEquals(SitePermissionState.BLOCKED, settings.siteSettings.nfc)
        assertEquals(SitePermissionState.BLOCKED, settings.siteSettings.usb)

        // Clipboard ask first by default
        assertEquals(SitePermissionState.ASK_FIRST, settings.siteSettings.clipboard)

        // Protected content DRM allowed by default
        assertEquals(SitePermissionState.ALLOWED, settings.siteSettings.protectedContent)

        // Download Settings defaults
        assertEquals(false, settings.downloadSettings.askWhereToSaveFiles)
        assertTrue(settings.downloadSettings.autoOpenFiles)
        assertTrue(settings.downloadSettings.showProgressNotification)
        assertTrue(settings.downloadSettings.parallelDownloading)
        assertTrue(settings.isParallelDownloadingEnabled)
    }

    @Test
    fun testHapticIntensityLevels() {
        val settings = BrowserSettings()
        // Default haptic feedback intensity is Moderate
        assertEquals(HapticsManager.Intensity.MODERATE, settings.hapticIntensity)

        // The 3 active haptic strengths
        assertEquals("Soft", HapticsManager.Intensity.SOFT.label)
        assertEquals("Moderate", HapticsManager.Intensity.MODERATE.label)
        assertEquals("Hard", HapticsManager.Intensity.HARD.label)
        assertEquals("Off", HapticsManager.Intensity.OFF.label)
    }

    @Test
    fun testCookiePolicyValues() {
        assertEquals("Essential Only", CookiePolicy.ESSENTIAL_ONLY.label)
        assertEquals("Reject All", CookiePolicy.BLOCK_ALL.label)
        assertEquals("Allow All", CookiePolicy.ALLOW_ALL.label)
    }

    @Test
    fun testBrowserLanguageSettings() {
        val settings = BrowserSettings()
        // Default language is System Default
        assertEquals("SYSTEM", settings.selectedLanguageCode)
        assertEquals(BrowserLanguage.SystemDefault, settings.getSelectedLanguage())

        // System Default and English are preinstalled
        assertTrue(settings.isLanguageDownloaded("SYSTEM"))
        assertTrue(settings.isLanguageDownloaded("en"))

        // Accept-Language header generates properly
        val header = settings.getAcceptLanguageHeader()
        assertTrue(header.isNotBlank())

        // Spanish is not downloaded initially
        assertEquals(false, settings.isLanguageDownloaded("es"))
        settings.markLanguageDownloaded("es")
        assertTrue(settings.isLanguageDownloaded("es"))

        // Switching language
        settings.selectedLanguageCode = "es"
        assertEquals("es", settings.getLanguageCode())
        assertEquals("Spanish", settings.getSelectedLanguage().displayName)
        assertTrue(settings.getAcceptLanguageHeader().contains("es"))
    }

    @Test
    fun testStoredSiteDataAndBackgroundPlay() {
        val settings = BrowserSettings()
        // Default media background play is true
        assertTrue(settings.siteSettings.backgroundMediaPlay)

        // Default allow site data on device is true
        assertTrue(settings.siteSettings.allowSiteDataOnDevice)
        assertTrue(settings.siteSettings.isDomainAllowedToSaveData("https://nytimes.com/article"))

        // Add exception to block site data
        settings.siteSettings.addSiteDataException("nytimes.com", false)
        assertEquals(1, settings.siteSettings.siteDataExceptions.size)
        assertEquals(false, settings.siteSettings.isDomainAllowedToSaveData("https://nytimes.com/article"))
        assertTrue(settings.siteSettings.isDomainAllowedToSaveData("https://github.com"))

        // Add exception to allow site data when globally disabled
        settings.siteSettings.allowSiteDataOnDevice = false
        assertEquals(false, settings.siteSettings.isDomainAllowedToSaveData("https://github.com"))
        settings.siteSettings.addSiteDataException("github.com", true)
        assertTrue(settings.siteSettings.isDomainAllowedToSaveData("https://github.com/panda"))

        // Remove exception
        settings.siteSettings.removeSiteDataException("github.com")
        assertEquals(false, settings.siteSettings.isDomainAllowedToSaveData("https://github.com"))
    }

    @Test
    fun testShareActionAndYouTubeAdBlocking() {
        val settings = BrowserSettings()
        assertTrue(ToolbarAction.entries.contains(ToolbarAction.SHARE))
        assertEquals("Share", ToolbarAction.SHARE.title)

        // Toggle share in toolbar actions
        assertEquals(false, settings.isToolbarActionEnabled(ToolbarAction.SHARE))
        settings.toggleToolbarAction(ToolbarAction.SHARE)
        assertTrue(settings.isToolbarActionEnabled(ToolbarAction.SHARE))

        // YouTube ad endpoints should be intercepted and dropped
        assertTrue(com.panda.browser.engine.NetworkFilter.shouldBlockRequest("https://www.youtube.com/pagead/adview?video=123"))
        assertTrue(com.panda.browser.engine.NetworkFilter.shouldBlockRequest("https://m.youtube.com/api/stats/ads?v=123"))
        assertTrue(com.panda.browser.engine.NetworkFilter.shouldBlockRequest("https://googleads.g.doubleclick.net/pagead/ads"))

        // Core YouTube player streams and watch pages must not be blocked to prevent black screens
        assertEquals(false, com.panda.browser.engine.NetworkFilter.shouldBlockRequest("https://www.youtube.com/youtubei/v1/player"))
        assertEquals(false, com.panda.browser.engine.NetworkFilter.shouldBlockRequest("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
    }

    @Test
    fun testPandaHomeScreenAndQuickLinks() {
        val settings = BrowserSettings()
        // Default home url type is PANDA_HOME
        assertEquals("PANDA_HOME", settings.homeUrlType)
        assertEquals("panda://home", settings.getEffectiveHomeUrl())

        // Set to Search Engine
        settings.homeUrlType = "SEARCH_ENGINE"
        assertTrue(settings.getEffectiveHomeUrl().contains("duckduckgo.com"))

        // Panda home customization settings
        val home = settings.pandaHomeSettings
        assertTrue(home.showClockAndDate)
        assertTrue(home.showWeather)
        assertTrue(home.showQuotes)

        // Sliders range test
        home.searchBarOpacity = 0.5f
        home.searchBarSizeFraction = 0.85f
        home.clockScale = 1.2f
        home.backgroundBlurDp = 20f
        assertEquals(0.5f, home.searchBarOpacity, 0.01f)
        assertEquals(0.85f, home.searchBarSizeFraction, 0.01f)
        assertEquals(1.2f, home.clockScale, 0.01f)
        assertEquals(20f, home.backgroundBlurDp, 0.01f)

        // Quicklinks
        val initialCount = home.quickLinks.size
        assertTrue(initialCount >= 5)
        assertTrue(home.addQuickLink("DuckDuckGo", "https://duckduckgo.com", "🦆"))
        assertEquals(initialCount + 1, home.quickLinks.size)

        val added = home.quickLinks.last()
        assertEquals("DuckDuckGo", added.title)
        assertEquals("https://duckduckgo.com", added.url)
        assertEquals("🦆", added.iconEmoji)

        home.removeQuickLink(added.id)
        assertEquals(initialCount, home.quickLinks.size)

        // Daily quotes check
        val (quote, author) = home.getTodayQuote()
        assertTrue(quote.isNotBlank())
        assertTrue(author.isNotBlank())
    }

    @Test
    fun testTabGesturesAndToolbarReorderAndQuickTools() {
        val settings = BrowserSettings()
        // Tab gesture defaults
        assertTrue(settings.tabDoubleTapToNewTab)
        assertTrue(settings.tabSwipeToSwitchTabs)

        // Toolbar Action QUICK_TOOLS exists and is enabled by default
        assertTrue(ToolbarAction.entries.contains(ToolbarAction.QUICK_TOOLS))
        assertTrue(settings.isToolbarActionEnabled(ToolbarAction.QUICK_TOOLS))

        // Toolbar Action reordering
        val originalFirst = settings.toolbarActions.first()
        val originalSecond = settings.toolbarActions[1]
        settings.moveToolbarAction(0, 1)
        assertEquals(originalSecond, settings.toolbarActions.first())
        assertEquals(originalFirst, settings.toolbarActions[1])
    }
}
