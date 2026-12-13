package com.panda.browser.ui.theme

import com.panda.browser.BuildConfig
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FindInPage
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tab
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewStream
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.ZoomIn
import com.panda.browser.data.ToolbarPosition
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.panda.browser.data.SettingsBackupManager
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.panda.browser.R
import com.panda.browser.data.BrowserLanguage
import com.panda.browser.data.BrowserSettings
import com.panda.browser.data.CookiePolicy
import com.panda.browser.data.TrackingPreventionLevel
import com.panda.browser.engine.NetworkFilter
import com.panda.browser.util.HapticsManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    visible: Boolean,
    settings: BrowserSettings,
    activeTabBlockedCount: Int,
    onDismiss: () -> Unit,
    onNewPrivateTab: () -> Unit,
    onHistory: () -> Unit,
    onDownloads: () -> Unit,
    onBookmarks: () -> Unit,
    onFindOnPage: () -> Unit,
    onToggleDesktopSite: () -> Unit,
    onCustomizeMenu: () -> Unit,
    onZoom: () -> Unit = {},
    onTranslate: () -> Unit = {},
    onReadingMode: () -> Unit = {},
    onShare: () -> Unit = {},
    onOpenFlags: () -> Unit = {},
    onClearBrowsingData: ((clearHistory: Boolean, clearCookies: Boolean, clearCache: Boolean, clearStorage: Boolean, clearDownloads: Boolean) -> Unit)? = null
) {
    if (!visible) return

    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Sub-sheet state visibility
    var isQuickToolsOpen by remember { mutableStateOf(false) }
    var isTabSettingsOpen by remember { mutableStateOf(false) }
    var isDisplayThemeOpen by remember { mutableStateOf(false) }
    var isSiteSettingsOpen by remember { mutableStateOf(false) }
    var isMediaSettingsOpen by remember { mutableStateOf(false) }
    var isDownloadSettingsOpen by remember { mutableStateOf(false) }
    var isAboutOpen by remember { mutableStateOf(false) }

    // Search settings states
    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }

    // Dialog states
    var showEngineSelectionDialog by remember { mutableStateOf(false) }
    var showHomeDestinationDialog by remember { mutableStateOf(false) }
    var showAddEngineDialog by remember { mutableStateOf(false) }
    var showShieldTooltip by remember { mutableStateOf(false) }
    var showBlockedTrackersDialog by remember { mutableStateOf(false) }
    var showClearDataDialog by remember { mutableStateOf(false) }
    var clearAllDataMode by remember { mutableStateOf(true) }
    var clearHistoryChecked by remember { mutableStateOf(true) }
    var clearCookiesChecked by remember { mutableStateOf(true) }
    var clearCacheChecked by remember { mutableStateOf(true) }
    var clearStorageChecked by remember { mutableStateOf(true) }
    var clearDownloadsChecked by remember { mutableStateOf(true) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var downloadingLanguageCode by remember { mutableStateOf<String?>(null) }

    // Search Engine Editing states
    var editingEngine by remember { mutableStateOf<com.panda.browser.data.SearchEngine?>(null) }
    var showEditEngineDialog by remember { mutableStateOf(false) }
    var editEngineName by remember { mutableStateOf("") }
    var editEngineUrl by remember { mutableStateOf("") }

    // Dialog state for "i" info popup descriptions
    var infoDialogTitle by remember { mutableStateOf<String?>(null) }
    var infoDialogMessage by remember { mutableStateOf<String?>(null) }

    // Backup & Restore states
    var showExportDialog by remember { mutableStateOf(false) }
    var exportIncludeGeneral by remember { mutableStateOf(true) }
    var exportIncludeHome by remember { mutableStateOf(true) }
    var exportIncludeEngines by remember { mutableStateOf(true) }
    var exportIncludeSiteSettings by remember { mutableStateOf(true) }
    var exportIncludeBookmarks by remember { mutableStateOf(false) }
    var exportProtectWithPassword by remember { mutableStateOf(false) }
    var exportPassword by remember { mutableStateOf("") }
    var showExportPassword by remember { mutableStateOf(false) }

    var pendingEncryptedBackupContent by remember { mutableStateOf<String?>(null) }
    var showImportPasswordDialog by remember { mutableStateOf(false) }
    var importPassword by remember { mutableStateOf("") }
    var showImportPassword by remember { mutableStateOf(false) }
    var importPasswordError by remember { mutableStateOf<String?>(null) }
    var backupStatusMessage by remember { mutableStateOf<String?>(null) }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            try {
                val options = SettingsBackupManager.ExportOptions(
                    includeGeneral = exportIncludeGeneral,
                    includeHome = exportIncludeHome,
                    includeSearchEngines = exportIncludeEngines,
                    includeSiteSettings = exportIncludeSiteSettings,
                    includeBookmarks = exportIncludeBookmarks,
                    password = if (exportProtectWithPassword) exportPassword.trim() else ""
                )
                val jsonPayload = SettingsBackupManager.exportSettingsToJson(context, settings, options)
                context.contentResolver.openOutputStream(uri)?.use { os ->
                    os.write(jsonPayload.toByteArray(Charsets.UTF_8))
                    os.flush()
                }
                backupStatusMessage = "Settings backup exported successfully!"
            } catch (e: Exception) {
                backupStatusMessage = "Failed to export backup: ${e.message}"
            }
        }
    }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val content = context.contentResolver.openInputStream(uri)?.use { stream ->
                    stream.bufferedReader(Charsets.UTF_8).readText()
                } ?: ""

                if (SettingsBackupManager.isEncryptedBackup(content)) {
                    pendingEncryptedBackupContent = content
                    importPassword = ""
                    importPasswordError = null
                    showImportPasswordDialog = true
                } else {
                    val result = SettingsBackupManager.importSettingsFromJson(context, settings, content)
                    when (result) {
                        is SettingsBackupManager.ImportResult.Success -> {
                            backupStatusMessage = "Successfully restored ${result.importedSections.joinToString(", ")}!"
                        }
                        is SettingsBackupManager.ImportResult.Error -> {
                            backupStatusMessage = result.error
                        }
                        else -> {}
                    }
                }
            } catch (e: Exception) {
                backupStatusMessage = "Failed to read backup file: ${e.message}"
            }
        }
    }

    val scrollState = rememberScrollState()

    var wasAtTop by remember { mutableStateOf(true) }
    var wasAtBottom by remember { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(scrollState) {
        androidx.compose.runtime.snapshotFlow {
            Triple(scrollState.value, scrollState.maxValue, scrollState.isScrollInProgress)
        }.collect { (value, maxValue, isScrollInProgress) ->
            if (maxValue > 0) {
                val isAtTop = value == 0
                val isAtBottom = value >= maxValue

                if (isAtTop && !wasAtTop && isScrollInProgress) {
                    HapticsManager.performBoundary(context, settings.hapticIntensity)
                } else if (isAtBottom && !wasAtBottom && isScrollInProgress) {
                    HapticsManager.performBoundary(context, settings.hapticIntensity)
                }
                wasAtTop = isAtTop
                wasAtBottom = isAtBottom
            }
        }
    }

    fun triggerTapHaptic() {
        HapticsManager.performTap(context, settings.hapticIntensity)
    }

    // Check if PandaBrowser is currently default browser
    val roleManager = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager

    fun checkIsDefault(): Boolean {
        return if (roleManager != null) {
            roleManager.isRoleHeld(RoleManager.ROLE_BROWSER)
        } else {
            try {
                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("http://"))
                val resolveInfo = context.packageManager.resolveActivity(browserIntent, PackageManager.MATCH_DEFAULT_ONLY)
                resolveInfo?.activityInfo?.packageName == context.packageName
            } catch (_: Exception) {
                false
            }
        }
    }

    var isDefaultBrowser by remember { mutableStateOf(checkIsDefault()) }

    // Launcher for system RoleManager dialog
    val defaultBrowserLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        // System default browser choice completed -> re-check immediately
        isDefaultBrowser = checkIsDefault()
    }

    // Observe lifecycle ON_RESUME so when user returns from settings, state live-updates
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                isDefaultBrowser = checkIsDefault()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    fun requestDefaultBrowser() {
        triggerTapHaptic()
        try {
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_BROWSER)) {
                val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_BROWSER)
                defaultBrowserLauncher.launch(intent)
            } else {
                val intent = Intent(android.provider.Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
                context.startActivity(intent)
            }
        } catch (_: Exception) {
            try {
                val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
                context.startActivity(intent)
            } catch (_: Exception) {}
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            settings.saveToPreferences(context)
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Surface(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 36.dp, height = 4.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.outlineVariant
            ) {}
        }
    ) {
        fun matchesSearch(vararg terms: String): Boolean =
            searchQuery.isBlank() || terms.any { it.contains(searchQuery.trim(), ignoreCase = true) }

        val isSearching = searchQuery.isNotBlank()

        // Row-level matches
        val rowShield = matchesSearch("privacy shield", "trackers", "ads", "blocked", "default", "browser", "shield", "protect")
        val rowDownloads = matchesSearch("downloads", "network", "download settings", "location", "prompt", "parallel downloading", "auto-open", "transfers")

        // Browsing experience rows
        val rowQuickTools = matchesSearch("quick tools & tiles", "quick tools", "tiles", "shortcuts")
        val rowTabMgmt = matchesSearch("tab management", "tabs", "swipe to close", "close all tabs", "background freeze", "auto freeze")
        val rowHistory = matchesSearch("browsing history", "history", "recent", "visited")
        val showBrowsing = !isSearching || rowQuickTools || rowTabMgmt || rowHistory

        // Search & navigation rows
        val rowSearchEngine = matchesSearch("search engine", "google", "duckduckgo", "bing", "default search", "search")
        val rowHomeDest = matchesSearch("home button", "home destination", "homepage", "panda home", "home")
        val showSearchNav = !isSearching || rowSearchEngine || rowHomeDest

        // Privacy & security rows
        val rowTracking = matchesSearch("tracking prevention", "trackers", "cryptominers", "fingerprinters", "basic", "balanced", "strict")
        val rowClearData = matchesSearch("clear browsing data", "clear history", "cache", "cookies", "delete data", "clear data")
        val rowDnt = matchesSearch("do not track", "dnt", "sec-gpc", "global privacy control", "send do not track")
        val rowCookies = matchesSearch("reject cookie settings", "cookie", "cookies", "cookie policy", "essential only", "reject all", "allow all")
        val rowSiteSettings = matchesSearch("site settings", "permissions", "javascript", "popups", "location", "camera", "microphone", "notifications", "auto-revoke", "motion sensors")
        val rowMediaStream = matchesSearch("media & streaming", "media", "streaming", "sponsorblock", "youtube", "dislike", "enhancer", "drm", "background play", "resolution", "cinema")
        val showPrivacySec = !isSearching || rowTracking || rowClearData || rowDnt || rowCookies || rowSiteSettings || rowMediaStream

        // Display & appearance rows
        val rowTheme = matchesSearch("display, theme & haptics", "display", "theme", "dark mode", "light mode", "amoled", "black", "colors", "accent")
        val rowToolbarLayout = matchesSearch("address bar & toolbar layout", "address bar", "toolbar", "top", "bottom", "classic", "floating", "layout")
        val showDisplay = !isSearching || rowTheme || rowToolbarLayout

        // Backup & restore rows
        val rowExport = matchesSearch("export settings", "backup", "export", "tweaks", "pandasafe")
        val rowRestore = matchesSearch("import settings", "restore", "import", "restore settings")
        val showBackup = !isSearching || rowExport || rowRestore

        // About row & Developer Tools
        val rowDevTools = matchesSearch("developer tools", "web inspector", "eruda", "usb remote debugging", "flags", "experimental flags", "panda://flags")
        val rowAbout = matchesSearch("about panda", "about", "version", "agnish chatterjee", "developer", "licenses", "legal") || rowDevTools
        val showAbout = !isSearching || rowAbout

        // All 11 Quick Tools indexing
        val toolNewPrivateTab = isSearching && matchesSearch("new private tab", "private", "incognito", "secret", "tab")
        val toolHistory = isSearching && matchesSearch("history", "recent", "visited", "browsing")
        val toolBookmarks = isSearching && matchesSearch("bookmarks", "bookmark", "favorite", "favorites", "saved", "star")
        val toolDownloads = isSearching && matchesSearch("downloads", "download", "files", "apk")
        val toolShare = isSearching && matchesSearch("share", "send", "link", "copy url")
        val toolFindOnPage = isSearching && matchesSearch("find on page", "find", "search page", "ctrl+f", "text")
        val toolDesktopSite = isSearching && matchesSearch("desktop site", "desktop", "pc", "computer", "request desktop")
        val toolZoomPage = isSearching && matchesSearch("zoom page", "zoom", "text size", "scale", "font")
        val toolTranslate = isSearching && matchesSearch("translate", "language")
        val toolReadingMode = isSearching && matchesSearch("reading mode", "reading", "reader", "article", "simplify")
        val toolCustomizeToolbar = isSearching && matchesSearch("customise toolbar", "customize toolbar", "customise", "customize", "toolbar", "buttons", "icons", "layout")
        val hasAnyQuickTool = toolNewPrivateTab || toolHistory || toolBookmarks || toolDownloads || toolShare || toolFindOnPage || toolDesktopSite || toolZoomPage || toolTranslate || toolReadingMode || toolCustomizeToolbar

        val showShield = !isSearching || rowShield
        val showDownloads = !isSearching || rowDownloads

        val hasAnyMatch = (if (isSearching) rowShield else true) || (if (isSearching) rowDownloads else true) || showBrowsing || showSearchNav || showPrivacySec || showDisplay || showBackup || showAbout || hasAnyQuickTool

        androidx.compose.runtime.LaunchedEffect(hasAnyMatch, searchQuery) {
            if (searchQuery.isNotBlank()) {
                if (hasAnyMatch) {
                    HapticsManager.performTap(context, settings.hapticIntensity)
                } else {
                    HapticsManager.performBoundary(context, settings.hapticIntensity)
                }
            }
        }

        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawVerticalScrollbar(scrollState)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 84.dp)
                    .navigationBarsPadding()
            ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Browser Settings",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                BouncyIconButton(onClick = {
                    triggerTapHaptic()
                    onDismiss()
                }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (showShield) {
                Spacer(modifier = Modifier.height(14.dp))

                // 1. Privacy Shield Hero Card with Tap Tooltip (Enlarged to fill space when default browser is set)
                OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
                    .clip(RoundedCornerShape(24.dp))
                    .bouncyClick(cornerRadius = 24.dp) {
                        triggerTapHaptic()
                        showBlockedTrackersDialog = true
                    },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDefaultBrowser) 0.95f else 0.85f)
                ),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(if (isDefaultBrowser) 24.dp else 20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(if (isDefaultBrowser) 60.dp else 54.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shield,
                                        contentDescription = "Panda Shield",
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(if (isDefaultBrowser) 34.dp else 30.dp)
                                    )
                                }
                            }
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Panda Privacy Shield",
                                        style = if (isDefaultBrowser) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    BouncyIconButton(
                                        onClick = {
                                            triggerTapHaptic()
                                            showShieldTooltip = !showShieldTooltip
                                        },
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Info,
                                            contentDescription = "Shield Info",
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "$activeTabBlockedCount Trackers & Ads Blocked",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // Interactive Tooltip / Info Banner
                    AnimatedVisibility(
                        visible = showShieldTooltip,
                        enter = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)),
                        exit = fadeOut(spring(stiffness = Spring.StiffnessMediumLow))
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "Panda Privacy Shield intercepts third-party trackers, ad scripts, and telemetry beacons at the socket layer (shouldInterceptRequest) using an O(k) Reverse Domain Trie. No JavaScript is injected into web pages, ensuring zero DOM slowdown and maximum browser execution speed.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            }

            // If browser is NOT default, show compact default browser setting card below shield
            AnimatedVisibility(
                visible = !isDefaultBrowser,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .bouncyClick(cornerRadius = 16.dp) {
                                requestDefaultBrowser()
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        ),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Public,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = "Set as Default Browser",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Open web links automatically with Panda",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            FilledTonalButton(
                                onClick = { requestDefaultBrowser() },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text("Set Default", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
            }

            if (hasAnyQuickTool) {
                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Quick Tools & Tiles",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        var hasRenderedPrev = false
                        fun needDivider(): Boolean {
                            val r = hasRenderedPrev
                            hasRenderedPrev = true
                            return r
                        }

                        if (toolNewPrivateTab) {
                            if (needDivider()) HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            VerticalNavigationRow(
                                icon = Icons.Rounded.VisibilityOff,
                                title = "New Private Tab",
                                subtitle = "Open private tab with isolated cookies & storage",
                                onClick = {
                                    triggerTapHaptic()
                                    onDismiss()
                                    onNewPrivateTab()
                                }
                            )
                        }
                        if (toolHistory) {
                            if (needDivider()) HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            VerticalNavigationRow(
                                icon = Icons.Rounded.History,
                                title = "History",
                                subtitle = "View and manage recent browsing history",
                                onClick = {
                                    triggerTapHaptic()
                                    onDismiss()
                                    onHistory()
                                }
                            )
                        }
                        if (toolBookmarks) {
                            if (needDivider()) HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            VerticalNavigationRow(
                                icon = Icons.Rounded.Bookmark,
                                title = "Bookmarks",
                                subtitle = "Access saved favorite pages and reading list",
                                onClick = {
                                    triggerTapHaptic()
                                    onDismiss()
                                    onBookmarks()
                                }
                            )
                        }
                        if (toolDownloads) {
                            if (needDivider()) HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            VerticalNavigationRow(
                                icon = Icons.Rounded.Download,
                                title = "Downloads",
                                subtitle = "View active downloads and saved files",
                                onClick = {
                                    triggerTapHaptic()
                                    onDismiss()
                                    onDownloads()
                                }
                            )
                        }
                        if (toolShare) {
                            if (needDivider()) HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            VerticalNavigationRow(
                                icon = Icons.Rounded.Share,
                                title = "Share",
                                subtitle = "Share webpage URL, copy link, or nearby share",
                                onInfoClick = {
                                    triggerTapHaptic()
                                    infoDialogTitle = "Share"
                                    infoDialogMessage = "Share the active webpage with Quick Share to any nearby phone, tablet, or Windows PC, copy to clipboard, or share through installed apps."
                                },
                                onClick = {
                                    triggerTapHaptic()
                                    onDismiss()
                                    onShare()
                                }
                            )
                        }
                        if (toolFindOnPage) {
                            if (needDivider()) HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            VerticalNavigationRow(
                                icon = Icons.Rounded.FindInPage,
                                title = "Find on Page",
                                subtitle = "Search and highlight text on current webpage",
                                onClick = {
                                    triggerTapHaptic()
                                    onDismiss()
                                    onFindOnPage()
                                }
                            )
                        }
                        if (toolDesktopSite) {
                            if (needDivider()) HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            VerticalNavigationRow(
                                icon = Icons.Rounded.DesktopWindows,
                                title = if (settings.isDesktopSite) "Desktop Site (Active)" else "Desktop Site",
                                subtitle = "Request full desktop PC layout instead of mobile view",
                                onInfoClick = {
                                    triggerTapHaptic()
                                    infoDialogTitle = "Desktop Site"
                                    infoDialogMessage = "Toggles the browser user-agent to request the full desktop version of websites rather than the mobile-optimized layout."
                                },
                                onClick = {
                                    triggerTapHaptic()
                                    onToggleDesktopSite()
                                }
                            )
                        }
                        if (toolZoomPage) {
                            if (needDivider()) HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            VerticalNavigationRow(
                                icon = Icons.Rounded.ZoomIn,
                                title = "Zoom Page",
                                subtitle = "Adjust text scale and magnification (50%–300%)",
                                onInfoClick = {
                                    triggerTapHaptic()
                                    infoDialogTitle = "Page Zoom"
                                    infoDialogMessage = "Magnifies or reduces the text and content scale of web pages (from 50% up to 300%)."
                                },
                                onClick = {
                                    triggerTapHaptic()
                                    onDismiss()
                                    onZoom()
                                }
                            )
                        }
                        if (toolTranslate) {
                            if (needDivider()) HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            VerticalNavigationRow(
                                icon = Icons.Rounded.Translate,
                                title = "Translate",
                                subtitle = "Translate page content using on-device or cloud translation",
                                onInfoClick = {
                                    triggerTapHaptic()
                                    infoDialogTitle = "Translate"
                                    infoDialogMessage = "Translates webpage text into your chosen language using translation tools."
                                },
                                onClick = {
                                    triggerTapHaptic()
                                    onDismiss()
                                    onTranslate()
                                }
                            )
                        }
                        if (toolReadingMode) {
                            if (needDivider()) HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            VerticalNavigationRow(
                                icon = Icons.Rounded.AutoStories,
                                title = "Reading Mode",
                                subtitle = "Distraction-free article view without clutter or sidebars",
                                onInfoClick = {
                                    triggerTapHaptic()
                                    infoDialogTitle = "Reading Mode"
                                    infoDialogMessage = "Simplifies web articles into a clean, legible layout without sidebars, popups, or cluttered formatting."
                                },
                                onClick = {
                                    triggerTapHaptic()
                                    onDismiss()
                                    onReadingMode()
                                }
                            )
                        }
                        if (toolCustomizeToolbar) {
                            if (needDivider()) HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            VerticalNavigationRow(
                                icon = Icons.Rounded.Tune,
                                title = "Customise Toolbar",
                                subtitle = "Customize action buttons and layout of bottom toolbar",
                                onClick = {
                                    triggerTapHaptic()
                                    onDismiss()
                                    onCustomizeMenu()
                                }
                            )
                        }
                    }
                }
            }

            if (showDownloads) {
                Spacer(modifier = Modifier.height(20.dp))

                // 1st Major Section: Downloads & Network
                Text(
                    text = "Downloads & Network",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Download Settings Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .bouncyClick(cornerRadius = 12.dp) {
                                triggerTapHaptic()
                                isDownloadSettingsOpen = true
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Folder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "Download Settings",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Location, prompt, parallel downloading & auto-open",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // View Downloads Page
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .bouncyClick(cornerRadius = 12.dp) {
                                triggerTapHaptic()
                                onDownloads()
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "Downloads",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Manage downloaded files & active transfers",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            }

            if (showBrowsing) {
                Spacer(modifier = Modifier.height(20.dp))

                // 2nd Major Section: Browsing Experience
                Text(
                    text = "Browsing Experience",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    var hasRenderedPrev = false
                    fun needDivider(): Boolean {
                        val r = hasRenderedPrev
                        hasRenderedPrev = true
                        return r
                    }

                    if (!isSearching || rowQuickTools) {
                        if (needDivider()) HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        VerticalNavigationRow(
                            icon = Icons.Rounded.Dashboard,
                            title = "Quick Tools & Tiles",
                            subtitle = "Private tab, history, bookmarks, downloads, zoom, translate & reader",
                            onClick = {
                                triggerTapHaptic()
                                isQuickToolsOpen = true
                            }
                        )
                    }

                    if (!isSearching || rowTabMgmt) {
                        if (needDivider()) HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        VerticalNavigationRow(
                            icon = Icons.Rounded.Tab,
                            title = "Tab Management",
                            subtitle = "Swipe to close, close all tabs behavior & background freeze",
                            onClick = {
                                triggerTapHaptic()
                                isTabSettingsOpen = true
                            }
                        )
                    }

                    if (!isSearching || rowHistory) {
                        if (needDivider()) HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        VerticalNavigationRow(
                            icon = Icons.Rounded.History,
                            title = "Browsing History",
                            subtitle = "View history, clear history, or set never keep history",
                            onClick = {
                                triggerTapHaptic()
                                onHistory()
                            }
                        )
                    }
                }
            }
            }

            if (showSearchNav) {
                Spacer(modifier = Modifier.height(20.dp))

                // 3rd Major Section: Search & Navigation
                Text(
                    text = "Search & Navigation",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    var hasRenderedNavPrev = false
                    fun needNavDivider(): Boolean {
                        val r = hasRenderedNavPrev
                        hasRenderedNavPrev = true
                        return r
                    }

                    if (!isSearching || rowSearchEngine) {
                        if (needNavDivider()) HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        VerticalNavigationRow(
                            icon = Icons.Rounded.Search,
                            title = "Search Engine (${settings.selectedSearchEngine.name})",
                            subtitle = "Default search engine for address bar queries",
                            onClick = {
                                triggerTapHaptic()
                                showEngineSelectionDialog = true
                            }
                        )
                    }

                    if (!isSearching || rowHomeDest) {
                        if (needNavDivider()) HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        VerticalNavigationRow(
                            icon = Icons.Rounded.Home,
                            title = "Home Destination",
                            subtitle = when (settings.homeUrlType) {
                                "PANDA_HOME" -> "Panda Home Screen"
                                "SEARCH_ENGINE" -> "Default search engine homepage"
                                else -> settings.customHomeUrl
                            },
                            onClick = {
                                triggerTapHaptic()
                                showHomeDestinationDialog = true
                            }
                        )
                    }
                }
            }
            }

            if (showPrivacySec) {
                Spacer(modifier = Modifier.height(20.dp))

                // 4th Major Section: Privacy & Security
                Text(
                    text = "Privacy & Security",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    var hasPrivacyPrev = false
                    fun needPrivacyDivider(): Boolean {
                        val r = hasPrivacyPrev
                        hasPrivacyPrev = true
                        return r
                    }

                    if (!isSearching || rowTracking) {
                        if (needPrivacyDivider()) HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        // Tracking Prevention (Shield with crossed swords icon)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_shield_swords),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "Tracking Prevention",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            BouncyIconButton(
                                onClick = {
                                    triggerTapHaptic()
                                    infoDialogTitle = "Tracking Prevention"
                                    infoDialogMessage = "• Basic: Blocks known cryptominers and fingerprinters. Minimal impact on website layouts.\n\n• Balanced (Default): Intercepts third-party trackers, telemetry beacons, and intrusive tracking ads. Optimal blend of privacy and web compatibility.\n\n• Strict: Blocks virtually all third-party tracking scripts, social widgets, and ad networks across every site."
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = "Info",
                                    tint = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = when (settings.trackingPreventionLevel) {
                                TrackingPreventionLevel.BASIC -> "Basic — Blocks cryptominers & fingerprinters"
                                TrackingPreventionLevel.BALANCED -> "Balanced (Recommended) — Blocks trackers, ads & telemetry (Default)"
                                TrackingPreventionLevel.STRICT -> "Strict — Blocks virtually all trackers & social widgets"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemeOptionChip(
                                label = "Basic",
                                isSelected = settings.trackingPreventionLevel == TrackingPreventionLevel.BASIC,
                                fontSize = 11.5.sp,
                                horizontalPadding = 4.dp,
                                onClick = {
                                    triggerTapHaptic()
                                    settings.trackingPreventionLevel = TrackingPreventionLevel.BASIC
                                },
                                modifier = Modifier.weight(1f)
                            )
                            ThemeOptionChip(
                                label = "Balanced",
                                isSelected = settings.trackingPreventionLevel == TrackingPreventionLevel.BALANCED,
                                fontSize = 11.5.sp,
                                horizontalPadding = 4.dp,
                                onClick = {
                                    triggerTapHaptic()
                                    settings.trackingPreventionLevel = TrackingPreventionLevel.BALANCED
                                },
                                modifier = Modifier.weight(1f)
                            )
                            ThemeOptionChip(
                                label = "Strict",
                                isSelected = settings.trackingPreventionLevel == TrackingPreventionLevel.STRICT,
                                fontSize = 11.5.sp,
                                horizontalPadding = 4.dp,
                                onClick = {
                                    triggerTapHaptic()
                                    settings.trackingPreventionLevel = TrackingPreventionLevel.STRICT
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (!isSearching || rowClearData) {
                        if (needPrivacyDivider()) HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        // Clear Browsing Data
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .bouncyClick(cornerRadius = 12.dp) {
                                    triggerTapHaptic()
                                    showClearDataDialog = true
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Column {
                                    Text(
                                        text = "Clear Browsing Data",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Clear history, cookies, cache, and downloads",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    if (!isSearching || rowDnt) {
                        if (needPrivacyDivider()) HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        // Privacy (DNT & Cookies)
                        Text(
                            text = "Privacy",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Send Do Not Track Request Toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .bouncyClick(cornerRadius = 12.dp) {
                                    triggerTapHaptic()
                                    settings.sendDoNotTrack = !settings.sendDoNotTrack
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VisibilityOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "Send Do Not Track Request",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        BouncyIconButton(
                                            onClick = {
                                                triggerTapHaptic()
                                                infoDialogTitle = "Do Not Track (DNT)"
                                                infoDialogMessage = "Informs websites, advertisers, and tracking networks that you do not want your web browsing activity, queries, and history tracked across different domains.\n\nPanda transmits the DNT: 1 and Sec-GPC: 1 (Global Privacy Control) headers with all web requests."
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Info,
                                                contentDescription = "Info",
                                                tint = MaterialTheme.colorScheme.outline,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = if (settings.sendDoNotTrack) "Active (DNT: 1 & Sec-GPC: 1)" else "Disabled",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = settings.sendDoNotTrack,
                                onCheckedChange = {
                                    triggerTapHaptic()
                                    settings.sendDoNotTrack = it
                                }
                            )
                        }
                    }

                    if (!isSearching || rowCookies) {
                        if (needPrivacyDivider()) HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        // Reject Cookie Settings (Cookie icon instead of Shield)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_cookie),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "Reject Cookie Settings",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            BouncyIconButton(
                                onClick = {
                                    triggerTapHaptic()
                                    infoDialogTitle = "Reject Cookie Settings"
                                    infoDialogMessage = "• Essential Only (Default): Rejects non-essential third-party tracking cookies across websites while preserving essential first-party cookies for logins and site preferences.\n\n• Reject All: Blocks all cookies completely across every website.\n\n• Allow All: Accepts both first-party and third-party cookies."
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = "Info",
                                    tint = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = when (settings.cookiePolicy) {
                                CookiePolicy.ESSENTIAL_ONLY -> "Only essential cookies accepted; 3rd-party trackers blocked (Default)"
                                CookiePolicy.BLOCK_ALL -> "All cookies rejected and blocked"
                                CookiePolicy.ALLOW_ALL -> "All cookies accepted (including 3rd-party)"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ThemeOptionChip(
                                label = "Essential Only",
                                isSelected = settings.cookiePolicy == CookiePolicy.ESSENTIAL_ONLY,
                                fontSize = 11.sp,
                                horizontalPadding = 2.dp,
                                onClick = {
                                    triggerTapHaptic()
                                    settings.cookiePolicy = CookiePolicy.ESSENTIAL_ONLY
                                    val cm = android.webkit.CookieManager.getInstance()
                                    cm.setAcceptCookie(true)
                                    cm.flush()
                                },
                                modifier = Modifier.weight(1.2f)
                            )
                            ThemeOptionChip(
                                label = "Reject All",
                                isSelected = settings.cookiePolicy == CookiePolicy.BLOCK_ALL,
                                fontSize = 11.sp,
                                horizontalPadding = 2.dp,
                                onClick = {
                                    triggerTapHaptic()
                                    settings.cookiePolicy = CookiePolicy.BLOCK_ALL
                                    val cm = android.webkit.CookieManager.getInstance()
                                    cm.setAcceptCookie(false)
                                    cm.flush()
                                },
                                modifier = Modifier.weight(1f)
                            )
                            ThemeOptionChip(
                                label = "Allow All",
                                isSelected = settings.cookiePolicy == CookiePolicy.ALLOW_ALL,
                                fontSize = 11.sp,
                                horizontalPadding = 2.dp,
                                onClick = {
                                    triggerTapHaptic()
                                    settings.cookiePolicy = CookiePolicy.ALLOW_ALL
                                    val cm = android.webkit.CookieManager.getInstance()
                                    cm.setAcceptCookie(true)
                                    cm.flush()
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (!isSearching || rowSiteSettings) {
                        if (needPrivacyDivider()) HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        // Site Settings Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .bouncyClick(cornerRadius = 12.dp) {
                                    triggerTapHaptic()
                                    isSiteSettingsOpen = true
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Column {
                                    Text(
                                        text = "Site Settings",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Permissions, JavaScript, popups & auto-revocation",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    if (!isSearching || rowMediaStream) {
                        if (needPrivacyDivider()) HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        // Media & Streaming Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .bouncyClick(cornerRadius = 12.dp) {
                                    triggerTapHaptic()
                                    isMediaSettingsOpen = true
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Column {
                                    Text(
                                        text = "Media & Streaming",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "SponsorBlock, YouTube dislike, DRM, background play & resolution",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
            }

            if (showDisplay) {
                Spacer(modifier = Modifier.height(20.dp))

                // 5th Major Section: Display & Appearance
                Text(
                    text = "Display & Appearance",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    var hasDisplayPrev = false
                    fun needDisplayDivider(): Boolean {
                        val r = hasDisplayPrev
                        hasDisplayPrev = true
                        return r
                    }

                    if (!isSearching || rowTheme) {
                        if (needDisplayDivider()) HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        VerticalNavigationRow(
                            icon = Icons.Rounded.Palette,
                            title = "Display, Theme & Haptics",
                            subtitle = "Theme mode, AMOLED black, colors, animations & vibration",
                            onClick = {
                                triggerTapHaptic()
                                isDisplayThemeOpen = true
                            }
                        )
                    }

                    if (rowToolbarLayout) {
                        if (needDisplayDivider()) HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        VerticalNavigationRow(
                            icon = Icons.Rounded.ViewStream,
                            title = "Address Bar & Toolbar Layout (${if (settings.toolbarPosition == ToolbarPosition.TOP) "Classic Top" else "Floating Bottom"})",
                            subtitle = "Switch between modern floating bottom bar or classic docked top bar",
                            onClick = {
                                triggerTapHaptic()
                                isDisplayThemeOpen = true
                            }
                        )
                    }
                }
            }
            }

            if (showBackup) {
                Spacer(modifier = Modifier.height(20.dp))

                // 6th Section: Backup & Restore
                Text(
                    text = "Backup & Restore",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    var hasBackupPrev = false
                    fun needBackupDivider(): Boolean {
                        val r = hasBackupPrev
                        hasBackupPrev = true
                        return r
                    }

                    if (!isSearching || rowExport) {
                        if (needBackupDivider()) HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        VerticalNavigationRow(
                            icon = Icons.AutoMirrored.Rounded.Logout,
                            title = "Export Settings & Tweaks",
                            subtitle = "Backup browser preferences and tweaks to a file",
                            onClick = {
                                triggerTapHaptic()
                                showExportDialog = true
                            }
                        )
                    }

                    if (!isSearching || rowRestore) {
                        if (needBackupDivider()) HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        VerticalNavigationRow(
                            icon = Icons.AutoMirrored.Rounded.Login,
                            title = "Import Settings & Tweaks",
                            subtitle = "Restore all tweaks from a previously saved backup",
                            onClick = {
                                triggerTapHaptic()
                                openDocumentLauncher.launch(arrayOf("*/*"))
                            }
                        )
                    }
                }
            }
            }

            if (showAbout) {
                Spacer(modifier = Modifier.height(20.dp))

                // Developer Tools Section
                Text(
                    text = "Developer Tools",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Enable Web Inspector",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Exposes 'Inspect Page' & 'View Source' in menus and quick tools.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.isWebInspectorEnabled,
                                onCheckedChange = {
                                    triggerTapHaptic()
                                    settings.isWebInspectorEnabled = it
                                }
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "USB Remote Debugging",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Allows chrome://inspect on desktop PC via USB ADB.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.isUsbDebuggingEnabled,
                                onCheckedChange = { enabled ->
                                    triggerTapHaptic()
                                    settings.isUsbDebuggingEnabled = enabled
                                    try {
                                        android.webkit.WebView.setWebContentsDebuggingEnabled(enabled)
                                    } catch (_: Throwable) {}
                                }
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    triggerTapHaptic()
                                    onDismiss()
                                    onOpenFlags()
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Experimental Flags (panda://flags)",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Configure experimental PandaBrowser features & runtime flags.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 7th Major Section: About
                Text(
                    text = "About",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .bouncyClick(cornerRadius = 12.dp) {
                                triggerTapHaptic()
                                isAboutOpen = true
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "About Panda",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "V${BuildConfig.VERSION_NAME} • Made by Agnish Chatterjee",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            }

            if (!hasAnyMatch) {
                Spacer(modifier = Modifier.height(24.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Text(
                            text = "No settings found for \"$searchQuery\"",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Try searching for privacy, downloads, tab, search engine, theme, sponsorblock, or media.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        FilledTonalButton(
                            onClick = {
                                triggerTapHaptic()
                                searchQuery = ""
                                isSearchActive = false
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Clear Search", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            }

            // Floating Settings Search Bar (Mimics address and tool bar UX, shrinks down as scrolled, animations & haptics)
            val isScrollScrolled = scrollState.isScrollInProgress || scrollState.value > 50
            val searchPillPaddingHorizontal by animateDpAsState(
                targetValue = if (isScrollScrolled && !isSearchActive && searchQuery.isBlank()) 44.dp else 16.dp,
                animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "SearchPillPadding"
            )
            val searchPillHeight by animateDpAsState(
                targetValue = if (isScrollScrolled && !isSearchActive && searchQuery.isBlank()) 44.dp else 52.dp,
                animationSpec = spring(stiffness = Spring.StiffnessLow),
                label = "SearchPillHeight"
            )

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(horizontal = searchPillPaddingHorizontal, vertical = 10.dp)
                    .fillMaxWidth()
                    .height(searchPillHeight),
                shape = RoundedCornerShape(26.dp),
                tonalElevation = 6.dp,
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.95f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search Settings",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )

                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = if (isScrollScrolled && !isSearchActive) "Search..." else "Search settings...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = {
                                searchQuery = it
                                isSearchActive = true
                                HapticsManager.performTick(context, settings.hapticIntensity)
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (searchQuery.isNotEmpty()) {
                        BouncyIconButton(
                            onClick = {
                                triggerTapHaptic()
                                searchQuery = ""
                                isSearchActive = false
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal Sub-Sheets
    QuickToolsSheet(
        visible = isQuickToolsOpen,
        settings = settings,
        onDismiss = { isQuickToolsOpen = false },
        onNewPrivateTab = {
            isQuickToolsOpen = false
            onDismiss()
            onNewPrivateTab()
        },
        onHistory = {
            isQuickToolsOpen = false
            onDismiss()
            onHistory()
        },
        onRecentlyClosedTabs = {
            isQuickToolsOpen = false
            onDismiss()
        },
        onDownloads = {
            isQuickToolsOpen = false
            onDismiss()
            onDownloads()
        },
        onBookmarks = {
            isQuickToolsOpen = false
            onDismiss()
            onBookmarks()
        },
        onFindOnPage = {
            isQuickToolsOpen = false
            onDismiss()
            onFindOnPage()
        },
        onToggleDesktopSite = onToggleDesktopSite,
        onZoom = {
            isQuickToolsOpen = false
            onDismiss()
            onZoom()
        },
        onTranslate = {
            isQuickToolsOpen = false
            onDismiss()
            onTranslate()
        },
        onReadingMode = {
            isQuickToolsOpen = false
            onDismiss()
            onReadingMode()
        },
        onShare = {
            isQuickToolsOpen = false
            onDismiss()
            onShare()
        },
        onInspectPage = {
            isQuickToolsOpen = false
            onDismiss()
        },
        onViewSource = {
            isQuickToolsOpen = false
            onDismiss()
        },
        onCustomizeToolbar = {
            isQuickToolsOpen = false
            onDismiss()
            onCustomizeMenu()
        }
    )

    TabSettingsSheet(
        visible = isTabSettingsOpen,
        settings = settings,
        onDismiss = { isTabSettingsOpen = false }
    )

    DisplayAndThemeSheet(
        visible = isDisplayThemeOpen,
        settings = settings,
        onDismiss = { isDisplayThemeOpen = false },
        onOpenLanguageDialog = { showLanguageDialog = true },
        onOpenCustomizeToolbar = {
            isDisplayThemeOpen = false
            onDismiss()
            onCustomizeMenu()
        }
    )

    SiteSettingsSheet(
        visible = isSiteSettingsOpen,
        settings = settings,
        onDismiss = { isSiteSettingsOpen = false }
    )

    MediaSettingsSheet(
        visible = isMediaSettingsOpen,
        settings = settings,
        onDismiss = { isMediaSettingsOpen = false }
    )

    DownloadSettingsSheet(
        visible = isDownloadSettingsOpen,
        settings = settings,
        onDismiss = { isDownloadSettingsOpen = false }
    )

    AboutSheet(
        visible = isAboutOpen,
        onDismiss = {
            triggerTapHaptic()
            isAboutOpen = false
        }
    )

    // Interactive "i" Information Popup Dialog
    if (infoDialogTitle != null && infoDialogMessage != null) {
        AlertDialog(
            onDismissRequest = {
                infoDialogTitle = null
                infoDialogMessage = null
            },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline
                )
            },
            title = {
                Text(text = infoDialogTitle ?: "", fontWeight = FontWeight.Bold)
            },
            text = {
                Text(text = infoDialogMessage ?: "", style = MaterialTheme.typography.bodyMedium)
            },
            confirmButton = {
                TextButton(onClick = {
                    triggerTapHaptic()
                    infoDialogTitle = null
                    infoDialogMessage = null
                }) {
                    Text("Got it")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    // Clear Browsing Data Dialog
    if (showClearDataDialog) {
        AlertDialog(
            onDismissRequest = {
                triggerTapHaptic()
                showClearDataDialog = false
            },
            icon = {
                Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            },
            title = {
                Text("Clear Browsing Data", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Choose what browsing artifacts to erase from Panda:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .bouncyClick(cornerRadius = 8.dp) {
                                triggerTapHaptic()
                                clearAllDataMode = true
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = clearAllDataMode,
                            onClick = {
                                triggerTapHaptic()
                                clearAllDataMode = true
                            }
                        )
                        Column(modifier = Modifier.padding(start = 8.dp)) {
                            Text("Clear all (Recommended)", fontWeight = FontWeight.SemiBold)
                            Text("Erase history, cookies, cache, site storage, and downloads in one tap.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .bouncyClick(cornerRadius = 8.dp) {
                                triggerTapHaptic()
                                clearAllDataMode = false
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = !clearAllDataMode,
                            onClick = {
                                triggerTapHaptic()
                                clearAllDataMode = false
                            }
                        )
                        Column(modifier = Modifier.padding(start = 8.dp)) {
                            Text("Choose what to clear", fontWeight = FontWeight.SemiBold)
                            Text("Select specific types of data to erase.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    if (!clearAllDataMode) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(modifier = Modifier.padding(start = 16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = clearHistoryChecked, onCheckedChange = { clearHistoryChecked = it; triggerTapHaptic() })
                                Text("Browsing History", style = MaterialTheme.typography.bodyMedium)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = clearCookiesChecked, onCheckedChange = { clearCookiesChecked = it; triggerTapHaptic() })
                                Text("Cookies & Site Data", style = MaterialTheme.typography.bodyMedium)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = clearCacheChecked, onCheckedChange = { clearCacheChecked = it; triggerTapHaptic() })
                                Text("Cached Images & Files", style = MaterialTheme.typography.bodyMedium)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = clearStorageChecked, onCheckedChange = { clearStorageChecked = it; triggerTapHaptic() })
                                Text("Site Storage & Form Data", style = MaterialTheme.typography.bodyMedium)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = clearDownloadsChecked, onCheckedChange = { clearDownloadsChecked = it; triggerTapHaptic() })
                                Text("Download History", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        triggerTapHaptic()
                        if (clearAllDataMode) {
                            onClearBrowsingData?.invoke(true, true, true, true, true)
                        } else {
                            onClearBrowsingData?.invoke(
                                clearHistoryChecked,
                                clearCookiesChecked,
                                clearCacheChecked,
                                clearStorageChecked,
                                clearDownloadsChecked
                            )
                        }
                        showClearDataDialog = false
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Clear Now")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    triggerTapHaptic()
                    showClearDataDialog = false
                }) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    // Language Dialog
    if (showLanguageDialog) {
        val coroutineScope = rememberCoroutineScope()
        AlertDialog(
            onDismissRequest = {
                triggerTapHaptic()
                showLanguageDialog = false
            },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Language,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Browser Language",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "Websites and search engines will display content in this language.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    BrowserLanguage.supportedLanguages.forEach { lang ->
                        val isSelected = settings.selectedLanguageCode == lang.code
                        val isDownloaded = settings.isLanguageDownloaded(lang.code)
                        val isDownloading = downloadingLanguageCode == lang.code

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = isDownloaded && !isDownloading) {
                                    triggerTapHaptic()
                                    settings.selectedLanguageCode = lang.code
                                    try {
                                        android.webkit.CookieManager.getInstance().setCookie(
                                            "https://www.google.com",
                                            "PREF=hl=${settings.getLanguageCode()}; path=/; domain=.google.com"
                                        )
                                    } catch (_: Exception) {}
                                    showLanguageDialog = false
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = lang.displayName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (lang.isPreinstalled) "${lang.nativeName} • Preinstalled"
                                           else if (isDownloaded) "${lang.nativeName} • Downloaded"
                                           else "${lang.nativeName} • ${lang.downloadSizeMb} MB",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }

                            if (isDownloading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.5.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else if (isDownloaded) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        triggerTapHaptic()
                                        settings.selectedLanguageCode = lang.code
                                        try {
                                            android.webkit.CookieManager.getInstance().setCookie(
                                                "https://www.google.com",
                                                "PREF=hl=${settings.getLanguageCode()}; path=/; domain=.google.com"
                                            )
                                        } catch (_: Exception) {}
                                        showLanguageDialog = false
                                    }
                                )
                            } else {
                                FilledTonalButton(
                                    onClick = {
                                        triggerTapHaptic()
                                        downloadingLanguageCode = lang.code
                                        coroutineScope.launch {
                                            kotlinx.coroutines.delay(650)
                                            settings.markLanguageDownloaded(lang.code)
                                            settings.selectedLanguageCode = lang.code
                                            downloadingLanguageCode = null
                                            triggerTapHaptic()
                                            try {
                                                android.webkit.CookieManager.getInstance().setCookie(
                                                    "https://www.google.com",
                                                    "PREF=hl=${settings.getLanguageCode()}; path=/; domain=.google.com"
                                                )
                                            } catch (_: Exception) {}
                                            showLanguageDialog = false
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Download,
                                        contentDescription = "Download",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Download", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        triggerTapHaptic()
                        showLanguageDialog = false
                    }
                ) {
                    Text("Close")
                }
            },
            shape = RoundedCornerShape(28.dp)
        )
    }

    // Dialog for Selecting Search Engine
    if (showEngineSelectionDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showEngineSelectionDialog = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Choose Search Engine",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        BouncyIconButton(onClick = { showEngineSelectionDialog = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    settings.searchEngines.forEach { engine ->
                        val isSelected = engine.id == settings.selectedSearchEngine.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .bouncyClick(cornerRadius = 12.dp) {
                                    triggerTapHaptic()
                                    settings.selectedSearchEngine = engine
                                    settings.saveToPreferences(context)
                                    showEngineSelectionDialog = false
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        triggerTapHaptic()
                                        settings.selectedSearchEngine = engine
                                        settings.saveToPreferences(context)
                                        showEngineSelectionDialog = false
                                    }
                                )
                                Column {
                                    Text(
                                        text = engine.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = engine.queryUrlTemplate,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                // Edit button for any search engine (preloaded or custom)
                                BouncyIconButton(
                                    onClick = {
                                        triggerTapHaptic()
                                        editingEngine = engine
                                        editEngineName = engine.name
                                        editEngineUrl = engine.queryUrlTemplate
                                        showEditEngineDialog = true
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Edit Engine",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }

                                // Delete button for any search engine if more than 1 engine remains
                                if (settings.searchEngines.size > 1) {
                                    BouncyIconButton(
                                        onClick = {
                                            triggerTapHaptic()
                                            settings.removeSearchEngine(engine.id)
                                            settings.saveToPreferences(context)
                                        },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "Remove Engine",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    FilledTonalButton(
                        onClick = {
                            triggerTapHaptic()
                            showAddEngineDialog = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Custom Search Engine")
                    }
                }
            }
        }
    }

    // Dialog for Editing Search Engine
    if (showEditEngineDialog && editingEngine != null) {
        val targetEngine = editingEngine!!
        AlertDialog(
            onDismissRequest = { showEditEngineDialog = false },
            icon = {
                Icon(Icons.Rounded.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            },
            title = {
                Text("Edit Search Engine", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = editEngineName,
                        onValueChange = { editEngineName = it },
                        label = { Text("Engine Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = editEngineUrl,
                        onValueChange = { editEngineUrl = it },
                        label = { Text("Search Query URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        triggerTapHaptic()
                        if (editEngineName.isNotBlank() && editEngineUrl.isNotBlank()) {
                            settings.updateSearchEngine(
                                targetEngine.id,
                                editEngineName.trim(),
                                editEngineUrl.trim()
                            )
                            settings.saveToPreferences(context)
                        }
                        showEditEngineDialog = false
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditEngineDialog = false }) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    // Dialog for Selecting Home Destination
    if (showHomeDestinationDialog) {
        var tempHomeType by remember(showHomeDestinationDialog) { mutableStateOf(settings.homeUrlType) }
        var tempCustomUrl by remember(showHomeDestinationDialog) { mutableStateOf(settings.customHomeUrl) }

        androidx.compose.ui.window.Dialog(onDismissRequest = { showHomeDestinationDialog = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Home Button Destination",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        BouncyIconButton(onClick = { showHomeDestinationDialog = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Option 1: Panda Home Screen
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .bouncyClick(cornerRadius = 12.dp) {
                                triggerTapHaptic()
                                tempHomeType = "PANDA_HOME"
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RadioButton(
                            selected = tempHomeType == "PANDA_HOME",
                            onClick = {
                                triggerTapHaptic()
                                tempHomeType = "PANDA_HOME"
                            }
                        )
                        Column {
                            Text(
                                text = "Panda Home Screen",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (tempHomeType == "PANDA_HOME") FontWeight.SemiBold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Aesthetic new tab with clock, weather, quick links & quotes",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    // Option 2: Default Search Engine
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .bouncyClick(cornerRadius = 12.dp) {
                                triggerTapHaptic()
                                tempHomeType = "SEARCH_ENGINE"
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RadioButton(
                            selected = tempHomeType == "SEARCH_ENGINE",
                            onClick = {
                                triggerTapHaptic()
                                tempHomeType = "SEARCH_ENGINE"
                            }
                        )
                        Column {
                            Text(
                                text = "Default Search Engine",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (tempHomeType == "SEARCH_ENGINE") FontWeight.SemiBold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = settings.selectedSearchEngine.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .bouncyClick(cornerRadius = 12.dp) {
                                triggerTapHaptic()
                                tempHomeType = "CUSTOM"
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RadioButton(
                            selected = tempHomeType == "CUSTOM",
                            onClick = {
                                triggerTapHaptic()
                                tempHomeType = "CUSTOM"
                            }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Custom Webpage",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (tempHomeType == "CUSTOM") FontWeight.SemiBold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (tempHomeType == "CUSTOM") {
                                OutlinedTextField(
                                    value = tempCustomUrl,
                                    onValueChange = {
                                        tempCustomUrl = it
                                    },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    placeholder = { Text("https://example.com") }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = {
                                triggerTapHaptic()
                                settings.homeUrlType = tempHomeType
                                settings.customHomeUrl = tempCustomUrl
                                settings.saveToPreferences(context)
                                showHomeDestinationDialog = false
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Done")
                        }
                    }
                }
            }
        }
    }

    // Dialog for Adding a Custom Search Engine
    if (showAddEngineDialog) {
        var engineName by remember { mutableStateOf("") }
        var engineUrl by remember { mutableStateOf("") }
        var isError by remember { mutableStateOf(false) }

        androidx.compose.ui.window.Dialog(onDismissRequest = { showAddEngineDialog = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Add Custom Search Engine",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    OutlinedTextField(
                        value = engineName,
                        onValueChange = {
                            engineName = it
                            isError = false
                        },
                        label = { Text("Engine Name") },
                        placeholder = { Text("e.g. Startpage") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = engineUrl,
                        onValueChange = {
                            engineUrl = it
                            isError = false
                        },
                        label = { Text("Query URL") },
                        placeholder = { Text("https://example.com/search?q=%s") },
                        singleLine = true,
                        isError = isError,
                        supportingText = {
                            Text("Use '%s' where search terms should be inserted.")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showAddEngineDialog = false }) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                triggerTapHaptic()
                                if (engineName.isNotBlank() && engineUrl.isNotBlank()) {
                                    val success = settings.addSearchEngine(engineName, engineUrl)
                                    if (success) {
                                        settings.saveToPreferences(context)
                                        showAddEngineDialog = false
                                    } else {
                                        isError = true
                                    }
                                } else {
                                    isError = true
                                }
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Add Engine")
                        }
                    }
                }
            }
        }
    }

    // Dialog showing real-time blocked trackers and ads
    if (showBlockedTrackersDialog) {
        AlertDialog(
            onDismissRequest = { showBlockedTrackersDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = "Panda Shield",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "Intercepted Trackers & Ads",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                ) {
                    Text(
                        text = "Requests blocked at the network socket layer using Reverse Domain Tries without injecting code into pages.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    if (NetworkFilter.recentBlockedTrackers.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Clean",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "No trackers intercepted yet",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "All web traffic is currently clean.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        val blockedTrackersListState = rememberLazyListState()
                        LazyColumn(
                            state = blockedTrackersListState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .drawVerticalScrollbar(blockedTrackersListState),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(NetworkFilter.recentBlockedTrackers) { item ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f, fill = false)) {
                                            Text(
                                                text = item.domain,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = item.category,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                                            modifier = Modifier.padding(start = 8.dp)
                                        ) {
                                            Text(
                                                text = "Blocked",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        triggerTapHaptic()
                        showBlockedTrackersDialog = false
                    }
                ) {
                    Text("Close")
                }
            },
            dismissButton = {
                if (NetworkFilter.recentBlockedTrackers.isNotEmpty()) {
                    TextButton(
                        onClick = {
                            triggerTapHaptic()
                            NetworkFilter.recentBlockedTrackers.clear()
                        }
                    ) {
                        Text("Clear Log")
                    }
                }
            }
        )
    }

    // Export Settings Dialog (Plan C)
    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            icon = {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            },
            title = {
                Text("Export Settings & Tweaks", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Privacy guarantee notice
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Privacy Guarantee: No logins, passwords, cookies, autofill credentials, or payment data are ever exported. Only your browser preferences and tweaks are included.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Choose what to export:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Category Checkboxes
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { exportIncludeGeneral = !exportIncludeGeneral }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = exportIncludeGeneral, onCheckedChange = { exportIncludeGeneral = it })
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("General Settings & Shields", style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { exportIncludeHome = !exportIncludeHome }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = exportIncludeHome, onCheckedChange = { exportIncludeHome = it })
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Panda Home Screen & Layout", style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { exportIncludeEngines = !exportIncludeEngines }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = exportIncludeEngines, onCheckedChange = { exportIncludeEngines = it })
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Search Engines (Default & Custom)", style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { exportIncludeSiteSettings = !exportIncludeSiteSettings }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = exportIncludeSiteSettings, onCheckedChange = { exportIncludeSiteSettings = it })
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Site Permissions & Exceptions", style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { exportIncludeBookmarks = !exportIncludeBookmarks }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = exportIncludeBookmarks, onCheckedChange = { exportIncludeBookmarks = it })
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Bookmarks", style = MaterialTheme.typography.bodyMedium)
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Password protection toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Protect with Password", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("Encrypt backup with AES-256", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                        }
                        Switch(
                            checked = exportProtectWithPassword,
                            onCheckedChange = { exportProtectWithPassword = it }
                        )
                    }

                    if (exportProtectWithPassword) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = exportPassword,
                            onValueChange = { exportPassword = it },
                            label = { Text("Backup Password") },
                            singleLine = true,
                            visualTransformation = if (showExportPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showExportPassword = !showExportPassword }) {
                                    Icon(
                                        imageVector = if (showExportPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = if (showExportPassword) "Hide password" else "Show password"
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "⚠️ Remember this password! Panda cannot recover lost backup passwords.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        triggerTapHaptic()
                        showExportDialog = false
                        val filename = if (exportProtectWithPassword) "panda_settings_backup.pandasafe" else "panda_settings_backup.pandabackup"
                        createDocumentLauncher.launch(filename)
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Export File")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    // Import Password Prompt Dialog
    if (showImportPasswordDialog && pendingEncryptedBackupContent != null) {
        AlertDialog(
            onDismissRequest = {
                showImportPasswordDialog = false
                pendingEncryptedBackupContent = null
            },
            icon = {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            },
            title = {
                Text("Encrypted Backup", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "This backup is encrypted with AES-256. Enter the password you used during export to decrypt and restore it:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = importPassword,
                        onValueChange = {
                            importPassword = it
                            importPasswordError = null
                        },
                        label = { Text("Password") },
                        singleLine = true,
                        isError = importPasswordError != null,
                        supportingText = {
                            if (importPasswordError != null) {
                                Text(importPasswordError!!, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        visualTransformation = if (showImportPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showImportPassword = !showImportPassword }) {
                                Icon(
                                    imageVector = if (showImportPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (showImportPassword) "Hide password" else "Show password"
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        triggerTapHaptic()
                        val result = SettingsBackupManager.importSettingsFromJson(
                            context,
                            settings,
                            pendingEncryptedBackupContent!!,
                            importPassword
                        )
                        when (result) {
                            is SettingsBackupManager.ImportResult.Success -> {
                                showImportPasswordDialog = false
                                pendingEncryptedBackupContent = null
                                backupStatusMessage = "Successfully restored ${result.importedSections.joinToString(", ")}!"
                            }
                            is SettingsBackupManager.ImportResult.InvalidPassword -> {
                                importPasswordError = "Incorrect password. Please try again."
                            }
                            is SettingsBackupManager.ImportResult.Error -> {
                                importPasswordError = result.error
                            }
                            else -> {}
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Decrypt & Restore")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showImportPasswordDialog = false
                    pendingEncryptedBackupContent = null
                }) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    // Status / Alert Dialog for Backup
    if (backupStatusMessage != null) {
        AlertDialog(
            onDismissRequest = { backupStatusMessage = null },
            icon = {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            },
            title = {
                Text("Backup & Restore", fontWeight = FontWeight.Bold)
            },
            text = {
                Text(backupStatusMessage!!)
            },
            confirmButton = {
                Button(
                    onClick = { backupStatusMessage = null },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("OK")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
private fun VerticalNavigationRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onInfoClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .bouncyClick(cornerRadius = 12.dp, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (onInfoClick != null) {
                        BouncyIconButton(
                            onClick = onInfoClick,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = "Info",
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun ThemeOptionChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fontSize: androidx.compose.ui.unit.TextUnit = 12.sp,
    horizontalPadding: androidx.compose.ui.unit.Dp = 4.dp
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .bouncyClick(cornerRadius = 14.dp, onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            1.dp,
            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 9.dp, horizontal = horizontalPadding),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = fontSize,
                maxLines = 1,
                softWrap = false,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
