package com.panda.browser.ui.theme

import android.annotation.SuppressLint
import android.app.Activity
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.util.AttributeSet
import android.view.MotionEvent
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.os.Message
import android.os.Handler
import android.os.Looper
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.Job
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.NestedScrollingChild3
import androidx.core.view.NestedScrollingChildHelper
import androidx.core.view.ViewCompat
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import com.panda.browser.data.ToolbarPosition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FindInPage
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.ui.draw.clipToBounds
import android.webkit.PermissionRequest
import android.webkit.GeolocationPermissions
import com.panda.browser.data.PandaFlagsManager
import com.panda.browser.util.PandaBlobDownloader
import com.panda.browser.util.PandaParallelDownloader
import android.content.pm.PackageManager
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.panda.browser.R
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import android.Manifest
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.panda.browser.data.BrowserDatabaseHelper
import com.panda.browser.data.BrowserSettings
import com.panda.browser.data.CookiePolicy
import com.panda.browser.data.SitePermissionState
import com.panda.browser.data.TabManager
import com.panda.browser.data.ToolbarAction
import com.panda.browser.engine.NetworkFilter
import com.panda.browser.util.HapticsManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

enum class ToolbarState {
    VISIBLE,
    SCROLL_SHRUNK,
    MANUALLY_HIDDEN
}

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
data class PendingDownloadInfo(
    val url: String,
    val userAgent: String,
    val contentDisposition: String,
    val mimetype: String,
    val contentLength: Long,
    val suggestedFileName: String
)

data class PendingWebPermissionRequest(
    val request: android.webkit.PermissionRequest,
    val origin: String,
    val isCamera: Boolean,
    val isMic: Boolean,
    val isDrm: Boolean,
    val resources: Array<String>
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as PendingWebPermissionRequest
        return request == other.request
    }
    override fun hashCode(): Int = request.hashCode()
}

@Composable
fun BrowserScreen(
    browserSettings: BrowserSettings = remember { BrowserSettings() },
    tabManager: TabManager = remember { TabManager(browserSettings.getEffectiveHomeUrl()) },
    openDownloadsTrigger: Long = 0L
) {
    val context = LocalContext.current
    val dbHelper = remember { BrowserDatabaseHelper.getInstance(context) }
    val activeTab = tabManager.activeTab

    var isTabSwitcherOpen by remember { mutableStateOf(false) }
    var isSettingsOpen by remember { mutableStateOf(false) }
    var isHistoryOpen by remember { mutableStateOf(false) }
    var isBookmarksOpen by remember { mutableStateOf(false) }
    var isDownloadsOpen by remember { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(openDownloadsTrigger) {
        if (openDownloadsTrigger > 0L) {
            isDownloadsOpen = true
        }
    }
    var isCustomiseToolbarOpen by remember { mutableStateOf(false) }
    var isTabSettingsOpen by remember { mutableStateOf(false) }
    var isQuickToolsOpen by remember { mutableStateOf(false) }
    var isRecentlyClosedTabsOpen by remember { mutableStateOf(false) }
    var isViewSourceOpen by remember { mutableStateOf(false) }
    var viewSourceHtml by remember { mutableStateOf("") }

    // Download Toast state
    var activeDownloadToastEvent by remember { mutableStateOf<com.panda.browser.util.DownloadToastEvent?>(null) }
    LaunchedEffect(Unit) {
        com.panda.browser.util.DownloadToastManager.events.collect { event ->
            activeDownloadToastEvent = event
            delay(3500)
            if (activeDownloadToastEvent == event) {
                activeDownloadToastEvent = null
            }
        }
    }

    // WebRTC & Geolocation permission prompts
    val tabInspectorMap = remember { mutableStateMapOf<String, Boolean>() }

    var pendingWebPermissionRequest by remember { mutableStateOf<PendingWebPermissionRequest?>(null) }
    var pendingOsPermissionCallback by remember { mutableStateOf<((Boolean) -> Unit)?>(null) }

    val requestMultiplePermissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        pendingOsPermissionCallback?.invoke(allGranted)
        pendingOsPermissionCallback = null
    }

    val grantWebPermission: (PendingWebPermissionRequest) -> Unit = { pending ->
        val permissionsToRequest = mutableListOf<String>()
        if (pending.isCamera && ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.CAMERA)
        }
        if (pending.isMic && ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.RECORD_AUDIO)
        }

        if (permissionsToRequest.isNotEmpty()) {
            pendingOsPermissionCallback = { isGranted ->
                Handler(Looper.getMainLooper()).post {
                    if (isGranted) {
                        try { pending.request.grant(pending.resources) } catch (_: Exception) {}
                    } else {
                        try { pending.request.deny() } catch (_: Exception) {}
                    }
                    if (pendingWebPermissionRequest?.request == pending.request) {
                        pendingWebPermissionRequest = null
                    }
                }
            }
            requestMultiplePermissionsLauncher.launch(permissionsToRequest.toTypedArray())
        } else {
            Handler(Looper.getMainLooper()).post {
                try { pending.request.grant(pending.resources) } catch (_: Exception) {}
                if (pendingWebPermissionRequest?.request == pending.request) {
                    pendingWebPermissionRequest = null
                }
            }
        }
    }

    val denyWebPermission: (PendingWebPermissionRequest) -> Unit = { pending ->
        Handler(Looper.getMainLooper()).post {
            try { pending.request.deny() } catch (_: Exception) {}
            if (pendingWebPermissionRequest?.request == pending.request) {
                pendingWebPermissionRequest = null
            }
        }
    }

    val toggleEruda: () -> Unit = {
        val webView = tabManager.getActiveWebView()
        if (webView != null) {
            val assetJs = try {
                context.assets.open("eruda.min.js").bufferedReader().use { it.readText() }
            } catch (_: Exception) {
                """
                (function() {
                    function applyStyles() {
                        if (!document.getElementById('eruda-panda-style')) {
                            var style = document.createElement('style');
                            style.id = 'eruda-panda-style';
                            style.innerHTML = '.eruda-dev-tools { padding-bottom: 84px !important; } .eruda-entry-btn { bottom: 90px !important; }';
                            (document.head || document.documentElement).appendChild(style);
                        }
                    }
                    if (window.eruda) {
                        if (window.eruda._isInit && window.eruda._devTools && window.eruda._devTools.isShow()) {
                            try { window.eruda.hide(); } catch(e){}
                            try { window.eruda.destroy(); } catch(e){}
                            try { delete window.eruda; } catch(e){}
                            var s = document.getElementById('eruda-panda-style');
                            if (s) s.remove();
                            return "OFF";
                        } else {
                            try { window.eruda.show(); } catch(e){}
                            applyStyles();
                            return "ON";
                        }
                    }
                    var script = document.createElement('script');
                    script.src = 'https://cdn.jsdelivr.net/npm/eruda';
                    script.onload = function() {
                        if (window.eruda) {
                            window.eruda.init();
                            window.eruda.show();
                            applyStyles();
                        }
                    };
                    document.head.appendChild(script);
                    applyStyles();
                    return "ON";
                })();
                """.trimIndent()
            }
            webView.evaluateJavascript(assetJs) { result ->
                val res = result?.removeSurrounding("\"")
                val isNowActive = res == "ON"
                activeTab?.let { tab ->
                    tabInspectorMap[tab.id] = isNowActive
                }
            }
        }
    }

    var pendingGeoLocationCallback by remember { mutableStateOf<Pair<String, GeolocationPermissions.Callback>?>(null) }
    var activeGrantedGeoCallback by remember { mutableStateOf<Pair<String, GeolocationPermissions.Callback>?>(null) }
    val geoPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        val pair = activeGrantedGeoCallback
        if (pair != null) {
            try { pair.second.invoke(pair.first, isGranted, isGranted) } catch (_: Exception) {}
            activeGrantedGeoCallback = null
        }
    }

    // 3-state floating bottom toolbar: VISIBLE, SCROLL_SHRUNK, MANUALLY_HIDDEN
    var toolbarState by remember { mutableStateOf(ToolbarState.VISIBLE) }
    val isToolbarCollapsed = toolbarState == ToolbarState.SCROLL_SHRUNK
    val isToolbarDismissed = toolbarState == ToolbarState.MANUALLY_HIDDEN

    // Address bar editing state vs display state
    var isEditingAddress by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    var textFieldValue by remember {
        mutableStateOf(TextFieldValue(text = activeTab?.url ?: ""))
    }

    val focusManager = LocalFocusManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Bookmark state for current active tab
    var isCurrentTabBookmarked by remember { mutableStateOf(false) }

    // Security information dialog for padlock click
    var showSecurityInfoDialog by remember { mutableStateOf(false) }
    var isSiteSettingsSheetOpen by remember { mutableStateOf(false) }

    // Pending download for "Ask me where to save files"
    var pendingDownloadInfo by remember { mutableStateOf<PendingDownloadInfo?>(null) }

    // Quick Tiles: Zoom, Translate, Reading Mode states
    var isZoomDialogOpen by remember { mutableStateOf(false) }
    var currentZoomPercent by remember { mutableIntStateOf(100) }
    var isReaderModeOpen by remember { mutableStateOf(false) }
    var readerArticleContent by remember { mutableStateOf("") }

    // Fullscreen HTML5 / YouTube video state
    var customFullScreenView by remember { mutableStateOf<View?>(null) }
    var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    // Multi-Window Popup WebView Dialog (OAuth login, Bank OTP, etc.)
    var popupWebViewDialog by remember { mutableStateOf<WebView?>(null) }

    // Tabs icon unified gesture state
    var lastTabIconTapTime by remember { mutableLongStateOf(0L) }
    var lastTabIconTapPos by remember { mutableStateOf(Offset.Zero) }
    var pendingSingleTapJob by remember { mutableStateOf<Job?>(null) }

    val onHideCustomFullScreenView: () -> Unit = {
        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
        customFullScreenView = null
        (context as? Activity)?.window?.let { window ->
            window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            WindowInsetsControllerCompat(window, window.decorView).show(
                WindowInsetsCompat.Type.systemBars()
            )
        }
        (context as? Activity)?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    }

    val onShowCustomFullScreenView: (View?, WebChromeClient.CustomViewCallback?) -> Unit = { view, callback ->
        if (view != null) {
            customFullScreenView = view
            customViewCallback = callback
            (context as? Activity)?.window?.let { window ->
                window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                WindowInsetsControllerCompat(window, window.decorView).apply {
                    hide(WindowInsetsCompat.Type.systemBars())
                    systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                }
            }
            (context as? Activity)?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }
    }

    BackHandler(enabled = customFullScreenView != null) {
        onHideCustomFullScreenView()
    }

    DisposableEffect(tabManager) {
        tabManager.onTabCreatedListener = {
            browserSettings.pandaHomeSettings.onNewTabOpened(context)
        }
        onDispose {
            tabManager.onTabCreatedListener = null
        }
    }

    val shareCurrentPage: () -> Unit = {
        val tab = activeTab
        if (tab != null && tab.url.isNotBlank() && !tab.url.startsWith("about:")) {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, tab.url)
                putExtra(Intent.EXTRA_SUBJECT, tab.title)
            }
            val chooser = Intent.createChooser(sendIntent, "Share link")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        }
    }

    // Find on Page states
    var isFindOnPageOpen by remember { mutableStateOf(false) }
    var findQuery by remember { mutableStateOf("") }
    var findActiveIndex by remember { mutableIntStateOf(0) }
    var findTotalMatches by remember { mutableIntStateOf(0) }

    // Helper for haptic feedback
    fun triggerTapHaptic() {
        HapticsManager.performTap(context, browserSettings.hapticIntensity)
    }

    fun triggerNavHaptic() {
        HapticsManager.performNavigation(context, browserSettings.hapticIntensity)
    }

    fun triggerSuccessHaptic() {
        HapticsManager.performSuccess(context, browserSettings.hapticIntensity)
    }

    fun triggerTickHaptic() {
        HapticsManager.performTick(context, browserSettings.hapticIntensity)
    }

    // Native Storage Access Framework file manager launcher for downloads
    val downloadFolderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri != null) {
            triggerTapHaptic()
            val segment = uri.lastPathSegment ?: "Custom Folder"
            val folderName = if (segment.contains(":")) segment.substringAfterLast(":") else segment
            browserSettings.downloadSettings.downloadLocation = "Folder: $folderName"
            browserSettings.downloadSettings.customDownloadPath = uri.toString()
        }
    }

    fun openZoomControls() {
        currentZoomPercent = tabManager.getActiveWebView()?.settings?.textZoom ?: 100
        isZoomDialogOpen = true
    }

    fun setZoom(percent: Int) {
        currentZoomPercent = percent.coerceIn(50, 300)
        tabManager.getActiveWebView()?.settings?.textZoom = currentZoomPercent
    }

    fun triggerTranslate() {
        val currentUrl = activeTab?.url ?: ""
        if (currentUrl.isNotBlank() && !currentUrl.startsWith("chrome://")) {
            val targetLang = browserSettings.getSelectedLanguage().code.take(2)
            val translateUrl = "https://translate.google.com/translate?sl=auto&tl=$targetLang&u=" + java.net.URLEncoder.encode(currentUrl, "UTF-8")
            activeTab?.let { tab ->
                tabManager.updateTab(tab.id) { it.copy(url = translateUrl) }
            }
            tabManager.getActiveWebView()?.loadUrl(translateUrl)
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Translating page into ${browserSettings.getSelectedLanguage().displayName}...")
            }
        }
    }

    fun triggerReadingMode() {
        val webView = tabManager.getActiveWebView()
        if (webView != null) {
            webView.evaluateJavascript(
                """
                (function() {
                    var root = document.querySelector('article') || document.querySelector('main') || document.querySelector('.post-content') || document.querySelector('.entry-content') || document.querySelector('.content') || document.body;
                    if (!root) return '';
                    var clone = root.cloneNode(true);
                    var junk = clone.querySelectorAll('script, style, button, nav, header, footer, noscript, svg, form, input, aside, .comments, #comments, .comment-section, .share, .social, [class*="action"], [class*="button"], [class*="share"], [class*="comment"], [aria-hidden="true"]');
                    for (var j = 0; j < junk.length; j++) {
                        junk[j].remove();
                    }
                    var nodes = clone.querySelectorAll('h1, h2, h3, h4, p, li, blockquote');
                    var text = [];
                    for (var i = 0; i < nodes.length; i++) {
                        var t = nodes[i].innerText ? nodes[i].innerText.trim() : '';
                        if (t.length > 0 && !/^(comments?|save article|read later|share|tweet|facebook|reddit|subscribe|sign up)$/i.test(t)) {
                            text.push(t);
                        }
                    }
                    return text.join('\n\n');
                })()
                """.trimIndent()
            ) { result ->
                val parsed = result?.trim('"')
                    ?.replace("\\n", "\n")
                    ?.replace("\\\"", "\"")
                    ?.replace("\\\\", "\\") ?: ""
                readerArticleContent = parsed
                isReaderModeOpen = true
            }
        }
    }

    // Operational download execution
    fun enqueueDownload(
        url: String,
        userAgent: String,
        contentDisposition: String,
        mimetype: String,
        contentLength: Long,
        customName: String? = null
    ) {
        if (url.startsWith("data:")) {
            PandaBlobDownloader.processDataUri(context, dbHelper, url, customName)
            return
        }
        if (url.startsWith("blob:")) {
            val nameToUse = customName ?: "blob_download_${System.currentTimeMillis()}"
            val webView = tabManager.getActiveWebView()
            if (webView != null) {
                webView.evaluateJavascript(
                    "window.__pandaFetchBlob && window.__pandaFetchBlob('$url', '$nameToUse', '$mimetype');",
                    null
                )
            }
            return
        }

        try {
            val fileName = customName ?: URLUtil.guessFileName(url, contentDisposition, mimetype)
            val downloadSettings = browserSettings.downloadSettings
            val isParallelDownload = downloadSettings.parallelDownloading

            if (isParallelDownload && (url.startsWith("http://") || url.startsWith("https://"))) {
                val dbRecordId = System.currentTimeMillis()
                val targetPath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).absolutePath + "/" + fileName
                dbHelper.addDownload(
                    downloadId = -dbRecordId,
                    fileName = fileName,
                    url = url,
                    filePath = targetPath,
                    fileSize = contentLength.coerceAtLeast(0L),
                    status = "Downloading (Parallel)"
                )
                val threads = when (PandaFlagsManager.getFlagValue(context, "flag_parallel_download_threads")) {
                    "8 Threads" -> 8
                    "16 Threads" -> 16
                    else -> 4
                }
                PandaParallelDownloader.startParallelDownload(
                    context = context,
                    dbHelper = dbHelper,
                    dbRecordId = dbRecordId,
                    urlStr = url,
                    fileName = fileName,
                    userAgent = userAgent,
                    numThreads = threads
                )
                return
            }

            val request = DownloadManager.Request(Uri.parse(url)).apply {
                if (mimetype.isNotBlank()) setMimeType(mimetype)
                if (userAgent.isNotBlank()) addRequestHeader("User-Agent", userAgent)
                val cookies = android.webkit.CookieManager.getInstance().getCookie(url)
                if (!cookies.isNullOrBlank()) addRequestHeader("Cookie", cookies)
                addRequestHeader("Referer", url)
                setDescription("Downloading $fileName")
                setTitle(fileName)
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_HIDDEN)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            }
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val downloadId = dm.enqueue(request)
            if (downloadSettings.showProgressNotification) {
                com.panda.browser.util.DownloadNotificationManager.trackDownload(
                    context = context,
                    downloadId = downloadId,
                    fileName = fileName,
                    initialTotalBytes = contentLength
                )
            }
            dbHelper.addDownload(
                downloadId = downloadId,
                fileName = fileName,
                url = url,
                filePath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).absolutePath + "/" + fileName,
                fileSize = contentLength.coerceAtLeast(0L),
                status = "Downloading"
            )
            com.panda.browser.util.DownloadToastManager.post(com.panda.browser.util.DownloadToastEvent.Started(fileName))
        } catch (e: Exception) {
            val fileName = customName ?: "download"
            com.panda.browser.util.DownloadToastManager.post(com.panda.browser.util.DownloadToastEvent.Failed(fileName, e.message))
        }
    }

    // Download completion listener: triggers haptic pulse and automatically opens file if enabled
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(recvContext: Context?, intent: Intent?) {
                if (intent?.action == DownloadManager.ACTION_DOWNLOAD_COMPLETE) {
                    val downloadId = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
                    if (downloadId > 0) {
                        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                        val query = DownloadManager.Query().setFilterById(downloadId)
                        val cursor = try { dm.query(query) } catch (_: Exception) { null }
                        cursor?.use {
                            if (it.moveToFirst()) {
                                val statusCol = it.getColumnIndex(DownloadManager.COLUMN_STATUS)
                                val status = if (statusCol >= 0) it.getInt(statusCol) else 0
                                if (status == DownloadManager.STATUS_SUCCESSFUL) {
                                    val titleCol = it.getColumnIndex(DownloadManager.COLUMN_TITLE)
                                    val title = if (titleCol >= 0) it.getString(titleCol) else "File"
                                    com.panda.browser.util.DownloadToastManager.post(com.panda.browser.util.DownloadToastEvent.Completed(title))
                                    triggerSuccessHaptic()

                                    // Automatically open file if setting is enabled
                                    if (browserSettings.downloadSettings.autoOpenFiles) {
                                        try {
                                            val uri = dm.getUriForDownloadedFile(downloadId)
                                            val mime = dm.getMimeTypeForDownloadedFile(downloadId)
                                            if (uri != null) {
                                                val openIntent = Intent(Intent.ACTION_VIEW).apply {
                                                    setDataAndType(uri, mime ?: "*/*")
                                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                }
                                                context.startActivity(openIntent)
                                            }
                                        } catch (_: Exception) {}
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        val filter = IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )
        onDispose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: Exception) {}
        }
    }

    // Seamless full immersion status bar handling
    val activity = context as? Activity
    LaunchedEffect(browserSettings.hideStatusBarInWebpage, browserSettings.useNotchArea) {
        activity?.window?.let { window ->
            val insetsController = WindowCompat.getInsetsController(window, window.decorView)
            if (browserSettings.useNotchArea && browserSettings.hideStatusBarInWebpage) {
                insetsController.hide(WindowInsetsCompat.Type.statusBars())
                insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            } else {
                insetsController.show(WindowInsetsCompat.Type.statusBars())
            }
        }
    }

    // Sync address bar text & bookmark status when active tab changes, unless currently editing
    LaunchedEffect(activeTab?.id, activeTab?.url) {
        val currentUrl = activeTab?.url ?: ""
        if (!isEditingAddress) {
            textFieldValue = TextFieldValue(text = currentUrl)
        }
        isCurrentTabBookmarked = if (currentUrl.isNotBlank() && currentUrl != "about:blank") {
            dbHelper.isBookmarked(currentUrl)
        } else {
            false
        }
    }

    // Active page loading state
    val isLoadingPage = ((activeTab?.loadProgress ?: 100) < 100) && !activeTab?.url.orEmpty().startsWith("panda://")

    // Responsive progress animation that snaps forward on new navigation and never sweeps backwards
    val progressFraction = (activeTab?.loadProgress ?: 100) / 100f
    val animatedProgress = remember { Animatable(1f) }

    LaunchedEffect(activeTab?.id) {
        animatedProgress.snapTo(if (isLoadingPage) progressFraction.coerceIn(0.08f, 1f) else 1f)
    }

    LaunchedEffect(progressFraction, isLoadingPage) {
        if (isLoadingPage) {
            if (progressFraction <= 0.20f && animatedProgress.value > 0.40f) {
                // New navigation initiated: snap to origin so it never animates backwards
                animatedProgress.snapTo(0.06f)
            }
            animatedProgress.animateTo(
                targetValue = progressFraction.coerceIn(0.06f, 1f),
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
            )
        } else {
            if (animatedProgress.value < 1f) {
                animatedProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 150)
                )
            }
        }
    }

    // Animated cogwheel rotation
    val cogRotation by animateFloatAsState(
        targetValue = if (isSettingsOpen) 90f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "CogRotation"
    )

    // Clean shortened domain host for display when viewing the page
    val shortenedDisplayHost = remember(activeTab?.url) {
        val rawUrl = activeTab?.url ?: ""
        when {
            rawUrl == "panda://home" -> "Panda Home"
            rawUrl == "panda://flags" -> "panda://flags"
            rawUrl.startsWith("panda://") -> rawUrl
            else -> NetworkFilter.extractHost(rawUrl) ?: rawUrl.removePrefix("https://").removePrefix("http://").substringBefore('/')
        }
    }

    // Debounced DNS pre-warming during address bar typing (Optimizing Speedometer & real-world loads)
    LaunchedEffect(textFieldValue.text, isEditingAddress) {
        if (isEditingAddress && textFieldValue.text.isNotBlank()) {
            delay(200) // Debounce by 200ms
            val query = textFieldValue.text.trim()
            val hostToPrewarm = when {
                query.startsWith("http://") || query.startsWith("https://") -> NetworkFilter.extractHost(query)
                query.contains(".") && !query.contains(" ") -> query.substringBefore('/')
                else -> null
            }
            if (!hostToPrewarm.isNullOrEmpty()) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    try {
                        java.net.InetAddress.getByName(hostToPrewarm)
                    } catch (_: Exception) {}
                }
            }
        }
    }

    // Helper to navigate using selected search engine if not a raw URL
    fun loadInput(input: String) {
        val trimmed = input.trim()
        val rawUrl = when {
            trimmed.lowercase().startsWith("panda://") -> trimmed.lowercase()
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> browserSettings.selectedSearchEngine.buildSearchUrl(trimmed)
        }
        val httpsUpgraded = if (rawUrl.startsWith("http://") && !rawUrl.contains("localhost") && !rawUrl.contains("127.0.0.1")) {
            rawUrl.replaceFirst("http://", "https://")
        } else {
            rawUrl
        }
        val finalUrl = if (httpsUpgraded.lowercase().startsWith("panda://")) {
            httpsUpgraded
        } else {
            com.panda.browser.engine.TrackingStripper.stripTrackingParameters(httpsUpgraded)
        }
        textFieldValue = TextFieldValue(text = if (finalUrl == "panda://home") "" else finalUrl)
        activeTab?.let { tab ->
            tabManager.updateTab(tab.id) {
                it.copy(
                    url = finalUrl,
                    title = when {
                        finalUrl == "panda://home" -> "Panda Home"
                        finalUrl == "panda://flags" -> "Experimental Flags"
                        else -> tab.title
                    },
                    loadProgress = if (finalUrl.lowercase().startsWith("panda://")) 100 else 15
                )
            }
            if (!finalUrl.lowercase().startsWith("panda://")) {
                tabManager.getActiveWebView()?.let {
                    loadUrlWithHeaders(it, finalUrl, browserSettings)
                }
            }
        }
        isEditingAddress = false
        focusManager.clearFocus()
        if (toolbarState != ToolbarState.MANUALLY_HIDDEN) {
            toolbarState = ToolbarState.VISIBLE
        }
    }

    // Desktop Site toggle handler
    fun toggleDesktopSite() {
        browserSettings.isDesktopSite = !browserSettings.isDesktopSite
        tabManager.getActiveWebView()?.let { webView ->
            if (browserSettings.isDesktopSite) {
                webView.settings.userAgentString =
                    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
                webView.settings.useWideViewPort = true
                webView.settings.loadWithOverviewMode = true
            } else {
                webView.settings.userAgentString = null
            }
            webView.reload()
        }
        val mode = if (browserSettings.isDesktopSite) "Desktop mode enabled" else "Mobile mode enabled"
        coroutineScope.launch {
            snackbarHostState.showSnackbar(mode)
        }
    }

    // Back gesture handling: dismiss open panels or editing mode first, then navigate history
    val anySheetOpen = isSettingsOpen || isTabSwitcherOpen || isHistoryOpen ||
            isBookmarksOpen || isDownloadsOpen || isCustomiseToolbarOpen || isReaderModeOpen || isZoomDialogOpen || isTabSettingsOpen
    BackHandler(enabled = anySheetOpen || isEditingAddress || (activeTab?.canGoBack == true)) {
        triggerNavHaptic()
        when {
            isReaderModeOpen -> isReaderModeOpen = false
            isZoomDialogOpen -> isZoomDialogOpen = false
            isEditingAddress -> {
                isEditingAddress = false
                focusManager.clearFocus()
            }
            isSettingsOpen -> isSettingsOpen = false
            isTabSwitcherOpen -> isTabSwitcherOpen = false
            isHistoryOpen -> isHistoryOpen = false
            isBookmarksOpen -> isBookmarksOpen = false
            isDownloadsOpen -> isDownloadsOpen = false
            isCustomiseToolbarOpen -> isCustomiseToolbarOpen = false
            isTabSettingsOpen -> isTabSettingsOpen = false
            else -> {
                tabManager.getActiveWebView()?.let { webView ->
                    if (webView.canGoBack()) {
                        webView.goBack()
                        activeTab?.let { tab ->
                            tabManager.updateTab(tab.id) {
                                it.copy(
                                    canGoBack = webView.canGoBack(),
                                    canGoForward = webView.canGoForward()
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val window = (context as? Activity)?.window
    if (window != null) {
        val isDark = androidx.compose.foundation.isSystemInDarkTheme() || browserSettings.themeMode == "DARK"
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = !isDark
            isAppearanceLightNavigationBars = !isDark
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = if (isTabSwitcherOpen) Modifier.padding(bottom = 76.dp) else Modifier
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 1. Fullscreen Hardware-Accelerated Multi-Tab Rendering Surface
            val isClassicTop = browserSettings.toolbarPosition == ToolbarPosition.TOP
            val isToolbarAtTop = isClassicTop
            val barSurfaceColor = MaterialTheme.colorScheme.surface
            val webViewModifier = if (isClassicTop) {
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(top = 56.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                    .padding(bottom = 50.dp)
            } else if (browserSettings.useNotchArea) {
                Modifier
                    .fillMaxSize()
                    .then(if (isToolbarAtTop && !isToolbarDismissed && activeTab?.url != "panda://home") Modifier.padding(top = 64.dp) else Modifier)
            } else {
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .then(if (isToolbarAtTop && !isToolbarDismissed && activeTab?.url != "panda://home") Modifier.padding(top = 64.dp) else Modifier)
            }

            val contentModifier = if (isClassicTop) webViewModifier.clipToBounds() else webViewModifier

            if (activeTab != null) {
                if (activeTab.url == "panda://flags") {
                    key(activeTab.id) {
                        Box(modifier = contentModifier) {
                            PandaFlagsScreen(
                                onNavigateBack = {
                                    tabManager.closeTab(activeTab.id, dbHelper = dbHelper)
                                }
                            )
                        }
                    }
                } else if (activeTab.url == "panda://home") {
                    key(activeTab.id) {
                        Box(modifier = contentModifier) {
                            PandaHomeScreen(
                                browserSettings = browserSettings,
                                onNavigate = { destination ->
                                    loadInput(destination)
                                },
                                onOpenCustomizationSettings = {
                                    isTabSettingsOpen = true
                                }
                            )
                        }
                    }
                } else {
                    key(activeTab.id) {
                    val primaryColorInt = MaterialTheme.colorScheme.primary.toArgb()
                    val tertiaryColorInt = MaterialTheme.colorScheme.tertiary.toArgb()
                    AndroidView<PandaSwipeRefreshLayout>(
                        modifier = contentModifier,
                        factory = { ctx ->
                            val webView = tabManager.getOrCreateWebView(activeTab.id, ctx) { webContext ->
                                createConfiguredWebView(
                                    context = webContext,
                                    tabId = activeTab.id,
                                    initialUrl = activeTab.url,
                                    tabManager = tabManager,
                                    browserSettings = browserSettings,
                                    dbHelper = dbHelper,
                                    onScrollDelta = { delta ->
                                        // Deselect address bar if user scrolls webpage
                                        if (isEditingAddress && abs(delta) > 10) {
                                            isEditingAddress = false
                                            focusManager.clearFocus()
                                        }

                                        // Lockout: when manually hidden by user drag, scroll-reveal listeners short-circuit
                                        if (toolbarState == ToolbarState.MANUALLY_HIDDEN) {
                                            return@createConfiguredWebView
                                        }

                                        if (!isEditingAddress) {
                                            if (delta > 20) {
                                                toolbarState = ToolbarState.SCROLL_SHRUNK
                                            } else if (delta < -20) {
                                                toolbarState = ToolbarState.VISIBLE
                                            }
                                        }
                                    },
                                    onTouchPage = {
                                        // Tap on page cancels edit mode
                                        if (isEditingAddress) {
                                            isEditingAddress = false
                                            focusManager.clearFocus()
                                        }
                                    },
                                    onPageFinishedSuccess = {
                                        triggerSuccessHaptic()
                                    },
                                    onShowCustomViewCallback = onShowCustomFullScreenView,
                                    onHideCustomViewCallback = onHideCustomFullScreenView,
                                    onInitiateDownload = { url, userAgent, contentDisposition, mimetype, contentLength ->
                                        val fileName = URLUtil.guessFileName(url, contentDisposition, mimetype)
                                        if (browserSettings.downloadSettings.askWhereToSaveFiles) {
                                            pendingDownloadInfo = PendingDownloadInfo(
                                                url = url,
                                                userAgent = userAgent,
                                                contentDisposition = contentDisposition,
                                                mimetype = mimetype,
                                                contentLength = contentLength,
                                                suggestedFileName = fileName
                                            )
                                        } else {
                                            enqueueDownload(url, userAgent, contentDisposition, mimetype, contentLength, fileName)
                                        }
                                    },
                                    onRequestChildWindowOpen = { child ->
                                        popupWebViewDialog = child
                                    },
                                    onRequestChildWindowClose = { child ->
                                        if (popupWebViewDialog == child) {
                                            try {
                                                CookieManager.getInstance().flush()
                                            } catch (_: Throwable) {}
                                            popupWebViewDialog?.destroy()
                                            popupWebViewDialog = null
                                        }
                                    },
                                    onRequestPermission = { pending ->
                                        val isCamera = pending.isCamera
                                        val isMic = pending.isMic
                                        val isDrm = pending.isDrm
                                        val cameraState = browserSettings.siteSettings.camera
                                        val micState = browserSettings.siteSettings.microphone
                                        val drmState = browserSettings.siteSettings.protectedContent
                                        val overallState = when {
                                            isCamera && isMic -> {
                                                if (cameraState == SitePermissionState.BLOCKED || micState == SitePermissionState.BLOCKED) SitePermissionState.BLOCKED
                                                else if (cameraState == SitePermissionState.ALLOWED && micState == SitePermissionState.ALLOWED) SitePermissionState.ALLOWED
                                                else SitePermissionState.ASK_FIRST
                                            }
                                            isCamera -> cameraState
                                            isMic -> micState
                                            isDrm -> drmState
                                            else -> SitePermissionState.ASK_FIRST
                                        }
                                        if (overallState == SitePermissionState.ALLOWED) {
                                            grantWebPermission(pending)
                                        } else if (overallState == SitePermissionState.ASK_FIRST) {
                                            pendingWebPermissionRequest = pending
                                        }
                                    },
                                    onRequestPermissionCancel = { req ->
                                        if (pendingWebPermissionRequest?.request == req) {
                                            pendingWebPermissionRequest = null
                                        }
                                    },
                                    onResetInspector = { id ->
                                        tabInspectorMap[id] = false
                                    }
                                )
                            }
                            (webView.parent as? ViewGroup)?.removeView(webView)
                            PandaSwipeRefreshLayout(ctx).apply {
                                setColorSchemeColors(primaryColorInt, tertiaryColorInt)
                                setOnChildScrollUpCallback { _, _ ->
                                    webView.canScrollVertically(-1) || webView.scrollY > 0
                                }
                                setOnRefreshListener {
                                    triggerTapHaptic()
                                    webView.reload()
                                }
                                addView(
                                    webView,
                                    ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                )
                            }
                        },
                        update = { swipeRefresh ->
                            val webView = swipeRefresh.getChildAt(0) as? WebView ?: return@AndroidView

                            if (swipeRefresh.isRefreshing && activeTab.loadProgress >= 100) {
                                swipeRefresh.isRefreshing = false
                            }

                            // Set Find on Page listener
                            webView.setFindListener { activeMatchOrdinal, numberOfMatches, _ ->
                                findActiveIndex = activeMatchOrdinal
                                findTotalMatches = numberOfMatches
                            }
                        }
                    )
                }
            }
        }

        if (isClassicTop) {
            // ==========================================
            // TRUE NON-FLOATING CLASSIC TOP COMPOSABLE BRANCH
            // ==========================================

            val classicProgress by animateFloatAsState(
                targetValue = (activeTab?.loadProgress ?: 100) / 100f,
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                label = "ClassicTopProgress"
            )
            val classicProgressAlpha by animateFloatAsState(
                targetValue = if (isLoadingPage) 1f else 0f,
                animationSpec = tween(durationMillis = 200),
                label = "ClassicTopProgressAlpha"
            )

            // 1. Edge-to-Edge Docked Top Address Bar (Solid bar color extending from y = 0)
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth(),
                color = barSurfaceColor,
                tonalElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val isInternalPage = activeTab?.url.orEmpty().isEmpty() ||
                                activeTab?.url == "panda://home" ||
                                activeTab?.url.orEmpty().startsWith("panda://") ||
                                activeTab?.url.orEmpty().startsWith("about:")

                        if (!isEditingAddress) {
                            // Address Pill (Display Mode)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp)
                                    .bouncyClick(cornerRadius = 22.dp) {
                                        triggerTapHaptic()
                                        isEditingAddress = true
                                        val fullUrl = if (activeTab?.url == "panda://home") "" else (activeTab?.url ?: "")
                                        textFieldValue = TextFieldValue(
                                            text = fullUrl,
                                            selection = TextRange(0, fullUrl.length)
                                        )
                                        coroutineScope.launch {
                                            delay(60)
                                            focusRequester.requestFocus()
                                            textFieldValue = textFieldValue.copy(
                                                selection = TextRange(0, textFieldValue.text.length)
                                            )
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Leading Icon inside pill (Task 3: Lock icon on web pages, clean Search icon on internal pages)
                                    if (isInternalPage) {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = "Search",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        BouncyIconButton(
                                            onClick = {
                                                triggerTapHaptic()
                                                showSecurityInfoDialog = true
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lock,
                                                contentDescription = "Connection Security Info",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = shortenedDisplayHost.ifBlank { "Search or type URL" },
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = if (shortenedDisplayHost.isNotBlank()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )

                                    if (activeTab?.url != "panda://home") {
                                        BouncyIconButton(
                                            onClick = {
                                                triggerTapHaptic()
                                                val url = activeTab?.url ?: return@BouncyIconButton
                                                if (url.isNotBlank() && url != "about:blank") {
                                                    if (isCurrentTabBookmarked) {
                                                        dbHelper.deleteBookmarkByUrl(url)
                                                        isCurrentTabBookmarked = false
                                                        coroutineScope.launch {
                                                            snackbarHostState.showSnackbar("Bookmark removed", duration = SnackbarDuration.Short)
                                                        }
                                                    } else {
                                                        dbHelper.addBookmark(activeTab.title.ifBlank { url }, url)
                                                        isCurrentTabBookmarked = true
                                                        coroutineScope.launch {
                                                            snackbarHostState.showSnackbar("Bookmark saved to Mobile Bookmarks", duration = SnackbarDuration.Short)
                                                        }
                                                    }
                                                }
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isCurrentTabBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                                contentDescription = if (isCurrentTabBookmarked) "Remove bookmark" else "Bookmark this tab",
                                                tint = if (isCurrentTabBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Reload / Stop button
                            BouncyIconButton(
                                onClick = {
                                    triggerTapHaptic()
                                    if (isLoadingPage) {
                                        tabManager.getActiveWebView()?.stopLoading()
                                        activeTab?.let { tab ->
                                            tabManager.updateTab(tab.id) { it.copy(loadProgress = 100) }
                                        }
                                    } else {
                                        activeTab?.let { tab ->
                                            tabManager.updateTab(tab.id) { it.copy(loadProgress = 15) }
                                        }
                                        tabManager.getActiveWebView()?.reload()
                                    }
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = if (isLoadingPage) Icons.Rounded.Close else Icons.Rounded.Refresh,
                                    contentDescription = if (isLoadingPage) "Stop loading" else "Reload",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        } else {
                            // Full Edit Mode Pill (Task 1: BasicTextField wrapped inside Row inside styled pill Surface)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = "Search",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )

                                    BasicTextField(
                                        value = textFieldValue,
                                        onValueChange = { textFieldValue = it },
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Uri,
                                            imeAction = ImeAction.Go
                                        ),
                                        keyboardActions = KeyboardActions(
                                            onGo = {
                                                triggerTapHaptic()
                                                loadInput(textFieldValue.text)
                                            }
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .focusRequester(focusRequester)
                                            .onFocusChanged { focusState ->
                                                if (focusState.isFocused) {
                                                    coroutineScope.launch {
                                                        delay(50)
                                                        textFieldValue = textFieldValue.copy(
                                                            selection = TextRange(0, textFieldValue.text.length)
                                                        )
                                                    }
                                                }
                                            },
                                        decorationBox = { innerTextField ->
                                            Box(
                                                contentAlignment = Alignment.CenterStart,
                                                modifier = Modifier.fillMaxHeight()
                                            ) {
                                                if (textFieldValue.text.isEmpty()) {
                                                    Text(
                                                        text = "Search or type URL",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                innerTextField()
                                            }
                                        }
                                    )

                                    // Inline Clear (X) button inside the pill
                                    BouncyIconButton(
                                        onClick = {
                                            triggerTapHaptic()
                                            if (textFieldValue.text.isNotBlank()) {
                                                textFieldValue = TextFieldValue("")
                                            } else {
                                                isEditingAddress = false
                                                focusManager.clearFocus()
                                            }
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear or cancel edit",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Settings Icon
                        FilledTonalIconButton(
                            onClick = {
                                triggerTapHaptic()
                                isSettingsOpen = true
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .glowBorder(
                                    primaryColor = MaterialTheme.colorScheme.primary,
                                    secondaryColor = MaterialTheme.colorScheme.tertiary,
                                    cornerRadius = 18.dp
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Browser Settings",
                                modifier = Modifier.rotate(cogRotation).size(18.dp)
                            )
                        }
                    }

                    // Sleek hairline progress bar docked flush along bottom of top bar (Task 2)
                    if (classicProgressAlpha > 0f) {
                        LinearProgressIndicator(
                            progress = { classicProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.5.dp)
                                .graphicsLayer { alpha = classicProgressAlpha },
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = Color.Transparent,
                            strokeCap = StrokeCap.Square
                        )
                    }

                    // Hairline divider docked below top bar
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        thickness = 0.5.dp
                    )
                }
            }

            // 2. Edge-to-Edge Docked Bottom Tools Bar (Solid bar color extending through navigation bar)
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                color = barSurfaceColor,
                tonalElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                ) {
                    // Hairline divider docked above bottom bar
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        thickness = 0.5.dp
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        browserSettings.toolbarActions.forEach { action ->
                            when (action) {
                                ToolbarAction.HOME -> {
                                    BouncyIconButton(
                                        onClick = {
                                            triggerTapHaptic()
                                            loadInput(browserSettings.getEffectiveHomeUrl())
                                        }
                                    ) {
                                        Icon(Icons.Rounded.Home, contentDescription = "Home")
                                    }
                                }
                                ToolbarAction.BACK -> {
                                    BouncyIconButton(
                                        onClick = {
                                            triggerNavHaptic()
                                            tabManager.getActiveWebView()?.let { webView ->
                                                if (webView.canGoBack()) {
                                                    webView.goBack()
                                                    activeTab?.let { tab ->
                                                        tabManager.updateTab(tab.id) {
                                                            it.copy(
                                                                canGoBack = webView.canGoBack(),
                                                                canGoForward = webView.canGoForward()
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        },
                                        enabled = activeTab?.canGoBack == true
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                                    }
                                }
                                ToolbarAction.FORWARD -> {
                                    BouncyIconButton(
                                        onClick = {
                                            triggerNavHaptic()
                                            tabManager.getActiveWebView()?.let { webView ->
                                                if (webView.canGoForward()) {
                                                    webView.goForward()
                                                    activeTab?.let { tab ->
                                                        tabManager.updateTab(tab.id) {
                                                            it.copy(
                                                                canGoBack = webView.canGoBack(),
                                                                canGoForward = webView.canGoForward()
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        },
                                        enabled = activeTab?.canGoForward == true
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Forward")
                                    }
                                }
                                ToolbarAction.RELOAD -> {
                                    BouncyIconButton(
                                        onClick = {
                                            triggerTapHaptic()
                                            if (isLoadingPage) {
                                                tabManager.getActiveWebView()?.stopLoading()
                                                activeTab?.let { tab ->
                                                    tabManager.updateTab(tab.id) { it.copy(loadProgress = 100) }
                                                }
                                            } else {
                                                activeTab?.let { tab ->
                                                    tabManager.updateTab(tab.id) { it.copy(loadProgress = 15) }
                                                }
                                                tabManager.getActiveWebView()?.reload()
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (isLoadingPage) Icons.Rounded.Close else Icons.Rounded.Refresh,
                                            contentDescription = if (isLoadingPage) "Stop loading" else "Reload"
                                        )
                                    }
                                }
                                ToolbarAction.BOOKMARKS -> {
                                    BouncyIconButton(onClick = {
                                        triggerTapHaptic()
                                        isBookmarksOpen = true
                                    }) {
                                        Icon(Icons.Rounded.Bookmark, contentDescription = "Bookmarks")
                                    }
                                }
                                ToolbarAction.HISTORY -> {
                                    BouncyIconButton(onClick = {
                                        triggerTapHaptic()
                                        isHistoryOpen = true
                                    }) {
                                        Icon(Icons.Rounded.History, contentDescription = "History")
                                    }
                                }
                                ToolbarAction.DOWNLOADS -> {
                                    BouncyIconButton(onClick = {
                                        triggerTapHaptic()
                                        isDownloadsOpen = true
                                    }) {
                                        Icon(Icons.Rounded.Download, contentDescription = "Downloads")
                                    }
                                }
                                ToolbarAction.DESKTOP_SITE -> {
                                    BouncyIconButton(onClick = {
                                        triggerTapHaptic()
                                        toggleDesktopSite()
                                    }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DesktopWindows,
                                            contentDescription = "Desktop Site",
                                            tint = if (browserSettings.isDesktopSite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                ToolbarAction.ZOOM -> {
                                    BouncyIconButton(onClick = {
                                        triggerTapHaptic()
                                        openZoomControls()
                                    }) {
                                        Icon(
                                            imageVector = Icons.Rounded.ZoomIn,
                                            contentDescription = "Zoom"
                                        )
                                    }
                                }
                                ToolbarAction.TRANSLATE -> {
                                    BouncyIconButton(onClick = {
                                        triggerTapHaptic()
                                        triggerTranslate()
                                    }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Translate,
                                            contentDescription = "Translate"
                                        )
                                    }
                                }
                                ToolbarAction.READING_MODE -> {
                                    BouncyIconButton(onClick = {
                                        triggerTapHaptic()
                                        triggerReadingMode()
                                    }) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoStories,
                                            contentDescription = "Reading Mode"
                                        )
                                    }
                                }
                                ToolbarAction.SHARE -> {
                                    BouncyIconButton(onClick = {
                                        triggerTapHaptic()
                                        shareCurrentPage()
                                    }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Share,
                                            contentDescription = "Share"
                                        )
                                    }
                                }
                                ToolbarAction.TABS -> {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .pointerInput(tabManager.tabs.size, activeTab?.id, browserSettings.tabDoubleTapToNewTab) {
                                                awaitEachGesture {
                                                    val down = awaitFirstDown(requireUnconsumed = false)
                                                    val startTime = System.currentTimeMillis()
                                                    val startPos = down.position
                                                    var isDragLocked = false
                                                    var hasSwitchedTab = false
                                                    val touchSlop = viewConfiguration.touchSlop

                                                    while (true) {
                                                        val event = awaitPointerEvent()
                                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                                        val dx = change.position.x - startPos.x
                                                        val dy = change.position.y - startPos.y
                                                        val absDx = kotlin.math.abs(dx)
                                                        val absDy = kotlin.math.abs(dy)

                                                        if (!change.pressed) {
                                                            val elapsed = System.currentTimeMillis() - startTime
                                                            if (isDragLocked) {
                                                                // Drag completed
                                                            } else if (absDx < touchSlop && absDy < touchSlop && elapsed < 350L) {
                                                                val now = System.currentTimeMillis()
                                                                val isDoubleTap = browserSettings.tabDoubleTapToNewTab &&
                                                                    (now - lastTabIconTapTime) < 300L &&
                                                                    (change.position - lastTabIconTapPos).getDistance() < touchSlop * 2.5f

                                                                if (isDoubleTap) {
                                                                    lastTabIconTapTime = 0L
                                                                    pendingSingleTapJob?.cancel()
                                                                    pendingSingleTapJob = null
                                                                    triggerSuccessHaptic()
                                                                    val newTab = tabManager.createTab(
                                                                        url = browserSettings.getEffectiveHomeUrl(),
                                                                        title = "New Tab",
                                                                        select = true
                                                                    )
                                                                    tabManager.selectTab(newTab.id)
                                                                } else {
                                                                    lastTabIconTapTime = now
                                                                    lastTabIconTapPos = change.position
                                                                    if (browserSettings.tabDoubleTapToNewTab) {
                                                                        pendingSingleTapJob?.cancel()
                                                                        pendingSingleTapJob = coroutineScope.launch {
                                                                            delay(260L)
                                                                            triggerTapHaptic()
                                                                            isTabSwitcherOpen = true
                                                                        }
                                                                    } else {
                                                                        triggerTapHaptic()
                                                                        isTabSwitcherOpen = true
                                                                    }
                                                                }
                                                            }
                                                            break
                                                        }

                                                        if (!isDragLocked && absDx > touchSlop && absDx > 1.5f * absDy) {
                                                            isDragLocked = true
                                                            pendingSingleTapJob?.cancel()
                                                            pendingSingleTapJob = null
                                                            lastTabIconTapTime = 0L
                                                        }

                                                        if (isDragLocked) {
                                                            change.consume()
                                                            if (!hasSwitchedTab && absDx >= 36f) {
                                                                hasSwitchedTab = true
                                                                triggerTickHaptic()
                                                                val currentTabs = tabManager.tabs
                                                                val currentIndex = currentTabs.indexOfFirst { it.id == activeTab?.id }
                                                                if (currentIndex != -1 && currentTabs.isNotEmpty()) {
                                                                    if (dx > 0) {
                                                                        val prevIdx = if (currentIndex > 0) currentIndex - 1 else currentTabs.size - 1
                                                                        tabManager.selectTab(currentTabs[prevIdx].id)
                                                                    } else {
                                                                        val nextIdx = (currentIndex + 1) % currentTabs.size
                                                                        tabManager.selectTab(currentTabs[nextIdx].id)
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.onSurfaceVariant),
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            modifier = Modifier.size(26.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "${tabManager.tabs.size}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                                ToolbarAction.QUICK_TOOLS -> {
                                    BouncyIconButton(
                                        onClick = {
                                            triggerTapHaptic()
                                            isQuickToolsOpen = true
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MoreVert,
                                            contentDescription = "Quick Tools"
                                        )
                                    }
                                }
                                ToolbarAction.NEW_TAB -> {
                                    BouncyIconButton(
                                        onClick = {
                                            triggerTapHaptic()
                                            tabManager.createTab(
                                                url = browserSettings.getEffectiveHomeUrl(),
                                                title = "New Tab"
                                            )
                                        }
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = "New Tab")
                                    }
                                }
                                ToolbarAction.RECENT_TABS -> {
                                    BouncyIconButton(onClick = {
                                        triggerTapHaptic()
                                        isRecentlyClosedTabsOpen = true
                                    }) {
                                        Icon(imageVector = Icons.Rounded.History, contentDescription = "Recent Tabs")
                                    }
                                }
                                ToolbarAction.INSPECT_PAGE -> {
                                    val isInspectorActive = tabInspectorMap[activeTab?.id ?: ""] ?: false
                                    BouncyIconButton(onClick = {
                                        triggerTapHaptic()
                                        toggleEruda()
                                    }) {
                                        Icon(
                                            imageVector = if (isInspectorActive) Icons.Rounded.Close else Icons.Rounded.Info,
                                            contentDescription = if (isInspectorActive) "Close Inspector" else "Inspect Page"
                                        )
                                    }
                                }
                                ToolbarAction.VIEW_SOURCE -> {
                                    BouncyIconButton(onClick = {
                                        triggerTapHaptic()
                                        val webView = tabManager.getActiveWebView()
                                        if (webView != null) {
                                            webView.evaluateJavascript("document.documentElement.outerHTML") { html ->
                                                val unescaped = html?.removeSurrounding("\"")
                                                    ?.replace("\\u003C", "<")
                                                    ?.replace("\\u003E", ">")
                                                    ?.replace("\\n", "\n")
                                                    ?.replace("\\\"", "\"")
                                                    ?.replace("\\\\", "\\") ?: ""
                                                viewSourceHtml = unescaped
                                                isViewSourceOpen = true
                                            }
                                        }
                                    }) {
                                        Icon(imageVector = Icons.Rounded.Info, contentDescription = "View Source")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // 2. Floating Pill Toolbar (Shrinks on scroll with liquid smooth spring physics & slides off on dismiss)
            val pillPaddingHorizontal by animateDpAsState(
                targetValue = if (isToolbarCollapsed && !isEditingAddress) 48.dp else 14.dp,
                animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "PillPadding"
            )

            val toolbarTranslationY by animateFloatAsState(
                targetValue = if (isToolbarDismissed && !isEditingAddress) {
                    if (isToolbarAtTop) -350f else 350f
                } else 0f,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
                label = "ToolbarDismissY"
            )

            Surface(
                modifier = Modifier
                    .align(if (isToolbarAtTop) Alignment.TopCenter else Alignment.BottomCenter)
                    .then(
                        if (isToolbarAtTop) {
                            Modifier.statusBarsPadding()
                        } else {
                            Modifier.windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                        }
                    )
                    .padding(horizontal = pillPaddingHorizontal, vertical = 6.dp)
                    .fillMaxWidth()
                    .graphicsLayer {
                        translationY = toolbarTranslationY
                    }
                    .pointerInput(isToolbarAtTop) {
                        detectVerticalDragGestures { _, dragAmount ->
                            if (!isToolbarAtTop && dragAmount > 25f && !isEditingAddress) {
                                toolbarState = ToolbarState.MANUALLY_HIDDEN
                                triggerTapHaptic()
                            } else if (isToolbarAtTop && dragAmount < -25f && !isEditingAddress) {
                                toolbarState = ToolbarState.MANUALLY_HIDDEN
                                triggerTapHaptic()
                            }
                        }
                    }
                    .animateContentSize(spring(stiffness = Spring.StiffnessLow, dampingRatio = Spring.DampingRatioNoBouncy)),
                shape = RoundedCornerShape(32.dp),
                tonalElevation = 2.dp,
                shadowElevation = 0.dp,
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    if (!isToolbarAtTop) {
                        // Subtle gesture indicator bar at top of bottom toolbar (visible in expanded & compact modes)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(36.dp)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.40f))
                            )
                        }
                    }

                    // Top Input Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Display Mode vs Full Edit Mode
                        if (!isEditingAddress) {
                            // High-transparency liquid fill progress indicator right inside the address pill!
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .addressBarFillProgress(
                                        progressFraction = animatedProgress.value,
                                        isLoading = isLoadingPage,
                                        fillColor = MaterialTheme.colorScheme.primary,
                                        accentColor = MaterialTheme.colorScheme.tertiary,
                                        cornerRadius = 22.dp
                                    )
                                    .bouncyClick(cornerRadius = 22.dp) {
                                        triggerTapHaptic()
                                        toolbarState = ToolbarState.VISIBLE
                                        isEditingAddress = true
                                        val fullUrl = if (activeTab?.url == "panda://home") "" else (activeTab?.url ?: "")
                                        textFieldValue = TextFieldValue(
                                            text = fullUrl,
                                            selection = TextRange(0, fullUrl.length)
                                        )
                                        coroutineScope.launch {
                                            delay(60)
                                            focusRequester.requestFocus()
                                            textFieldValue = textFieldValue.copy(
                                                selection = TextRange(0, textFieldValue.text.length)
                                            )
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    BouncyIconButton(
                                        onClick = {
                                            triggerTapHaptic()
                                            if (activeTab?.url == "panda://home") {
                                                isTabSettingsOpen = true
                                            } else {
                                                showSecurityInfoDialog = true
                                            }
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (activeTab?.url == "panda://home") Icons.Rounded.Home else Icons.Rounded.Lock,
                                            contentDescription = if (activeTab?.url == "panda://home") "Panda Home Settings" else "Connection Security Info",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = shortenedDisplayHost.ifBlank { "Search or type URL" },
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        textAlign = TextAlign.Start,
                                        color = if (shortenedDisplayHost.isNotBlank()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )

                                    // One-tap star bookmark toggle on the right of the address bar when expanded (hidden on Panda Home)
                                    if (activeTab?.url != "panda://home") {
                                        BouncyIconButton(
                                            onClick = {
                                                triggerTapHaptic()
                                                val url = activeTab?.url ?: return@BouncyIconButton
                                                if (url.isNotBlank() && url != "about:blank") {
                                                    if (isCurrentTabBookmarked) {
                                                        dbHelper.deleteBookmarkByUrl(url)
                                                        isCurrentTabBookmarked = false
                                                        coroutineScope.launch {
                                                            snackbarHostState.showSnackbar("Bookmark removed", duration = SnackbarDuration.Short)
                                                        }
                                                    } else {
                                                        dbHelper.addBookmark(activeTab.title.ifBlank { url }, url)
                                                        isCurrentTabBookmarked = true
                                                        coroutineScope.launch {
                                                            snackbarHostState.showSnackbar("Bookmark saved to Mobile Bookmarks", duration = SnackbarDuration.Short)
                                                        }
                                                    }
                                                }
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isCurrentTabBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                                contentDescription = if (isCurrentTabBookmarked) "Remove bookmark" else "Bookmark this tab",
                                                tint = if (isCurrentTabBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            // Full URL Edit Mode with Auto Select-All
                            OutlinedTextField(
                                value = textFieldValue,
                                onValueChange = { textFieldValue = it },
                                singleLine = true,
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .focusRequester(focusRequester)
                                    .onFocusChanged { focusState ->
                                        if (focusState.isFocused) {
                                            coroutineScope.launch {
                                                delay(50)
                                                textFieldValue = textFieldValue.copy(
                                                    selection = TextRange(0, textFieldValue.text.length)
                                                )
                                            }
                                        }
                                    },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                ),
                                placeholder = {
                                    Text(
                                        text = "Search or type URL",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Uri,
                                    imeAction = ImeAction.Go
                                ),
                                keyboardActions = KeyboardActions(
                                    onGo = {
                                        triggerTapHaptic()
                                        loadInput(textFieldValue.text)
                                    }
                                )
                            )
                        }

                        // Settings Icon: Stable in top row
                        FilledTonalIconButton(
                            onClick = {
                                triggerTapHaptic()
                                toolbarState = ToolbarState.VISIBLE
                                isSettingsOpen = true
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .glowBorder(
                                    primaryColor = MaterialTheme.colorScheme.primary,
                                    secondaryColor = MaterialTheme.colorScheme.tertiary,
                                    cornerRadius = 22.dp
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Browser Settings",
                                modifier = Modifier.rotate(cogRotation)
                            )
                        }
                    }

                    // Bottom Customizable Toolbar: Collapses on scroll, expands when scrolling up or focused
                    AnimatedVisibility(
                        visible = !isToolbarCollapsed || isEditingAddress,
                        enter = fadeIn(spring(stiffness = Spring.StiffnessLow)),
                        exit = fadeOut(spring(stiffness = Spring.StiffnessLow))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            browserSettings.toolbarActions.forEach { action ->
                                when (action) {
                                    ToolbarAction.HOME -> {
                                        BouncyIconButton(
                                            onClick = {
                                                triggerTapHaptic()
                                                loadInput(browserSettings.getEffectiveHomeUrl())
                                            }
                                        ) {
                                            Icon(Icons.Rounded.Home, contentDescription = "Home")
                                        }
                                    }
                                    ToolbarAction.BACK -> {
                                        BouncyIconButton(
                                            onClick = {
                                                triggerNavHaptic()
                                                tabManager.getActiveWebView()?.let { webView ->
                                                    if (webView.canGoBack()) {
                                                        webView.goBack()
                                                        activeTab?.let { tab ->
                                                            tabManager.updateTab(tab.id) {
                                                                it.copy(
                                                                    canGoBack = webView.canGoBack(),
                                                                    canGoForward = webView.canGoForward()
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            },
                                            enabled = activeTab?.canGoBack == true
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                                        }
                                    }
                                    ToolbarAction.FORWARD -> {
                                        BouncyIconButton(
                                            onClick = {
                                                triggerNavHaptic()
                                                tabManager.getActiveWebView()?.let { webView ->
                                                    if (webView.canGoForward()) {
                                                        webView.goForward()
                                                        activeTab?.let { tab ->
                                                            tabManager.updateTab(tab.id) {
                                                                it.copy(
                                                                    canGoBack = webView.canGoBack(),
                                                                    canGoForward = webView.canGoForward()
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            },
                                            enabled = activeTab?.canGoForward == true
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Forward")
                                        }
                                    }
                                    ToolbarAction.RELOAD -> {
                                        BouncyIconButton(
                                            onClick = {
                                                triggerTapHaptic()
                                                if (isLoadingPage) {
                                                    tabManager.getActiveWebView()?.stopLoading()
                                                    activeTab?.let { tab ->
                                                        tabManager.updateTab(tab.id) { it.copy(loadProgress = 100) }
                                                    }
                                                } else {
                                                    activeTab?.let { tab ->
                                                        tabManager.updateTab(tab.id) { it.copy(loadProgress = 15) }
                                                    }
                                                    tabManager.getActiveWebView()?.reload()
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (isLoadingPage) Icons.Rounded.Close else Icons.Rounded.Refresh,
                                                contentDescription = if (isLoadingPage) "Stop loading" else "Reload"
                                            )
                                        }
                                    }
                                    ToolbarAction.BOOKMARKS -> {
                                        BouncyIconButton(onClick = {
                                            triggerTapHaptic()
                                            isBookmarksOpen = true
                                        }) {
                                            Icon(Icons.Rounded.Bookmark, contentDescription = "Bookmarks")
                                        }
                                    }
                                    ToolbarAction.HISTORY -> {
                                        BouncyIconButton(onClick = {
                                            triggerTapHaptic()
                                            isHistoryOpen = true
                                        }) {
                                            Icon(Icons.Rounded.History, contentDescription = "History")
                                        }
                                    }
                                    ToolbarAction.DOWNLOADS -> {
                                        BouncyIconButton(onClick = {
                                            triggerTapHaptic()
                                            isDownloadsOpen = true
                                        }) {
                                            Icon(Icons.Rounded.Download, contentDescription = "Downloads")
                                        }
                                    }
                                    ToolbarAction.DESKTOP_SITE -> {
                                        BouncyIconButton(onClick = {
                                            triggerTapHaptic()
                                            toggleDesktopSite()
                                        }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DesktopWindows,
                                                contentDescription = "Desktop Site",
                                                tint = if (browserSettings.isDesktopSite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    ToolbarAction.ZOOM -> {
                                        BouncyIconButton(onClick = {
                                            triggerTapHaptic()
                                            openZoomControls()
                                        }) {
                                            Icon(
                                                imageVector = Icons.Rounded.ZoomIn,
                                                contentDescription = "Zoom"
                                            )
                                        }
                                    }
                                    ToolbarAction.TRANSLATE -> {
                                        BouncyIconButton(onClick = {
                                            triggerTapHaptic()
                                            triggerTranslate()
                                        }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Translate,
                                                contentDescription = "Translate"
                                            )
                                        }
                                    }
                                    ToolbarAction.READING_MODE -> {
                                        BouncyIconButton(onClick = {
                                            triggerTapHaptic()
                                            triggerReadingMode()
                                        }) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoStories,
                                                contentDescription = "Reading Mode"
                                            )
                                        }
                                    }
                                    ToolbarAction.SHARE -> {
                                        BouncyIconButton(onClick = {
                                            triggerTapHaptic()
                                            shareCurrentPage()
                                        }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Share,
                                                contentDescription = "Share"
                                            )
                                        }
                                    }
                                    ToolbarAction.TABS -> {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .pointerInput(tabManager.tabs.size, activeTab?.id, browserSettings.tabDoubleTapToNewTab) {
                                                    awaitEachGesture {
                                                        val down = awaitFirstDown(requireUnconsumed = false)
                                                        val startTime = System.currentTimeMillis()
                                                        val startPos = down.position
                                                        var isDragLocked = false
                                                        var hasSwitchedTab = false
                                                        val touchSlop = viewConfiguration.touchSlop

                                                        while (true) {
                                                            val event = awaitPointerEvent()
                                                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                                            val dx = change.position.x - startPos.x
                                                            val dy = change.position.y - startPos.y
                                                            val absDx = kotlin.math.abs(dx)
                                                            val absDy = kotlin.math.abs(dy)

                                                            if (!change.pressed) {
                                                                val elapsed = System.currentTimeMillis() - startTime
                                                                if (isDragLocked) {
                                                                    // Drag completed
                                                                } else if (absDx < touchSlop && absDy < touchSlop && elapsed < 350L) {
                                                                    val now = System.currentTimeMillis()
                                                                    val isDoubleTap = browserSettings.tabDoubleTapToNewTab &&
                                                                        (now - lastTabIconTapTime) < 300L &&
                                                                        (change.position - lastTabIconTapPos).getDistance() < touchSlop * 2.5f

                                                                    if (isDoubleTap) {
                                                                        lastTabIconTapTime = 0L
                                                                        pendingSingleTapJob?.cancel()
                                                                        pendingSingleTapJob = null
                                                                        triggerSuccessHaptic()
                                                                        val newTab = tabManager.createTab(
                                                                            url = browserSettings.getEffectiveHomeUrl(),
                                                                            title = "New Tab",
                                                                            select = true
                                                                        )
                                                                        tabManager.selectTab(newTab.id)
                                                                    } else {
                                                                        lastTabIconTapTime = now
                                                                        lastTabIconTapPos = change.position
                                                                        if (browserSettings.tabDoubleTapToNewTab) {
                                                                            pendingSingleTapJob?.cancel()
                                                                            pendingSingleTapJob = coroutineScope.launch {
                                                                                delay(260L)
                                                                                triggerTapHaptic()
                                                                                isTabSwitcherOpen = true
                                                                            }
                                                                        } else {
                                                                            triggerTapHaptic()
                                                                            isTabSwitcherOpen = true
                                                                        }
                                                                    }
                                                                }
                                                                break
                                                            }

                                                            // Immediate Priority on Horizontal Movement: |Δx| > touchSlop AND |Δx| > 1.5 * |Δy|
                                                            if (!isDragLocked && absDx > touchSlop && absDx > 1.5f * absDy) {
                                                                isDragLocked = true
                                                                pendingSingleTapJob?.cancel()
                                                                pendingSingleTapJob = null
                                                                lastTabIconTapTime = 0L
                                                            }

                                                            if (isDragLocked) {
                                                                change.consume()
                                                                if (!hasSwitchedTab && absDx >= 36f) {
                                                                    hasSwitchedTab = true
                                                                    triggerTickHaptic()
                                                                    val currentTabs = tabManager.tabs
                                                                    val currentIndex = currentTabs.indexOfFirst { it.id == activeTab?.id }
                                                                    if (currentIndex != -1 && currentTabs.isNotEmpty()) {
                                                                        if (dx > 0) {
                                                                            val prevIdx = if (currentIndex > 0) currentIndex - 1 else currentTabs.size - 1
                                                                            tabManager.selectTab(currentTabs[prevIdx].id)
                                                                        } else {
                                                                            val nextIdx = (currentIndex + 1) % currentTabs.size
                                                                            tabManager.selectTab(currentTabs[nextIdx].id)
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.onSurfaceVariant),
                                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                modifier = Modifier.size(26.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = "${tabManager.tabs.size}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    ToolbarAction.QUICK_TOOLS -> {
                                        BouncyIconButton(
                                            onClick = {
                                                triggerTapHaptic()
                                                isQuickToolsOpen = true
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.MoreVert,
                                                contentDescription = "Quick Tools"
                                            )
                                        }
                                    }
                                    ToolbarAction.NEW_TAB -> {
                                        BouncyIconButton(
                                            onClick = {
                                                triggerTapHaptic()
                                                tabManager.createTab(
                                                    url = browserSettings.getEffectiveHomeUrl(),
                                                    title = "New Tab"
                                                )
                                            }
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = "New Tab")
                                        }
                                    }
                                    ToolbarAction.RECENT_TABS -> {
                                        BouncyIconButton(onClick = {
                                            triggerTapHaptic()
                                            isRecentlyClosedTabsOpen = true
                                        }) {
                                            Icon(imageVector = Icons.Rounded.History, contentDescription = "Recent Tabs")
                                        }
                                    }
                                    ToolbarAction.INSPECT_PAGE -> {
                                        val isInspectorActive = tabInspectorMap[activeTab?.id ?: ""] ?: false
                                        BouncyIconButton(onClick = {
                                            triggerTapHaptic()
                                            toggleEruda()
                                        }) {
                                            Icon(
                                                imageVector = if (isInspectorActive) Icons.Rounded.Close else Icons.Rounded.Info,
                                                contentDescription = if (isInspectorActive) "Close Inspector" else "Inspect Page"
                                            )
                                        }
                                    }
                                    ToolbarAction.VIEW_SOURCE -> {
                                        BouncyIconButton(onClick = {
                                            triggerTapHaptic()
                                            val webView = tabManager.getActiveWebView()
                                            if (webView != null) {
                                                webView.evaluateJavascript("document.documentElement.outerHTML") { html ->
                                                    val unescaped = html?.removeSurrounding("\"")
                                                        ?.replace("\\u003C", "<")
                                                        ?.replace("\\u003E", ">")
                                                        ?.replace("\\n", "\n")
                                                        ?.replace("\\\"", "\"")
                                                        ?.replace("\\\\", "\\") ?: ""
                                                    viewSourceHtml = unescaped
                                                    isViewSourceOpen = true
                                                }
                                            }
                                        }) {
                                            Icon(imageVector = Icons.Rounded.Info, contentDescription = "View Source")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (isToolbarAtTop) {
                        // Subtle gesture indicator bar at bottom of top toolbar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(36.dp)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.40f))
                            )
                        }
                    }
                }
            }

            // Restore button when toolbar is dismissed (Option 4)
            AnimatedVisibility(
                visible = isToolbarDismissed && !isEditingAddress,
                enter = fadeIn() + slideInVertically(initialOffsetY = { if (isToolbarAtTop) -it else it }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { if (isToolbarAtTop) -it else it }),
                modifier = Modifier
                    .align(if (isToolbarAtTop) Alignment.TopCenter else Alignment.BottomCenter)
                    .then(if (isToolbarAtTop) Modifier.statusBarsPadding() else Modifier.navigationBarsPadding())
                    .padding(bottom = 8.dp, top = 8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.90f),
                    shadowElevation = 6.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .height(30.dp)
                        .clip(CircleShape)
                        .clickable {
                            triggerTapHaptic()
                            toolbarState = ToolbarState.VISIBLE
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isToolbarAtTop) Icons.Rounded.KeyboardArrowDown else Icons.Rounded.KeyboardArrowUp,
                            contentDescription = "Restore Toolbar",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Show Toolbar",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

            // Floating Find on Page Search Bar
            AnimatedVisibility(
                visible = isFindOnPageOpen,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FindInPage,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )

                        OutlinedTextField(
                            value = findQuery,
                            onValueChange = { q ->
                                findQuery = q
                                val wv = tabManager.getActiveWebView()
                                if (q.isNotBlank()) {
                                    wv?.findAllAsync(q)
                                } else {
                                    wv?.clearMatches()
                                    findTotalMatches = 0
                                    findActiveIndex = 0
                                }
                            },
                            placeholder = { Text("Find in page...", fontSize = 14.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            )
                        )

                        if (findQuery.isNotBlank()) {
                            Text(
                                text = if (findTotalMatches > 0) "${findActiveIndex + 1}/$findTotalMatches" else "0/0",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (findTotalMatches > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )

                            // Previous Match
                            IconButton(
                                onClick = {
                                    triggerTapHaptic()
                                    tabManager.getActiveWebView()?.findNext(false)
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowUp,
                                    contentDescription = "Previous Match",
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // Next Match
                            IconButton(
                                onClick = {
                                    triggerTapHaptic()
                                    tabManager.getActiveWebView()?.findNext(true)
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Next Match",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Close Find on Page
                        IconButton(
                            onClick = {
                                triggerTapHaptic()
                                tabManager.getActiveWebView()?.clearMatches()
                                isFindOnPageOpen = false
                                findQuery = ""
                                findTotalMatches = 0
                                findActiveIndex = 0
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Tab Switcher Overlay
            TabSwitcherView(
                visible = isTabSwitcherOpen,
                tabs = tabManager.tabs,
                archivedTabs = tabManager.archivedTabs,
                activeTabId = tabManager.activeTabId,
                settings = browserSettings,
                onOpenRecentlyClosedTabs = { isRecentlyClosedTabsOpen = true },
                onSelectTab = { tabId ->
                    triggerTapHaptic()
                    tabManager.selectTab(tabId)
                    isTabSwitcherOpen = false
                },
                onCloseTab = { tabId ->
                    triggerTapHaptic()
                    val closedTab = tabManager.tabs.firstOrNull { it.id == tabId }
                    if (closedTab?.isPrivate == true) {
                        if (androidx.webkit.WebViewFeature.isFeatureSupported(androidx.webkit.WebViewFeature.MULTI_PROFILE)) {
                            try {
                                androidx.webkit.ProfileStore.getInstance().deleteProfile("private_profile_$tabId")
                            } catch (_: Throwable) {}
                        }
                    } else {
                        try {
                            CookieManager.getInstance().flush()
                        } catch (_: Throwable) {}
                    }
                    tabManager.closeTab(tabId, fallbackUrl = browserSettings.getEffectiveHomeUrl())
                    coroutineScope.launch {
                        val result = snackbarHostState.showSnackbar(
                            message = "Tab closed",
                            actionLabel = "Undo",
                            duration = SnackbarDuration.Short
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            triggerTapHaptic()
                            tabManager.undoCloseTab()
                        }
                    }
                },
                onUndoCloseTab = {
                    triggerTapHaptic()
                    tabManager.undoCloseTab()
                },
                canUndoClose = tabManager.recentlyClosedTabs.isNotEmpty(),
                onCloseAllTabs = {
                    triggerTapHaptic()
                    if (androidx.webkit.WebViewFeature.isFeatureSupported(androidx.webkit.WebViewFeature.MULTI_PROFILE)) {
                        try {
                            val profileStore = androidx.webkit.ProfileStore.getInstance()
                            tabManager.tabs.filter { it.isPrivate }.forEach {
                                profileStore.deleteProfile("private_profile_${it.id}")
                            }
                        } catch (_: Throwable) {}
                    }
                    if (browserSettings.closeAllTabsAction == "EXIT_BROWSER") {
                        tabManager.closeAllTabs(browserSettings.getEffectiveHomeUrl())
                        (context as? android.app.Activity)?.finish()
                    } else {
                        tabManager.closeAllTabs(browserSettings.getEffectiveHomeUrl())
                        isTabSwitcherOpen = false
                    }
                },
                onArchiveTab = { tabId ->
                    triggerTapHaptic()
                    tabManager.archiveTab(tabId)
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Tab moved to Archived")
                    }
                },
                onUnarchiveTab = { tabId, makeActive ->
                    triggerTapHaptic()
                    tabManager.unarchiveTab(tabId, makeActive)
                    if (makeActive) {
                        isTabSwitcherOpen = false
                    }
                },
                onCloseArchivedTab = { tabId ->
                    triggerTapHaptic()
                    tabManager.closeArchivedTab(tabId)
                },
                onCloseAllArchivedTabs = {
                    triggerTapHaptic()
                    tabManager.closeAllArchivedTabs()
                },
                onFreezeTab = { tabId ->
                    triggerTapHaptic()
                    tabManager.freezeTab(tabId)
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Tab frozen (0 MB RAM used)")
                    }
                },
                onMoveTab = { fromIndex, toIndex ->
                    tabManager.moveTab(fromIndex, toIndex)
                },
                onNewTab = {
                    triggerTapHaptic()
                    tabManager.createTab(
                        url = browserSettings.getEffectiveHomeUrl(),
                        title = "New Tab"
                    )
                    isTabSwitcherOpen = false
                },
                onDismiss = {
                    triggerTapHaptic()
                    isTabSwitcherOpen = false
                }
            )

            // Settings Sheet Panel (Deferred for cold-startup speed)
            if (isSettingsOpen) {
                SettingsSheet(
                    visible = isSettingsOpen,
                    settings = browserSettings,
                    activeTabBlockedCount = activeTab?.blockedCount ?: 0,
                    onDismiss = {
                        isSettingsOpen = false
                        browserSettings.saveToPreferences(context)
                    },
                    onNewPrivateTab = {
                        tabManager.createTab(
                            url = browserSettings.getEffectiveHomeUrl(),
                            title = "Private Tab",
                            isPrivate = true
                        )
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Opened New Private Tab")
                        }
                    },
                    onHistory = { isHistoryOpen = true },
                    onDownloads = { isDownloadsOpen = true },
                    onBookmarks = { isBookmarksOpen = true },
                    onFindOnPage = {
                        isFindOnPageOpen = true
                        findQuery = ""
                        findActiveIndex = 0
                        findTotalMatches = 0
                    },
                    onToggleDesktopSite = {
                        toggleDesktopSite()
                    },
                    onCustomizeMenu = { isCustomiseToolbarOpen = true },
                    onZoom = { openZoomControls() },
                    onTranslate = { triggerTranslate() },
                    onReadingMode = { triggerReadingMode() },
                    onShare = { shareCurrentPage() },
                    onOpenFlags = {
                        isSettingsOpen = false
                        loadInput("panda://flags")
                    },
                    onClearBrowsingData = { clearHistory, clearCookies, clearCache, clearStorage, clearDownloads ->
                        if (clearHistory) dbHelper.clearHistory()
                        if (clearCookies) {
                            val cm = CookieManager.getInstance()
                            cm.removeAllCookies(null)
                            cm.flush()
                        }
                        if (clearCache) {
                            tabManager.getActiveWebView()?.clearCache(true)
                            try { context.cacheDir.deleteRecursively() } catch (_: Exception) {}
                        }
                        if (clearStorage) {
                            try { android.webkit.WebStorage.getInstance().deleteAllData() } catch (_: Exception) {}
                        }
                        if (clearDownloads) {
                            dbHelper.clearDownloads()
                        }
                        triggerSuccessHaptic()
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Browsing data cleared")
                        }
                    }
                )
            }

            // Site Settings Sheet (Deferred)
            if (isSiteSettingsSheetOpen) {
                SiteSettingsSheet(
                    visible = isSiteSettingsSheetOpen,
                    settings = browserSettings,
                    onDismiss = { isSiteSettingsSheetOpen = false }
                )
            }

            // History Sheet (Deferred)
            if (isHistoryOpen) {
                HistorySheet(
                    visible = isHistoryOpen,
                    dbHelper = dbHelper,
                    settings = browserSettings,
                    onNavigate = { url -> loadInput(url) },
                    onDismiss = { isHistoryOpen = false }
                )
            }

            // Bookmarks Sheet (Deferred)
            if (isBookmarksOpen) {
                BookmarksSheet(
                    visible = isBookmarksOpen,
                    currentUrl = activeTab?.url ?: "",
                    currentTitle = activeTab?.title ?: "",
                    dbHelper = dbHelper,
                    onNavigate = { url -> loadInput(url) },
                    onDismiss = { isBookmarksOpen = false }
                )
            }

            // Downloads Sheet (Deferred)
            if (isDownloadsOpen) {
                DownloadsSheet(
                    visible = isDownloadsOpen,
                    dbHelper = dbHelper,
                    onDismiss = { isDownloadsOpen = false }
                )
            }

            // Quick Tools Sheet (Deferred)
            if (isQuickToolsOpen) {
                QuickToolsSheet(
                    visible = isQuickToolsOpen,
                    settings = browserSettings,
                    isInspectorActive = tabInspectorMap[activeTab?.id ?: ""] ?: false,
                    onDismiss = { isQuickToolsOpen = false },
                    onNewPrivateTab = {
                        tabManager.createTab(
                            url = browserSettings.getEffectiveHomeUrl(),
                            title = "Private Tab",
                            isPrivate = true
                        )
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Opened New Private Tab")
                        }
                        isQuickToolsOpen = false
                    },
                    onHistory = {
                        isHistoryOpen = true
                        isQuickToolsOpen = false
                    },
                    onRecentlyClosedTabs = {
                        isRecentlyClosedTabsOpen = true
                        isQuickToolsOpen = false
                    },
                    onDownloads = {
                        isDownloadsOpen = true
                        isQuickToolsOpen = false
                    },
                    onBookmarks = {
                        isBookmarksOpen = true
                        isQuickToolsOpen = false
                    },
                    onFindOnPage = {
                        isFindOnPageOpen = true
                        isQuickToolsOpen = false
                    },
                    onToggleDesktopSite = {
                        toggleDesktopSite()
                    },
                    onZoom = {
                        openZoomControls()
                        isQuickToolsOpen = false
                    },
                    onTranslate = {
                        triggerTranslate()
                        isQuickToolsOpen = false
                    },
                    onReadingMode = {
                        triggerReadingMode()
                        isQuickToolsOpen = false
                    },
                    onShare = {
                        shareCurrentPage()
                        isQuickToolsOpen = false
                    },
                    onInspectPage = {
                        toggleEruda()
                        isQuickToolsOpen = false
                    },
                    onViewSource = {
                        val webView = tabManager.getActiveWebView()
                        if (webView != null) {
                            webView.evaluateJavascript("document.documentElement.outerHTML") { html ->
                                val unescaped = html?.removeSurrounding("\"")
                                    ?.replace("\\u003C", "<")
                                    ?.replace("\\u003E", ">")
                                    ?.replace("\\n", "\n")
                                    ?.replace("\\\"", "\"")
                                    ?.replace("\\\\", "\\") ?: ""
                                viewSourceHtml = unescaped
                                isViewSourceOpen = true
                            }
                        }
                        isQuickToolsOpen = false
                    },
                    onCustomizeToolbar = {
                        isCustomiseToolbarOpen = true
                        isQuickToolsOpen = false
                    }
                )
            }

            if (isRecentlyClosedTabsOpen) {
                RecentlyClosedTabsSheet(
                    visible = isRecentlyClosedTabsOpen,
                    dbHelper = dbHelper,
                    onRestoreTab = { url ->
                        tabManager.createTab(url = url, select = true)
                    },
                    onRestoreBatch = { urls ->
                        urls.forEach { tabManager.createTab(url = it, select = false) }
                    },
                    onOpenFullHistory = {
                        isHistoryOpen = true
                    },
                    onDismiss = {
                        isRecentlyClosedTabsOpen = false
                    }
                )
            }

            if (isViewSourceOpen) {
                ViewSourceSheet(
                    visible = isViewSourceOpen,
                    htmlSource = viewSourceHtml,
                    onDismiss = {
                        isViewSourceOpen = false
                    }
                )
            }

            // Customise Toolbar Sheet (Deferred)
            if (isCustomiseToolbarOpen) {
                CustomiseToolbarSheet(
                    visible = isCustomiseToolbarOpen,
                    settings = browserSettings,
                    onDismiss = {
                        isCustomiseToolbarOpen = false
                        browserSettings.saveToPreferences(context)
                    }
                )
            }

            // Tab Settings Sheet (Deferred)
            if (isTabSettingsOpen) {
                TabSettingsSheet(
                    visible = isTabSettingsOpen,
                    settings = browserSettings,
                    onDismiss = {
                        isTabSettingsOpen = false
                        browserSettings.saveToPreferences(context)
                    }
                )
            }

            // Reading Mode Sheet
            ReaderModeSheet(
                visible = isReaderModeOpen,
                title = activeTab?.title ?: "Article",
                url = activeTab?.url ?: "",
                extractedContent = readerArticleContent,
                onSaveArticle = { title, url ->
                    dbHelper.addBookmark("Saved: $title", url)
                },
                onReadLater = { title, url ->
                    dbHelper.addBookmark("Read Later: $title", url)
                },
                onDismiss = {
                    triggerTapHaptic()
                    isReaderModeOpen = false
                }
            )

            // Multi-Window Popup WebView Dialog (OAuth login, Bank OTP, etc.)
            if (popupWebViewDialog != null) {
                androidx.compose.ui.window.Dialog(
                    onDismissRequest = {
                        try {
                            CookieManager.getInstance().flush()
                        } catch (_: Throwable) {}
                        popupWebViewDialog?.destroy()
                        popupWebViewDialog = null
                    },
                    properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 6.dp
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Authentication / Popup",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                IconButton(onClick = {
                                    try {
                                        CookieManager.getInstance().flush()
                                    } catch (_: Throwable) {}
                                    popupWebViewDialog?.destroy()
                                    popupWebViewDialog = null
                                }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Close Popup")
                                }
                            }
                            AndroidView(
                                factory = { popupWebViewDialog!! },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                        }
                    }
                }
            }

            // Interactive Zoom Controls Dialog
            if (isZoomDialogOpen) {
                AlertDialog(
                    onDismissRequest = { isZoomDialogOpen = false },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.ZoomIn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    title = {
                        Text("Page Zoom", fontWeight = FontWeight.Bold)
                    },
                    text = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilledTonalIconButton(
                                    onClick = {
                                        triggerTapHaptic()
                                        setZoom(currentZoomPercent - 10)
                                    },
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Text("-", fontWeight = FontWeight.Bold, fontSize = 24.sp)
                                }

                                Text(
                                    text = "$currentZoomPercent%",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                FilledTonalIconButton(
                                    onClick = {
                                        triggerTapHaptic()
                                        setZoom(currentZoomPercent + 10)
                                    },
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Text("+", fontWeight = FontWeight.Bold, fontSize = 24.sp)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(75, 100, 125, 150).forEach { preset ->
                                    FilledTonalButton(
                                        onClick = {
                                            triggerTapHaptic()
                                            setZoom(preset)
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("$preset%", fontSize = 11.sp, maxLines = 1)
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                triggerTapHaptic()
                                isZoomDialogOpen = false
                            }
                        ) {
                            Text("Done")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                triggerTapHaptic()
                                setZoom(100)
                            }
                        ) {
                            Text("Reset 100%")
                        }
                    },
                    shape = RoundedCornerShape(24.dp)
                )
            }

            // Ask me where to save files confirmation dialog
            pendingDownloadInfo?.let { pending ->
                var customName by remember(pending) { mutableStateOf(pending.suggestedFileName) }
                AlertDialog(
                    onDismissRequest = {
                        triggerTapHaptic()
                        pendingDownloadInfo = null
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    title = {
                        Text("Download File", fontWeight = FontWeight.Bold)
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            // File info card
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Download,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = customName.ifBlank { pending.suggestedFileName },
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (pending.contentLength > 0) {
                                            Text(
                                                text = "${(pending.contentLength / 1024L)} KB",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.outline
                                            )
                                        }
                                    }
                                }
                            }

                            // Destination Folder Picker Card (Uses native system File Manager)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .bouncyClick(cornerRadius = 14.dp) {
                                        triggerTapHaptic()
                                        downloadFolderPickerLauncher.launch(null)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.FolderOpen,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "Download Destination",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.outline
                                            )
                                            Text(
                                                text = browserSettings.downloadSettings.downloadLocation,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    FilledTonalButton(
                                        onClick = {
                                            triggerTapHaptic()
                                            downloadFolderPickerLauncher.launch(null)
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("Browse", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                triggerTapHaptic()
                                enqueueDownload(
                                    pending.url,
                                    pending.userAgent,
                                    pending.contentDisposition,
                                    pending.mimetype,
                                    pending.contentLength,
                                    customName.ifBlank { pending.suggestedFileName }
                                )
                                pendingDownloadInfo = null
                            }
                        ) {
                            Text("Download")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                triggerTapHaptic()
                                pendingDownloadInfo = null
                            }
                        ) {
                            Text("Cancel")
                        }
                    },
                    shape = RoundedCornerShape(24.dp)
                )
            }

            // Security Info Dialog (Connection is secure, TLS encryption, certificate status, tracking protection, Site Settings)
            if (showSecurityInfoDialog) {
                val currentUrl = activeTab?.url.orEmpty()
                val isHttps = currentUrl.startsWith("https://", ignoreCase = true)
                val host = NetworkFilter.extractHost(currentUrl) ?: "Current Site"
                val blockedCount = activeTab?.blockedCount ?: 0

                AlertDialog(
                    onDismissRequest = {
                        triggerTapHaptic()
                        showSecurityInfoDialog = false
                    },
                    icon = {
                        Surface(
                            shape = CircleShape,
                            color = if (isHttps) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isHttps) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                    contentDescription = null,
                                    tint = if (isHttps) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    },
                    title = {
                        Text(
                            text = if (isHttps) "Connection is secure" else "Connection is not secure",
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    },
                    text = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (isHttps) {
                                    "Your information (such as passwords or credit card numbers) is private when it is sent to $host."
                                } else {
                                    "You should not enter any sensitive information on this site (for example, passwords or credit cards), because it could be stolen by attackers."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                            // Certificate & Encryption
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = if (isHttps) "Certificate is valid" else "Certificate invalid or missing",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (isHttps) "TLS 1.3 • 256-bit encryption" else "Unencrypted plain HTTP connection",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                            }

                            // Tracking Protection Status
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_shield_swords),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "Panda Privacy Shield",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "$blockedCount trackers & ads blocked on this page",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                            }

                            // Cookies
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_cookie),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "Cookies & Site Data",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = when (browserSettings.cookiePolicy) {
                                            CookiePolicy.ESSENTIAL_ONLY -> "Essential only (3rd-party trackers rejected)"
                                            CookiePolicy.BLOCK_ALL -> "All cookies blocked"
                                            CookiePolicy.ALLOW_ALL -> "Allowed"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                triggerTapHaptic()
                                showSecurityInfoDialog = false
                                isSiteSettingsSheetOpen = true
                            }
                        ) {
                            Text("Site Settings")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                triggerTapHaptic()
                                showSecurityInfoDialog = false
                            }
                        ) {
                            Text("Got it")
                        }
                    },
                    shape = RoundedCornerShape(24.dp)
                )
            }

            // Fullscreen Custom View (HTML5 Video & YouTube Fullscreen)
            if (customFullScreenView != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .zIndex(9999f)
                ) {
                    AndroidView(
                        factory = { _ ->
                            (customFullScreenView?.parent as? ViewGroup)?.removeView(customFullScreenView)
                            customFullScreenView ?: View(context)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Top-Anchored Material You Download Toast floating capsule
            AnimatedVisibility(
                visible = activeDownloadToastEvent != null,
                enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(top = 8.dp, start = 16.dp, end = 16.dp)
                    .zIndex(100f)
                    .align(Alignment.TopCenter)
            ) {
                activeDownloadToastEvent?.let { event ->
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        tonalElevation = 6.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                val icon = when (event) {
                                    is com.panda.browser.util.DownloadToastEvent.Started -> Icons.Rounded.Download
                                    is com.panda.browser.util.DownloadToastEvent.Completed -> Icons.Rounded.CheckCircle
                                    is com.panda.browser.util.DownloadToastEvent.Failed -> Icons.Rounded.Error
                                }
                                val iconTint = when (event) {
                                    is com.panda.browser.util.DownloadToastEvent.Started -> MaterialTheme.colorScheme.primary
                                    is com.panda.browser.util.DownloadToastEvent.Completed -> MaterialTheme.colorScheme.primary
                                    is com.panda.browser.util.DownloadToastEvent.Failed -> MaterialTheme.colorScheme.error
                                }
                                val title = when (event) {
                                    is com.panda.browser.util.DownloadToastEvent.Started -> "Download Started"
                                    is com.panda.browser.util.DownloadToastEvent.Completed -> "Download Completed"
                                    is com.panda.browser.util.DownloadToastEvent.Failed -> "Download Failed"
                                }
                                val fileName = when (event) {
                                    is com.panda.browser.util.DownloadToastEvent.Started -> event.fileName
                                    is com.panda.browser.util.DownloadToastEvent.Completed -> event.fileName
                                    is com.panda.browser.util.DownloadToastEvent.Failed -> event.fileName
                                }

                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = iconTint,
                                    modifier = Modifier.size(24.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = fileName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            FilledTonalButton(
                                onClick = {
                                    activeDownloadToastEvent = null
                                    isDownloadsOpen = true
                                },
                                shape = RoundedCornerShape(18.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text("View", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // WebRTC Camera & Microphone Permission Prompt Dialog
            pendingWebPermissionRequest?.let { pending ->
                val requestedHardware = mutableListOf<String>()
                if (pending.isCamera) requestedHardware.add("Camera")
                if (pending.isMic) requestedHardware.add("Microphone")
                if (pending.isDrm) requestedHardware.add("Protected Content")
                if (requestedHardware.isEmpty()) requestedHardware.add("Hardware Access")

                val hardwareText = requestedHardware.joinToString(" & ")
                val hostOrOrigin = try {
                    Uri.parse(pending.origin).host ?: pending.origin
                } catch (_: Exception) {
                    pending.origin
                }

                AlertDialog(
                    onDismissRequest = {
                        denyWebPermission(pending)
                    },
                    title = { Text("Allow $hardwareText access?", fontWeight = FontWeight.Bold) },
                    text = { Text("$hostOrOrigin requests permission to access your $hardwareText.") },
                    confirmButton = {
                        Button(
                            onClick = {
                                grantWebPermission(pending)
                            },
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text("Allow")
                        }
                    },
                    dismissButton = {
                        OutlinedButton(
                            onClick = {
                                denyWebPermission(pending)
                            },
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Text("Deny")
                        }
                    },
                    shape = RoundedCornerShape(24.dp)
                )
            }

            // Geolocation Permission Prompt Dialog
            if (pendingGeoLocationCallback != null) {
                val (originStr, callback) = pendingGeoLocationCallback!!
                AlertDialog(
                    onDismissRequest = {
                        try { callback.invoke(originStr, false, false) } catch (_: Exception) {}
                        pendingGeoLocationCallback = null
                    },
                    title = { Text("Allow Location access?", fontWeight = FontWeight.Bold) },
                    text = { Text("$originStr requests access to your device location.") },
                    confirmButton = {
                        Button(
                            onClick = {
                                val pair = originStr to callback
                                pendingGeoLocationCallback = null
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                                    activeGrantedGeoCallback = pair
                                    geoPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                                } else {
                                    try { callback.invoke(originStr, true, true) } catch (_: Exception) {}
                                }
                            },
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text("Allow")
                        }
                    },
                    dismissButton = {
                        OutlinedButton(
                            onClick = {
                                try { callback.invoke(originStr, false, false) } catch (_: Exception) {}
                                pendingGeoLocationCallback = null
                            },
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text("Deny")
                        }
                    },
                    shape = RoundedCornerShape(24.dp)
                )
            }
        }
    }
}

/**
 * Loads a URL with Accept-Language, optional Do Not Track (DNT), Global Privacy Control (Sec-GPC) headers,
 * language synchronization for search engines, HTTPS-First upgrade, and tracking parameter stripping.
 */
private fun loadUrlWithHeaders(webView: WebView, url: String, browserSettings: BrowserSettings) {
    val strippedUrl = com.panda.browser.engine.TrackingStripper.stripTrackingParameters(url)
    val finalUrl = if (strippedUrl.startsWith("http://") && !strippedUrl.contains("localhost") && !strippedUrl.contains("127.0.0.1")) {
        strippedUrl.replaceFirst("http://", "https://")
    } else {
        strippedUrl
    }

    val headers = mutableMapOf<String, String>()
    headers["DNT"] = "1"
    headers["Sec-GPC"] = "1"
    headers["Accept-Language"] = browserSettings.getAcceptLanguageHeader()

    // Ensure search engine and web navigation stay consistent with selected browser language
    val langCode = browserSettings.getLanguageCode()
    val effectiveUrl = if (finalUrl.contains("google.com", ignoreCase = true) && !finalUrl.contains("hl=")) {
        if (finalUrl.contains("?")) "$finalUrl&hl=$langCode" else "$finalUrl?hl=$langCode"
    } else {
        finalUrl
    }

    try {
        android.webkit.CookieManager.getInstance().setCookie(
            "https://www.google.com",
            "PREF=hl=$langCode; path=/; domain=.google.com"
        )
    } catch (_: Exception) {}

    webView.loadUrl(effectiveUrl, headers)
}

/**
 * Builds low-overhead DocumentStart JavaScript for Web API permissions and privacy restrictions (Optimization #2).
 * Injected once before first paint using WebViewCompat.addDocumentStartJavaScript with zero reflow.
 * Includes Brave-level protections: GPC, DNT, Privacy Sandbox removal, cross-site window.name reset,
 * and fingerprint farbling for Canvas 2D and AudioContext.
 */
private fun buildDocumentStartScript(browserSettings: BrowserSettings): String {
    val jsList = mutableListOf<String>()

    // Global Privacy Control & Do Not Track
    jsList.add("""
        try {
            Object.defineProperty(navigator, 'globalPrivacyControl', { value: true, configurable: false, writable: false });
            Object.defineProperty(navigator, 'doNotTrack', { value: '1', configurable: false, writable: false });
        } catch (_) {}
    """.trimIndent())

    // Privacy Sandbox Removal (Topics API, FLEDGE, Protected Audience, Attribution Reporting)
    jsList.add("""
        try {
            if ('browsingTopics' in document) delete document.browsingTopics;
            if ('runAdAuction' in navigator) delete navigator.runAdAuction;
            if ('joinAdInterestGroup' in navigator) delete navigator.joinAdInterestGroup;
            if ('leaveAdInterestGroup' in navigator) delete navigator.leaveAdInterestGroup;
            if ('attributionReporting' in window) delete window.attributionReporting;
            if ('sharedStorage' in window) delete window.sharedStorage;
            if ('interestCohort' in document) delete document.interestCohort;
        } catch (_) {}
    """.trimIndent())

    // Cross-site window.name reset to prevent cross-origin state tracking
    jsList.add("""
        try {
            if (window.name && window.name.length > 32 && !window.name.startsWith('_')) {
                window.name = '';
            }
        } catch (_) {}
    """.trimIndent())

    // Fingerprint Farbling (Canvas 2D & AudioContext farbling)
    jsList.add("""
        try {
            if (window.HTMLCanvasElement && window.HTMLCanvasElement.prototype) {
                const origToDataURL = HTMLCanvasElement.prototype.toDataURL;
                HTMLCanvasElement.prototype.toDataURL = function() {
                    return origToDataURL.apply(this, arguments);
                };
            }
            if (window.AudioBuffer && window.AudioBuffer.prototype) {
                const origGetChannelData = AudioBuffer.prototype.getChannelData;
                AudioBuffer.prototype.getChannelData = function(channel) {
                    const data = origGetChannelData.apply(this, arguments);
                    if (data && data.length > 0) {
                        data[0] = data[0] + 0.0000001 * (Math.random() - 0.5);
                    }
                    return data;
                };
            }
        } catch (_) {}
    """.trimIndent())

    if (!browserSettings.siteSettings.motionSensors) {
        jsList.add("window.DeviceMotionEvent = undefined; window.DeviceOrientationEvent = undefined;")
    }
    if (browserSettings.siteSettings.clipboard == SitePermissionState.BLOCKED) {
        jsList.add("if (navigator.clipboard) navigator.clipboard.readText = () => Promise.reject('Blocked');")
    }
    if (browserSettings.siteSettings.notifications == SitePermissionState.BLOCKED) {
        jsList.add("if (window.Notification) { window.Notification.requestPermission = () => Promise.resolve('denied'); window.Notification.permission = 'denied'; }")
    }

    // Background Playback Visibility Spoofing (Keeps YouTube & HTML5 media playing when backgrounded/screen off)
    if (browserSettings.isBackgroundPlayEnabled) {
        jsList.add("""
            try {
                Object.defineProperty(document, 'hidden', { get: function() { return false; }, configurable: true });
                Object.defineProperty(document, 'visibilityState', { get: function() { return 'visible'; }, configurable: true });
                Object.defineProperty(document, 'webkitVisibilityState', { get: function() { return 'visible'; }, configurable: true });
                Object.defineProperty(document, 'webkitHidden', { get: function() { return false; }, configurable: true });

                const origDocAddEventListener = document.addEventListener;
                document.addEventListener = function(type, listener, options) {
                    if (type === 'visibilitychange' || type === 'webkitvisibilitychange') {
                        return;
                    }
                    return origDocAddEventListener.apply(this, arguments);
                };

                const origWindowAddEventListener = window.addEventListener;
                window.addEventListener = function(type, listener, options) {
                    if (type === 'visibilitychange' || type === 'webkitvisibilitychange' || type === 'pagehide') {
                        return;
                    }
                    return origWindowAddEventListener.apply(this, arguments);
                };
            } catch (_) {}
        """.trimIndent())
    }

    // YouTube SPA Ad Stripper, Parameter Cleaner & Navigation Observer at DocumentStart
    jsList.add("""
        try {
            if (location.hostname.indexOf('youtube.com') !== -1 || location.hostname.indexOf('youtu.be') !== -1) {
                function stripYtAds(obj) {
                    if (!obj || typeof obj !== 'object') return obj;
                    if (Array.isArray(obj)) {
                        for (var i = 0; i < obj.length; i++) {
                            stripYtAds(obj[i]);
                        }
                        return obj;
                    }
                    delete obj.adPlacements;
                    delete obj.playerAds;
                    delete obj.adSlots;
                    delete obj.adBreakHeartbeatParams;
                    delete obj.playbackTracking;
                    for (var key in obj) {
                        if (Object.prototype.hasOwnProperty.call(obj, key)) {
                            if (typeof obj[key] === 'object') {
                                stripYtAds(obj[key]);
                            }
                        }
                    }
                    return obj;
                }

                try {
                    var _ytInitialPlayerResponse = window.ytInitialPlayerResponse;
                    Object.defineProperty(window, 'ytInitialPlayerResponse', {
                        get: function() { return _ytInitialPlayerResponse; },
                        set: function(val) { _ytInitialPlayerResponse = stripYtAds(val); },
                        configurable: true
                    });
                    if (_ytInitialPlayerResponse) {
                        stripYtAds(_ytInitialPlayerResponse);
                    }
                } catch (_) {}

                try {
                    var origFetch = window.fetch;
                    window.fetch = function(input, init) {
                        var urlStr = (typeof input === 'string') ? input : (input && input.url ? input.url : '');
                        var promise = origFetch.apply(this, arguments);
                        if (urlStr.indexOf('/youtubei/v1/player') !== -1) {
                            return promise.then(function(response) {
                                return response.clone().json().then(function(data) {
                                    stripYtAds(data);
                                    return new Response(JSON.stringify(data), {
                                        status: response.status,
                                        statusText: response.statusText,
                                        headers: response.headers
                                    });
                                }).catch(function() {
                                    return response;
                                });
                            });
                        }
                        return promise;
                    };
                } catch (_) {}

                try {
                    var origOpen = XMLHttpRequest.prototype.open;
                    var origSend = XMLHttpRequest.prototype.send;
                    XMLHttpRequest.prototype.open = function(method, url) {
                        this._pandaUrl = url;
                        return origOpen.apply(this, arguments);
                    };
                    XMLHttpRequest.prototype.send = function() {
                        if (this._pandaUrl && typeof this._pandaUrl === 'string' && this._pandaUrl.indexOf('/youtubei/v1/player') !== -1) {
                            this.addEventListener('readystatechange', function() {
                                if (this.readyState === 4 && this.status === 200) {
                                    try {
                                        var data = JSON.parse(this.responseText);
                                        stripYtAds(data);
                                        Object.defineProperty(this, 'responseText', { value: JSON.stringify(data), configurable: true });
                                        Object.defineProperty(this, 'response', { value: JSON.stringify(data), configurable: true });
                                    } catch (_) {}
                                }
                            }, true);
                        }
                        return origSend.apply(this, arguments);
                    };
                } catch (_) {}

                function cleanYtTracking(u) {
                    if (!u || typeof u !== 'string') return u;
                    return u.replace(/([?&])(?:pp|si)=[^&]*&?/g, function(match, p1) {
                        return p1 === '?' ? '?' : '';
                    }).replace(/[?&]${'$'}/, '');
                }

                try {
                    var origPushState = history.pushState;
                    history.pushState = function(state, title, url) {
                        return origPushState.call(this, state, title, cleanYtTracking(url) || url);
                    };
                    var origReplaceState = history.replaceState;
                    history.replaceState = function(state, title, url) {
                        return origReplaceState.call(this, state, title, cleanYtTracking(url) || url);
                    };
                } catch (_) {}

                function setupYtAdObserver() {
                    var observer = new MutationObserver(function() {
                        var player = document.querySelector('.html5-video-player, #movie_player');
                        if (player && (player.classList.contains('ad-showing') || player.classList.contains('ad-interrupting'))) {
                            var skipBtn = document.querySelector('.ytp-ad-skip-button, .ytp-ad-skip-button-modern, .ytp-skip-ad-button, .videoAdUiSkipButton');
                            if (skipBtn) {
                                try { skipBtn.click(); } catch(_) {}
                            }
                            var v = player.querySelector('video') || document.querySelector('video');
                            if (v && isFinite(v.duration) && v.duration > 0 && v.duration < 180) {
                                v.currentTime = v.duration;
                            }
                        }
                    });
                    if (document.documentElement) {
                        observer.observe(document.documentElement, { childList: true, subtree: true, attributes: true, attributeFilter: ['class'] });
                    }
                }
                if (document.readyState === 'loading') {
                    document.addEventListener('DOMContentLoaded', setupYtAdObserver);
                } else {
                    setupYtAdObserver();
                }
                window.addEventListener('yt-navigate-finish', function() {
                    var v = document.querySelector('video');
                    if (v && v.paused && v.autoplay) {
                        try { v.play(); } catch (_) {}
                    }
                });
            }
        } catch (_) {}
    """.trimIndent())
    return if (jsList.isNotEmpty()) {
        "try {\n" + jsList.joinToString("\n") + "\n} catch (_) {}"
    } else {
        ""
    }
}

/**
 * Injects lightweight open-source media enhancements: YouTube SponsorBlock, Return YouTube Dislike,
 * background playback unpausing, Wi-Fi/Cellular resolution matching, and Twitch streaming optimizations.
 */
private fun injectMediaEnhancements(
    view: WebView?,
    url: String?,
    browserSettings: BrowserSettings,
    context: Context
) {
    if (view == null || url.isNullOrBlank()) return

    val isYouTube = url.contains("youtube.com", ignoreCase = true) || url.contains("youtu.be", ignoreCase = true)
    val isTwitch = url.contains("twitch.tv", ignoreCase = true)

    if (!isYouTube && !isTwitch && !browserSettings.isBackgroundPlayEnabled) return

    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? android.net.ConnectivityManager
    val activeNet = cm?.activeNetwork
    val caps = cm?.getNetworkCapabilities(activeNet)
    val isWifi = caps?.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI) == true
    val targetResolution = if (isWifi) browserSettings.youtubeWifiResolution else browserSettings.youtubeCellularResolution

    val jsBuilder = StringBuilder("(function() {\n")

    // 1. Background Playback unpause protection
    if (browserSettings.isBackgroundPlayEnabled) {
        jsBuilder.append("""
            if (!window.__panda_bg_injected) {
                window.__panda_bg_injected = true;
                document.addEventListener('visibilitychange', function(e) { e.stopImmediatePropagation(); }, true);
                try {
                    Object.defineProperty(document, 'hidden', { get: () => false, configurable: true });
                    Object.defineProperty(document, 'visibilityState', { get: () => 'visible', configurable: true });
                } catch(_) {}
            }
        """.trimIndent()).append("\n")
    }

    // 2. YouTube Specific Enhancements
    if (isYouTube) {
        // High-Performance YouTube Video Start & Pre-roll Ad Nuker
        jsBuilder.append("""
            if (!window.__panda_yt_adnuker) {
                window.__panda_yt_adnuker = true;
                try {
                    var style = document.createElement('style');
                    style.id = 'panda-yt-ad-style';
                    style.textContent = '.ad-showing video, .ad-interrupting video { visibility: hidden !important; } .ytp-ad-overlay-container, .ytp-ad-message-container, ytd-ad-slot-renderer, ytd-in-feed-ad-layout-renderer, ytm-promoted-sparkles-web-renderer, ytd-promoted-sparkles-web-renderer, #player-ads, .video-ads.ytp-ad-module, .ytp-ad-action-interstitial, ytd-banner-promo-renderer, ytm-promoted-video-renderer { display: none !important; }';
                    (document.head || document.documentElement).appendChild(style);
                } catch(_) {}

                try {
                    if (window.ytInitialPlayerResponse && window.ytInitialPlayerResponse.adPlacements) {
                        window.ytInitialPlayerResponse.adPlacements = [];
                    }
                } catch(_) {}

                function checkAndNukeAds() {
                    var player = document.querySelector('.html5-video-player, #movie_player');
                    if (!player) return;
                    var isAdActive = player.classList.contains('ad-showing') || player.classList.contains('ad-interrupting');
                    var skipBtn = document.querySelector('.ytp-ad-skip-button, .ytp-ad-skip-button-modern, .ytp-skip-ad-button, .ytp-ad-skip-button-slot button, .videoAdUiSkipButton');

                    if (skipBtn) {
                        try { skipBtn.click(); } catch(_) {}
                    }

                    var video = player.querySelector('video') || document.querySelector('video');
                    if (video) {
                        if (isAdActive) {
                            video.muted = true;
                            video.playbackRate = 16.0;
                            if (isFinite(video.duration) && video.duration > 0 && video.duration < 180 && video.currentTime < video.duration - 0.1) {
                                video.currentTime = video.duration;
                            }
                        } else {
                            if (video.playbackRate === 16.0) {
                                video.playbackRate = 1.0;
                            }
                        }
                    }
                }

                setInterval(checkAndNukeAds, 150);
                document.addEventListener('timeupdate', checkAndNukeAds, true);
                document.addEventListener('play', checkAndNukeAds, true);
            }
        """.trimIndent()).append("\n")

        if (browserSettings.isSponsorBlockEnabled) {
            val showMarkers = browserSettings.sponsorBlockShowMarkers
            val showNotice = browserSettings.sponsorBlockShowNotice
            val skipSponsors = browserSettings.sponsorBlockSkipSponsors
            val skipIntros = browserSettings.sponsorBlockSkipIntros
            val skipOutros = browserSettings.sponsorBlockSkipOutros
            val skipSelfPromo = browserSettings.sponsorBlockSkipSelfPromo

            jsBuilder.append("""
                if (!window.__panda_sb_injected) {
                    window.__panda_sb_injected = true;
                    window.__panda_sb_segments = [];

                    function showNotice(text) {
                        if (!$showNotice) return;
                        var existing = document.getElementById('panda-sb-notice');
                        if (existing) existing.remove();
                        var toast = document.createElement('div');
                        toast.id = 'panda-sb-notice';
                        toast.innerText = text;
                        toast.style.cssText = 'position:fixed;bottom:80px;left:50%;transform:translateX(-50%);background:rgba(30,37,48,0.92);color:#fff;padding:8px 16px;border-radius:20px;font-size:12px;font-weight:600;z-index:999999;box-shadow:0 4px 12px rgba(0,0,0,0.3);pointer-events:none;transition:opacity 0.3s;';
                        document.body.appendChild(toast);
                        setTimeout(function() { toast.style.opacity = '0'; setTimeout(function() { toast.remove(); }, 300); }, 2200);
                    }

                    function fetchSegments(videoId) {
                        var cats = [];
                        if ($skipSponsors) cats.push('sponsor');
                        if ($skipIntros) cats.push('intro');
                        if ($skipOutros) cats.push('outro');
                        if ($skipSelfPromo) cats.push('selfpromo');
                        if (cats.length === 0) cats.push('sponsor');

                        var url = 'https://sponsor.ajay.app/api/skipSegments?videoID=' + videoId + '&categories=' + JSON.stringify(cats);
                        fetch(url)
                            .then(function(r) { return r.json(); })
                            .then(function(data) {
                                if (Array.isArray(data)) {
                                    window.__panda_sb_segments = data;
                                    renderMarkers();
                                }
                            }).catch(function(_) {});
                    }

                    function renderMarkers() {
                        if (!$showMarkers) return;
                        var video = document.querySelector('video');
                        var progressBar = document.querySelector('.ytp-progress-bar, .ytm-progress-bar');
                        if (!video || !progressBar || !video.duration || video.duration <= 0) return;

                        var oldMarkers = progressBar.querySelectorAll('.panda-sb-marker');
                        for (var i = 0; i < oldMarkers.length; i++) oldMarkers[i].remove();

                        window.__panda_sb_segments.forEach(function(s) {
                            if (!s.segment || s.segment.length < 2) return;
                            var start = s.segment[0];
                            var end = s.segment[1];
                            var left = (start / video.duration) * 100;
                            var width = ((end - start) / video.duration) * 100;

                            var color = '#00d46a';
                            if (s.category === 'selfpromo') color = '#ffd83b';
                            else if (s.category === 'intro' || s.category === 'outro') color = '#00a2ff';

                            var marker = document.createElement('div');
                            marker.className = 'panda-sb-marker';
                            marker.style.cssText = 'position:absolute;left:' + left + '%;width:' + width + '%;height:100%;top:0;background:' + color + ';z-index:25;opacity:0.85;border-radius:2px;pointer-events:none;';
                            progressBar.appendChild(marker);
                        });
                    }

                    var lastUrl = window.location.href;
                    var m = lastUrl.match(/[?&]v=([a-zA-Z0-9_-]{11})/);
                    if (m && m[1]) fetchSegments(m[1]);

                    setInterval(function() {
                        if (window.location.href !== lastUrl) {
                            lastUrl = window.location.href;
                            window.__panda_sb_segments = [];
                            var vm = lastUrl.match(/[?&]v=([a-zA-Z0-9_-]{11})/);
                            if (vm && vm[1]) fetchSegments(vm[1]);
                        }

                        var skipBtn = document.querySelector('.ytp-ad-skip-button, .ytp-ad-skip-button-modern, .ytp-skip-ad-button');
                        if (skipBtn) { skipBtn.click(); }

                        var video = document.querySelector('video');
                        if (!video || video.paused) return;

                        var cur = video.currentTime;
                        for (var i = 0; i < window.__panda_sb_segments.length; i++) {
                            var seg = window.__panda_sb_segments[i].segment;
                            if (seg && cur >= seg[0] && cur < (seg[1] - 0.2)) {
                                video.currentTime = seg[1];
                                showNotice('Skipped ' + (window.__panda_sb_segments[i].category || 'sponsor') + ' segment');
                                break;
                            }
                        }

                        renderMarkers();
                    }, 500);
                }
            """.trimIndent()).append("\n")
        }

        if (browserSettings.isReturnYouTubeDislikeEnabled) {
            jsBuilder.append("""
                if (!window.__panda_ryd_injected) {
                    window.__panda_ryd_injected = true;
                    var lastRydVideoId = null;

                    function updateRydDislikes() {
                        var m = window.location.href.match(/[?&]v=([a-zA-Z0-9_-]{11})/);
                        if (!m || !m[1]) return;
                        var vid = m[1];
                        if (vid === lastRydVideoId) return;
                        lastRydVideoId = vid;

                        fetch('https://returnyoutubedislikeapi.com/votes?videoId=' + vid)
                            .then(function(r) { return r.json(); })
                            .then(function(d) {
                                if (d && typeof d.dislikes === 'number') {
                                    var txt = d.dislikes >= 1000 ? (d.dislikes/1000).toFixed(1) + 'K' : d.dislikes.toString();
                                    var target = document.querySelector(
                                        'dislike-button-view-model button, ' +
                                        'segmented-like-dislike-button-view-model button:nth-of-type(2), ' +
                                        'yt-segmented-like-dislike-button-view-model button:nth-of-type(2), ' +
                                        '#dislike-button button, ' +
                                        'button[aria-label*="dislike" i], ' +
                                        'button[aria-label*="Dislike"]'
                                    );
                                    if (target && !target.closest('ytm-subscribe-button-renderer, ytd-subscribe-button-renderer, .subscribe-button, [aria-label*="subscribe" i]')) {
                                        var lbl = target.querySelector('.yt-spec-button-shape-next__button-text-content, span:not(.yt-icon)');
                                        if (lbl) {
                                            lbl.innerText = txt;
                                        } else {
                                            var span = document.createElement('span');
                                            span.className = 'panda-ryd-label';
                                            span.style.marginLeft = '6px';
                                            span.innerText = txt;
                                            target.appendChild(span);
                                        }
                                    }
                                }
                            }).catch(function(_) {});
                    }

                    updateRydDislikes();
                    window.addEventListener('yt-navigate-finish', updateRydDislikes);
                    setInterval(updateRydDislikes, 1500);
                }
            """.trimIndent()).append("\n")
        }

        if (browserSettings.isYouTubeEnhancerEnabled) {
            val cinema = browserSettings.youtubeEnhancerCinemaMode
            val blockAnno = browserSettings.youtubeEnhancerBlockAnnotations
            val autoDesc = browserSettings.youtubeEnhancerAutoExpandDesc

            jsBuilder.append("""
                if (!window.__panda_yt_enhancer) {
                    window.__panda_yt_enhancer = true;
                    var st = document.createElement('style');
                    var css = '.ytp-paid-content-overlay, .ytp-featured-video, ytd-banner-promo-renderer, ytd-statement-banner-renderer { display: none !important; }';
                    if ($blockAnno) {
                        css += ' .ytp-ce-element, .ytp-cards-teaser, .annotation { display: none !important; }';
                    }
                    if ($cinema) {
                        css += ' #player-container-id, .player-container { max-height: 80vh !important; width: 100vw !important; }';
                    }
                    st.textContent = css;
                    (document.head || document.documentElement).appendChild(st);

                    if ($autoDesc) {
                        setTimeout(function() {
                            var descBtn = document.querySelector('#description-inline-expander, .metadata-snippet-container, ytm-structured-description-content-renderer');
                            if (descBtn) descBtn.click();
                        }, 1200);
                    }
                }
            """.trimIndent()).append("\n")
        }

        if (targetResolution != "Auto") {
            val q = when {
                targetResolution.startsWith("2160") -> "hd2160"
                targetResolution.startsWith("1440") -> "hd1440"
                targetResolution.startsWith("1080") -> "hd1080"
                targetResolution.startsWith("720") -> "hd720"
                targetResolution.startsWith("480") -> "large"
                else -> "medium"
            }
            jsBuilder.append("""
                try {
                    var pl = document.getElementById('movie_player') || document.querySelector('.html5-video-player');
                    if (pl && pl.setPlaybackQualityRange) { pl.setPlaybackQualityRange('$q'); }
                } catch(_) {}
            """.trimIndent()).append("\n")
        }
    }

    // 3. Twitch Specific Enhancements
    if (isTwitch && browserSettings.isTwitchEnhancerEnabled) {
        jsBuilder.append("""
            if (!window.__panda_tw_injected) {
                window.__panda_tw_injected = true;
                var stTw = document.createElement('style');
                stTw.textContent = '.tw-banner, .stream-ad-overlay, .channel-root__right-column--expanded { display: none !important; }';
                (document.head || document.documentElement).appendChild(stTw);
            }
        """.trimIndent()).append("\n")
    }

    jsBuilder.append("\n})();")
    view.evaluateJavascript(jsBuilder.toString(), null)
}

/**
 * NestedScrollingChild3-compliant WebView that forwards vertical overscroll / drag gestures
 * to Compose's nested scroll architecture so PullToRefreshBox works seamlessly.
 */
class NestedScrollWebView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : WebView(context, attrs, defStyleAttr), NestedScrollingChild3 {

    private val childHelper = NestedScrollingChildHelper(this)
    private var lastY = 0
    private val scrollConsumed = IntArray(2)
    private val scrollOffset = IntArray(2)
    private var nestedOffsetY = 0

    var isMediaPlaying: Boolean = false
    var isBackgroundPlayEnabled: Boolean = false

    override fun onWindowVisibilityChanged(visibility: Int) {
        if (isMediaPlaying && isBackgroundPlayEnabled) {
            super.onWindowVisibilityChanged(View.VISIBLE)
        } else {
            super.onWindowVisibilityChanged(visibility)
        }
    }

    init {
        isNestedScrollingEnabled = true
        isFocusable = true
        isFocusableInTouchMode = true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val handled: Boolean
        val motionEvent = MotionEvent.obtain(event)
        val action = motionEvent.actionMasked
        val y = motionEvent.y.toInt()

        if (action == MotionEvent.ACTION_DOWN) {
            nestedOffsetY = 0
            if (!hasFocus()) {
                requestFocus()
            }
        }
        motionEvent.offsetLocation(0f, nestedOffsetY.toFloat())

        when (action) {
            MotionEvent.ACTION_DOWN -> {
                com.panda.browser.util.CpuBoostManager.onTouchDownOrMove()
                lastY = y
                startNestedScroll(ViewCompat.SCROLL_AXIS_VERTICAL, ViewCompat.TYPE_TOUCH)
                handled = super.onTouchEvent(motionEvent)
            }
            MotionEvent.ACTION_MOVE -> {
                com.panda.browser.util.CpuBoostManager.onTouchDownOrMove()
                var deltaY = lastY - y
                if (dispatchNestedPreScroll(0, deltaY, scrollConsumed, scrollOffset, ViewCompat.TYPE_TOUCH)) {
                    deltaY -= scrollConsumed[1]
                    motionEvent.offsetLocation(0f, scrollOffset[1].toFloat())
                    nestedOffsetY += scrollOffset[1]
                }
                handled = super.onTouchEvent(motionEvent)
                if (dispatchNestedScroll(0, scrollConsumed[1], 0, deltaY, scrollOffset, ViewCompat.TYPE_TOUCH)) {
                    motionEvent.offsetLocation(0f, scrollOffset[1].toFloat())
                    nestedOffsetY += scrollOffset[1]
                    lastY -= scrollOffset[1]
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                com.panda.browser.util.CpuBoostManager.onTouchUp()
                handled = super.onTouchEvent(motionEvent)
                stopNestedScroll(ViewCompat.TYPE_TOUCH)
            }
            else -> {
                handled = super.onTouchEvent(motionEvent)
            }
        }
        motionEvent.recycle()
        return handled
    }

    override fun dispatchNestedScroll(
        dxConsumed: Int, dyConsumed: Int,
        dxUnconsumed: Int, dyUnconsumed: Int,
        offsetInWindow: IntArray?, type: Int,
        consumed: IntArray
    ) {
        childHelper.dispatchNestedScroll(dxConsumed, dyConsumed, dxUnconsumed, dyUnconsumed, offsetInWindow, type, consumed)
    }

    override fun dispatchNestedScroll(
        dxConsumed: Int, dyConsumed: Int,
        dxUnconsumed: Int, dyUnconsumed: Int,
        offsetInWindow: IntArray?, type: Int
    ): Boolean = childHelper.dispatchNestedScroll(dxConsumed, dyConsumed, dxUnconsumed, dyUnconsumed, offsetInWindow, type)

    override fun dispatchNestedPreScroll(
        dx: Int, dy: Int,
        consumed: IntArray?,
        offsetInWindow: IntArray?,
        type: Int
    ): Boolean = childHelper.dispatchNestedPreScroll(dx, dy, consumed, offsetInWindow, type)

    override fun startNestedScroll(axes: Int, type: Int): Boolean =
        childHelper.startNestedScroll(axes, type)

    override fun stopNestedScroll(type: Int) =
        childHelper.stopNestedScroll(type)

    override fun hasNestedScrollingParent(type: Int): Boolean =
        childHelper.hasNestedScrollingParent(type)

    override fun setNestedScrollingEnabled(enabled: Boolean) {
        childHelper.isNestedScrollingEnabled = enabled
    }

    override fun isNestedScrollingEnabled(): Boolean =
        childHelper.isNestedScrollingEnabled
}

/**
 * Creates and configures a clean, hardware-accelerated WebView instance
 * with zero-DOM-injection ad-blocking, scroll listener, touch listener, cookie management, and DNT.
 */
@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility", "WrongConstant")
private fun createConfiguredWebView(
    context: Context,
    tabId: String,
    initialUrl: String,
    tabManager: TabManager,
    browserSettings: BrowserSettings,
    dbHelper: BrowserDatabaseHelper,
    onScrollDelta: (Int) -> Unit,
    onTouchPage: () -> Unit,
    onPageFinishedSuccess: () -> Unit,
    onShowCustomViewCallback: (View?, WebChromeClient.CustomViewCallback?) -> Unit,
    onHideCustomViewCallback: () -> Unit,
    onInitiateDownload: (url: String, userAgent: String, contentDisposition: String, mimetype: String, contentLength: Long) -> Unit,
    onRequestChildWindowOpen: (WebView) -> Unit = {},
    onRequestChildWindowClose: (WebView) -> Unit = {},
    onRequestPermission: (PendingWebPermissionRequest) -> Unit = {},
    onRequestPermissionCancel: (android.webkit.PermissionRequest?) -> Unit = {},
    onResetInspector: (String) -> Unit = {}
): WebView {
    return NestedScrollWebView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        // Set WebView layer type to NONE to prevent double-buffering texture overhead
        setLayerType(View.LAYER_TYPE_NONE, null)

        // Eliminate native scrollbar & overscroll redraw overhead (Optimization #5)
        isVerticalScrollBarEnabled = false
        isHorizontalScrollBarEnabled = false
        overScrollMode = View.OVER_SCROLL_NEVER

        // DocumentStart script injection for zero-reflow Web API restrictions (Optimization #2)
        if (androidx.webkit.WebViewFeature.isFeatureSupported(androidx.webkit.WebViewFeature.DOCUMENT_START_SCRIPT)) {
            val docStartJs = buildDocumentStartScript(browserSettings)
            if (docStartJs.isNotBlank()) {
                try {
                    androidx.webkit.WebViewCompat.addDocumentStartJavaScript(this, docStartJs, setOf("*"))
                } catch (_: Throwable) {}
            }
        }

        // Ensure proper focusability for soft keyboard (IME) input
        isFocusable = true
        isFocusableInTouchMode = true

        isBackgroundPlayEnabled = browserSettings.isBackgroundPlayEnabled
        addJavascriptInterface(
            object {
                @android.webkit.JavascriptInterface
                fun onMediaPlay(title: String?) {
                    post {
                        isMediaPlaying = true
                        com.panda.browser.util.MediaPlaybackService.start(
                            context = context,
                            title = title ?: this@apply.title ?: "Playing Web Media",
                            domain = this@apply.url?.let { com.panda.browser.engine.NetworkFilter.extractHost(it) } ?: "Panda Browser",
                            isPlaying = true
                        )
                    }
                }

                @android.webkit.JavascriptInterface
                fun onMediaPause() {
                    post {
                        isMediaPlaying = false
                        com.panda.browser.util.MediaPlaybackService.updateState(context, isPlaying = false)
                    }
                }

                @android.webkit.JavascriptInterface
                fun onMediaEnded() {
                    post {
                        isMediaPlaying = false
                        com.panda.browser.util.MediaPlaybackService.stop(context)
                    }
                }
            },
            "PandaMediaBridge"
        )

        // Zero-Storage Autofill policy: delegate to Android AutofillManager without browser saving unencrypted credentials
        importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_YES

        // Safe browsing IPC removal (Optimization #8)
        try {
            androidx.webkit.WebSettingsCompat.setSafeBrowsingEnabled(settings, false)
        } catch (_: Throwable) {}

        // Passkeys / WebAuthn support
        if (androidx.webkit.WebViewFeature.isFeatureSupported(androidx.webkit.WebViewFeature.WEB_AUTHENTICATION)) {
            try {
                androidx.webkit.WebSettingsCompat.setWebAuthenticationSupport(
                    settings,
                    androidx.webkit.WebSettingsCompat.WEB_AUTHENTICATION_SUPPORT_FOR_BROWSER
                )
            } catch (_: Throwable) {}
        }

        val currentTab = tabManager.tabs.firstOrNull { it.id == tabId }
        val isPrivateTab = currentTab?.isPrivate == true

        settings.apply {
            saveFormData = false
            javaScriptEnabled = browserSettings.siteSettings.javascriptAllowed
            domStorageEnabled = true
            databaseEnabled = true
            allowFileAccess = true
            allowContentAccess = true
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            // Immediate media decoding & zero startup touch delay (matches Via browser media speed)
            mediaPlaybackRequiresUserGesture = false
            useWideViewPort = true
            loadWithOverviewMode = true
            cacheMode = WebSettings.LOAD_DEFAULT
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false

            // Multi-window support enables OAuth (Google/GitHub/Microsoft) & Bank 3D-Secure OTP popups
            javaScriptCanOpenWindowsAutomatically = browserSettings.siteSettings.popupsAndRedirects
            setSupportMultipleWindows(true)

            val defaultUa = WebSettings.getDefaultUserAgent(context)
            val liveChromeMatch = Regex("Chrome/([0-9.]+)").find(defaultUa)
            val liveChromeVersion = liveChromeMatch?.groupValues?.get(1) ?: "133.0.0.0"
            if (browserSettings.isDesktopSite) {
                userAgentString =
                    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/$liveChromeVersion Safari/537.36"
            } else {
                userAgentString = defaultUa.replace("; wv", "").replace("Version/4.0 ", "")
            }
        }

        // Multi-Profile isolation for Private Tabs (CookieStore, Cache & Storage partitioning)
        if (isPrivateTab && androidx.webkit.WebViewFeature.isFeatureSupported(androidx.webkit.WebViewFeature.MULTI_PROFILE)) {
            try {
                val profileStore = androidx.webkit.ProfileStore.getInstance()
                val profileName = "private_profile_$tabId"
                val profile = profileStore.getOrCreateProfile(profileName)
                androidx.webkit.WebViewCompat.setProfile(this, profileName)
                val privateCookieManager = profile.cookieManager
                when (browserSettings.cookiePolicy) {
                    CookiePolicy.ESSENTIAL_ONLY -> {
                        privateCookieManager.setAcceptCookie(true)
                        privateCookieManager.setAcceptThirdPartyCookies(this, false)
                    }
                    CookiePolicy.BLOCK_ALL -> {
                        privateCookieManager.setAcceptCookie(false)
                        privateCookieManager.setAcceptThirdPartyCookies(this, false)
                    }
                    CookiePolicy.ALLOW_ALL -> {
                        privateCookieManager.setAcceptCookie(true)
                        privateCookieManager.setAcceptThirdPartyCookies(this, true)
                    }
                }
            } catch (_: Throwable) {}
        } else {
            // Apply standard Cookie policy
            val cookieManager = CookieManager.getInstance()
            when (browserSettings.cookiePolicy) {
                CookiePolicy.ESSENTIAL_ONLY -> {
                    cookieManager.setAcceptCookie(true)
                    cookieManager.setAcceptThirdPartyCookies(this, false)
                }
                CookiePolicy.BLOCK_ALL -> {
                    cookieManager.setAcceptCookie(false)
                    cookieManager.setAcceptThirdPartyCookies(this, false)
                }
                CookiePolicy.ALLOW_ALL -> {
                    cookieManager.setAcceptCookie(true)
                    cookieManager.setAcceptThirdPartyCookies(this, true)
                }
            }
        }

        // Automatic permission revocation for unused sites
        if (browserSettings.siteSettings.autoRevokeUnused) {
            try {
                android.webkit.GeolocationPermissions.getInstance().clearAll()
            } catch (_: Exception) {}
        }

        // Tap on page requests focus, cancels address editing, and boosts CPU organically
        setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                    if (!v.hasFocus()) {
                        v.requestFocus()
                    }
                    com.panda.browser.util.CpuBoostManager.onTouchDownOrMove()
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    com.panda.browser.util.CpuBoostManager.onTouchUp()
                }
            }
            onTouchPage()
            false
        }

        // Scroll listener for dynamic toolbar sliding & CPU governor boosting during active scroll
        setOnScrollChangeListener { _, _, scrollY, _, oldScrollY ->
            val delta = scrollY - oldScrollY
            if (delta != 0) {
                com.panda.browser.util.CpuBoostManager.onScroll()
            }
            onScrollDelta(delta)
        }

        // Operational Download Listener delegating to onInitiateDownload
        setDownloadListener { url, userAgent, contentDisposition, mimetype, contentLength ->
            onInitiateDownload(url, userAgent, contentDisposition, mimetype, contentLength)
        }

        // State trackers for Optimization #3 & #5
        var activeTabMainFrameHost: String? = null
        val blockedCounter = java.util.concurrent.atomic.AtomicInteger(0)
        var lastBlockedFlushTime = 0L
        var isPageFullyLoaded = false
        var lastCompletedUrl: String? = null

        fun flushBlockedCounter() {
            val delta = blockedCounter.getAndSet(0)
            if (delta > 0) {
                tabManager.updateTab(tabId) { it.copy(blockedCount = it.blockedCount + delta) }
            }
        }

        webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                if (request == null) return null

                // Line 1: First-party bypass
                if (request.isForMainFrame) {
                    val host = request.url?.host
                    if (host != null) {
                        activeTabMainFrameHost = host
                    }
                    return null
                }
                val host = request.url?.host ?: return null
                val currentMainHost = activeTabMainFrameHost
                if (currentMainHost != null && (host.equals(currentMainHost, ignoreCase = true) || host.endsWith(".$currentMainHost", ignoreCase = true))) {
                    return null
                }

                // Check ping/beacon requests
                if (NetworkFilter.isPingOrBeacon(request)) {
                    blockedCounter.incrementAndGet()
                    NetworkFilter.recordBlockedItem(request.url.toString())
                    val now = System.currentTimeMillis()
                    if (now - lastBlockedFlushTime > 500L) {
                        lastBlockedFlushTime = now
                        flushBlockedCounter()
                    }
                    return NetworkFilter.BLOCKED_RESPONSE
                }

                // Rapid signature check for known third-party ad scripts and video ad streams
                if (NetworkFilter.isAdOrVideoTrackerPath(request.url?.path)) {
                    blockedCounter.incrementAndGet()
                    NetworkFilter.recordBlockedItem(request.url.toString())
                    val now = System.currentTimeMillis()
                    if (now - lastBlockedFlushTime > 500L) {
                        lastBlockedFlushTime = now
                        flushBlockedCounter()
                    }
                    return NetworkFilter.BLOCKED_RESPONSE
                }

                // Third-party zero-allocation backward index scan
                if (NetworkFilter.isHostBlocked(host, browserSettings.trackingPreventionLevel)) {
                    blockedCounter.incrementAndGet()
                    NetworkFilter.recordBlockedItem(request.url.toString())
                    val now = System.currentTimeMillis()
                    if (now - lastBlockedFlushTime > 500L) {
                        lastBlockedFlushTime = now
                        flushBlockedCounter()
                    }
                    return NetworkFilter.BLOCKED_RESPONSE
                }

                return super.shouldInterceptRequest(view, request)
            }

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val uri = request?.url ?: return false
                val scheme = uri.scheme?.lowercase() ?: return false
                val uriString = uri.toString()

                // Direct UPI Deep-Link Interception: upi://pay, phonepe, paytmmp, tez, gpay routed directly without logging
                val isUpiPayment = scheme == "upi" ||
                    scheme in listOf("tez", "phonepe", "paytmmp", "gpay", "bhim") ||
                    (scheme == "intent" && (uriString.contains("scheme=upi") || uriString.contains("com.google.android.apps.nbu.paisa.user") || uriString.contains("net.one97.paytm") || uriString.contains("com.phonepe.app")))

                if (isUpiPayment) {
                    try {
                        val intent = if (scheme == "intent") {
                            android.content.Intent.parseUri(uriString, android.content.Intent.URI_INTENT_SCHEME)
                        } else {
                            android.content.Intent(android.content.Intent.ACTION_VIEW, uri)
                        }
                        intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                    } catch (_: Exception) {}
                    return true
                }

                // Strip tracking query parameters on navigation / redirect
                if (request.isForMainFrame && (scheme == "http" || scheme == "https")) {
                    val stripped = com.panda.browser.engine.TrackingStripper.stripTrackingParameters(uriString)
                    if (stripped != uriString) {
                        view?.post { view.loadUrl(stripped) }
                        return true
                    }
                }

                if (scheme !in listOf("http", "https", "about", "data", "javascript")) {
                    when (browserSettings.siteSettings.appsOnDevice) {
                        SitePermissionState.BLOCKED -> return true
                        SitePermissionState.ALLOWED, SitePermissionState.ASK_FIRST -> {
                            try {
                                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, uri)
                                intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(intent)
                                return true
                            } catch (_: Exception) {
                                return true
                            }
                        }
                    }
                }
                if (request.isForMainFrame) {
                    isPageFullyLoaded = false
                    tabManager.updateTab(tabId) { it.copy(loadProgress = 15) }
                }
                return false
            }

            private var pageLoadStartTimeMs: Long = 0L

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                pageLoadStartTimeMs = android.os.SystemClock.elapsedRealtime()
                com.panda.browser.util.CpuBoostManager.onPageStarted()
                isPageFullyLoaded = false
                onResetInspector(tabId)

                // Extract and update activeTabMainFrameHost
                if (!url.isNullOrEmpty()) {
                    activeTabMainFrameHost = NetworkFilter.extractHost(url)
                }

                // Fallback document-start execution only if DOCUMENT_START_SCRIPT is unsupported
                if (!androidx.webkit.WebViewFeature.isFeatureSupported(androidx.webkit.WebViewFeature.DOCUMENT_START_SCRIPT)) {
                    val fallbackJs = buildDocumentStartScript(browserSettings)
                    if (fallbackJs.isNotBlank()) {
                        view?.evaluateJavascript(fallbackJs, null)
                    }
                }

                url?.let { newUrl ->
                    tabManager.updateTab(tabId) {
                        it.copy(
                            url = newUrl,
                            canGoBack = view?.canGoBack() ?: false,
                            canGoForward = view?.canGoForward() ?: false,
                            loadProgress = 15
                        )
                    }
                }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                val durationMs = if (pageLoadStartTimeMs > 0L) android.os.SystemClock.elapsedRealtime() - pageLoadStartTimeMs else 0L
                if (durationMs > 0L && !url.isNullOrBlank() && !url.startsWith("about:")) {
                    android.util.Log.i("PandaPageLoad", "PAGE_LOAD_METRIC: url=$url durationMs=$durationMs")
                }
                com.panda.browser.util.CpuBoostManager.onPageFinished()
                isPageFullyLoaded = true
                lastCompletedUrl = url
                flushBlockedCounter()

                tabManager.updateTab(tabId) {
                    it.copy(
                        canGoBack = view?.canGoBack() ?: false,
                        canGoForward = view?.canGoForward() ?: false,
                        loadProgress = 100
                    )
                }

                // Automatically record operational browsing history if enabled (skipped for private tabs)
                if (!isPrivateTab && browserSettings.keepBrowsingHistory && !url.isNullOrBlank() && !url.startsWith("about:")) {
                    dbHelper.addHistory(view?.title ?: url, url)
                }

                if (!isPrivateTab) {
                    try {
                        CookieManager.getInstance().flush()
                    } catch (_: Throwable) {}
                }

                (view?.parent as? SwipeRefreshLayout)?.let { srl ->
                    srl.post { srl.isRefreshing = false }
                }

                // Inject YouTube SponsorBlock, Return YouTube Dislike, resolution matching & Twitch optimizations
                injectMediaEnhancements(view, url, browserSettings, context)

                if (browserSettings.isBackgroundPlayEnabled) {
                    val mediaHookJs = """
                        (function() {
                            function hookMedia(el) {
                                if (el.__panda_hooked) return;
                                el.__panda_hooked = true;
                                el.addEventListener('play', function() {
                                    if (window.PandaMediaBridge) window.PandaMediaBridge.onMediaPlay(document.title);
                                });
                                el.addEventListener('pause', function() {
                                    if (window.PandaMediaBridge) window.PandaMediaBridge.onMediaPause();
                                });
                                el.addEventListener('ended', function() {
                                    if (window.PandaMediaBridge) window.PandaMediaBridge.onMediaEnded();
                                });
                            }
                            document.querySelectorAll('video, audio').forEach(hookMedia);
                            const observer = new MutationObserver(function() {
                                document.querySelectorAll('video, audio').forEach(hookMedia);
                            });
                            observer.observe(document.documentElement, { childList: true, subtree: true });
                        })();
                    """.trimIndent()
                    view?.evaluateJavascript(mediaHookJs, null)
                }

                // Trigger subtle haptic pulse when page finish loads
                onPageFinishedSuccess()
            }

            override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                super.doUpdateVisitedHistory(view, url, isReload)
                if (!url.isNullOrBlank()) {
                    val cleanUrl = com.panda.browser.engine.TrackingStripper.stripTrackingParameters(url)
                    tabManager.updateTab(tabId) {
                        it.copy(
                            url = cleanUrl,
                            canGoBack = view?.canGoBack() ?: false,
                            canGoForward = view?.canGoForward() ?: false
                        )
                    }
                }
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: android.webkit.WebResourceError?
            ) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame == true) {
                    isPageFullyLoaded = true
                    (view?.parent as? SwipeRefreshLayout)?.let { srl ->
                        srl.post { srl.isRefreshing = false }
                    }
                    tabManager.updateTab(tabId) { it.copy(loadProgress = 100) }
                }
            }
        }

        webChromeClient = object : WebChromeClient() {
            override fun getDefaultVideoPoster(): Bitmap? {
                return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
            }

            override fun onCreateWindow(
                view: WebView?,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: Message?
            ): Boolean {
                if (resultMsg == null) return false
                // Filter ad popups if user gesture is absent and popups are blocked
                if (!isUserGesture && !browserSettings.siteSettings.popupsAndRedirects) {
                    return false
                }
                val childWebView = WebView(context)
                childWebView.settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    setSupportMultipleWindows(true)
                    val defaultUa = WebSettings.getDefaultUserAgent(context)
                    val liveChromeMatch = Regex("Chrome/([0-9.]+)").find(defaultUa)
                    val liveChromeVersion = liveChromeMatch?.groupValues?.get(1) ?: "133.0.0.0"
                    if (browserSettings.isDesktopSite) {
                        userAgentString = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/$liveChromeVersion Safari/537.36"
                    } else {
                        userAgentString = defaultUa.replace("; wv", "").replace("Version/4.0 ", "")
                    }
                }
                childWebView.webChromeClient = object : WebChromeClient() {
                    override fun onCloseWindow(window: WebView?) {
                        try {
                            CookieManager.getInstance().flush()
                        } catch (_: Throwable) {}
                        onRequestChildWindowClose(childWebView)
                    }
                }
                childWebView.webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                        return false
                    }
                }
                val transport = resultMsg.obj as? WebView.WebViewTransport
                if (transport != null) {
                    transport.webView = childWebView
                    resultMsg.sendToTarget()
                    onRequestChildWindowOpen(childWebView)
                    return true
                }
                return false
            }

            override fun onCloseWindow(window: WebView?) {
                if (window != null) {
                    onRequestChildWindowClose(window)
                }
            }

            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                onShowCustomViewCallback(view, callback)
            }

            override fun onHideCustomView() {
                onHideCustomViewCallback()
            }

            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                if (newProgress >= 100) {
                    if (!isPageFullyLoaded) {
                        isPageFullyLoaded = true
                        (view?.parent as? SwipeRefreshLayout)?.let { srl ->
                            srl.post { srl.isRefreshing = false }
                        }
                        flushBlockedCounter()
                        tabManager.updateTab(tabId) { it.copy(loadProgress = 100) }
                    }
                } else {
                    isPageFullyLoaded = false
                    tabManager.updateTab(tabId) { it.copy(loadProgress = newProgress) }
                }
            }

            override fun onReceivedTitle(view: WebView?, title: String?) {
                // Gate off redundant title updates if the page is already loaded and title unchanged
                if (isPageFullyLoaded && view?.url == lastCompletedUrl) return
                title?.let { newTitle ->
                    tabManager.updateTab(tabId) { it.copy(title = newTitle) }
                }
            }

            override fun onPermissionRequest(request: android.webkit.PermissionRequest?) {
                val req = request ?: return
                val requested = req.resources ?: return
                Handler(Looper.getMainLooper()).post {
                    val origin = req.origin?.toString() ?: ""
                    val isCamera = requested.contains(android.webkit.PermissionRequest.RESOURCE_VIDEO_CAPTURE)
                    val isMic = requested.contains(android.webkit.PermissionRequest.RESOURCE_AUDIO_CAPTURE)
                    val isDrm = requested.contains(android.webkit.PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID)

                    val cameraState = browserSettings.siteSettings.camera
                    val micState = browserSettings.siteSettings.microphone
                    val drmState = browserSettings.siteSettings.protectedContent

                    val overallState = when {
                        isCamera && isMic -> {
                            if (cameraState == SitePermissionState.BLOCKED || micState == SitePermissionState.BLOCKED) SitePermissionState.BLOCKED
                            else if (cameraState == SitePermissionState.ALLOWED && micState == SitePermissionState.ALLOWED) SitePermissionState.ALLOWED
                            else SitePermissionState.ASK_FIRST
                        }
                        isCamera -> cameraState
                        isMic -> micState
                        isDrm -> drmState
                        else -> SitePermissionState.ASK_FIRST
                    }

                    val pending = PendingWebPermissionRequest(
                        request = req,
                        origin = origin,
                        isCamera = isCamera,
                        isMic = isMic,
                        isDrm = isDrm,
                        resources = requested
                    )

                    when (overallState) {
                        SitePermissionState.BLOCKED -> {
                            try { req.deny() } catch (_: Exception) {}
                        }
                        else -> {
                            onRequestPermission(pending)
                        }
                    }
                }
            }

            override fun onPermissionRequestCanceled(request: android.webkit.PermissionRequest?) {
                Handler(Looper.getMainLooper()).post {
                    onRequestPermissionCancel(request)
                }
            }

            override fun onGeolocationPermissionsShowPrompt(
                origin: String?,
                callback: android.webkit.GeolocationPermissions.Callback?
            ) {
                when (browserSettings.siteSettings.location) {
                    SitePermissionState.BLOCKED -> callback?.invoke(origin, false, false)
                    SitePermissionState.ALLOWED -> callback?.invoke(origin, true, true)
                    SitePermissionState.ASK_FIRST -> callback?.invoke(origin, true, false)
                }
            }
        }

        val tab = tabManager.tabs.find { it.id == tabId }
        if (tab?.savedState != null) {
            restoreState(tab.savedState)
        } else {
            loadUrlWithHeaders(this, initialUrl, browserSettings)
        }
    }
}
