package com.panda.browser

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.panda.browser.data.AnimationPreset
import com.panda.browser.data.BrowserSettings
import com.panda.browser.data.DevicePerformanceManager
import com.panda.browser.data.TabManager
import com.panda.browser.ui.theme.BrowserScreen
import android.webkit.WebView
import com.panda.browser.BuildConfig
import com.panda.browser.engine.NetworkFilter
import com.panda.browser.ui.theme.OnboardingPrivacyScreen
import com.panda.browser.ui.theme.PandaBrowserTheme
import com.panda.browser.ui.theme.WelcomeSplashScreen
import com.panda.browser.util.CpuBoostManager

class MainActivity : ComponentActivity() {

    companion object {
        const val EXTRA_OPEN_DOWNLOADS = "com.panda.browser.EXTRA_OPEN_DOWNLOADS"
    }

    private var activeSettings: BrowserSettings? = null
    private var tabManager: TabManager? = null
    private var openDownloadsTrigger by mutableStateOf(0L)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        if (intent?.getBooleanExtra(EXTRA_OPEN_DOWNLOADS, false) == true) {
            openDownloadsTrigger = System.currentTimeMillis()
        }

        // Unlock full V8 JIT & Blink speed: strictly gate DevTools debugging to Debug builds (Optimization #3)
        // If enabled in Release builds, Chromium attaches DevTools agent to V8, penalizing JS & DOM by ~20%.
        if (BuildConfig.DEBUG) {
            WebView.setWebContentsDebuggingEnabled(true)
        } else {
            WebView.setWebContentsDebuggingEnabled(false)
        }

        // Initialize PerformanceHintManager CPU clock boost on the main UI/WebView thread
        CpuBoostManager.initialize(this)

        // Asynchronously load & parse DuckDuckGo Tracker Radar & EasyList on Dispatchers.Default (Optimization #4)
        NetworkFilter.initializeAsync()

        // Cold-Start Download Reconciliation: Auto-heal completed downloads & set interrupted downloads to PAUSED/FAILED
        com.panda.browser.data.BrowserDatabaseHelper.getInstance(this).reconcileDownloads(this)

        // Request notification permission on Android 13+ (API 33+) so download progress notifications show up
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        // Prevent Android from letterboxing or adding black bars around the camera cutout
        window.attributes.layoutInDisplayCutoutMode =
            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS

        setContent {
            val prefs = remember {
                val p = getSharedPreferences("panda_prefs", MODE_PRIVATE)
                // Clean up any legacy rogue home_url_type from panda_prefs so it never overrides user setting
                if (p.contains("home_url_type")) {
                    p.edit().remove("home_url_type").apply()
                }
                p
            }
            val browserSettings = remember {
                val settings = BrowserSettings().apply {
                    loadFromPreferences(applicationContext)
                }
                activeSettings = settings
                settings
            }

            val currentTabManager = remember {
                val tm = TabManager()
                tm.restoreTabsState(applicationContext, browserSettings)
                DevicePerformanceManager.initialize(applicationContext, tm)
                intent?.dataString?.let { url ->
                    if (url.isNotBlank()) {
                        tm.createTab(url = url, select = true)
                    }
                }
                tabManager = tm
                tm
            }

            androidx.compose.runtime.DisposableEffect(Unit) {
                onDispose {
                    browserSettings.saveToPreferences(applicationContext)
                    currentTabManager.saveTabsState(applicationContext)
                }
            }

            var hasCompletedOnboarding by remember {
                mutableStateOf(prefs.getBoolean("has_completed_onboarding", false))
            }

            var onboardingStep by remember {
                mutableIntStateOf(if (hasCompletedOnboarding) 2 else 0)
            }

            PandaBrowserTheme(
                themeMode = browserSettings.themeMode,
                isAmoledBlack = browserSettings.isAmoledBlack,
                colorStyle = browserSettings.colorStyle,
                customAccentColor = browserSettings.getCustomAccentColor()
            ) {
                val animationsEnabled = browserSettings.animationPreset != AnimationPreset.OFF

                AnimatedContent(
                    targetState = onboardingStep,
                    transitionSpec = {
                        if (animationsEnabled) {
                            if (targetState == 2) {
                                // Animate from the middle like we are going into a new world
                                (scaleIn(initialScale = 0.72f, animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(animationSpec = tween(500)))
                                    .togetherWith(fadeOut(animationSpec = tween(300)))
                            } else if (targetState > initialState) {
                                (slideInHorizontally(initialOffsetX = { it }, animationSpec = spring(stiffness = Spring.StiffnessLow)) + fadeIn(tween(400)))
                                    .togetherWith(slideOutHorizontally(targetOffsetX = { -it }, animationSpec = tween(350)) + fadeOut(tween(350)))
                            } else {
                                (slideInHorizontally(initialOffsetX = { -it }, animationSpec = spring(stiffness = Spring.StiffnessLow)) + fadeIn(tween(400)))
                                    .togetherWith(slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(350)) + fadeOut(tween(350)))
                            }
                        } else {
                            EnterTransition.None togetherWith ExitTransition.None
                        }
                    },
                    label = "OnboardingNav"
                ) { step ->
                    when (step) {
                        0 -> {
                            WelcomeSplashScreen(
                                onGettingStarted = {
                                    onboardingStep = 1
                                }
                            )
                        }
                        1 -> {
                            OnboardingPrivacyScreen(
                                browserSettings = browserSettings,
                                onSelectCustomHome = {
                                    browserSettings.homeUrlType = "PANDA_HOME"
                                    browserSettings.pandaHomeSettings.showBackgroundWallpaper = true
                                    browserSettings.saveToPreferences(applicationContext)
                                    currentTabManager.defaultHomeUrl = "panda://home"
                                    if (currentTabManager.tabs.isEmpty()) {
                                        currentTabManager.createTab(url = "panda://home", title = "Panda Home", select = true)
                                    } else {
                                        currentTabManager.activeTab?.let { tab ->
                                            currentTabManager.updateTab(tab.id) {
                                                it.copy(url = "panda://home", title = "Panda Home", loadProgress = 100)
                                            }
                                        } ?: run {
                                            currentTabManager.createTab(url = "panda://home", title = "Panda Home", select = true)
                                        }
                                    }
                                    prefs.edit()
                                        .putBoolean("has_completed_onboarding", true)
                                        .apply()
                                    hasCompletedOnboarding = true
                                    onboardingStep = 2
                                },
                                onSelectDirectBrowsing = {
                                    if (browserSettings.homeUrlType == "PANDA_HOME") {
                                        browserSettings.homeUrlType = "SEARCH_ENGINE"
                                    }
                                    browserSettings.saveToPreferences(applicationContext)
                                    val destinationUrl = browserSettings.getEffectiveHomeUrl()
                                    currentTabManager.defaultHomeUrl = destinationUrl
                                    if (currentTabManager.tabs.isEmpty()) {
                                        currentTabManager.createTab(url = destinationUrl, title = "Browser", select = true)
                                    } else {
                                        currentTabManager.activeTab?.let { tab ->
                                            currentTabManager.updateTab(tab.id) {
                                                it.copy(url = destinationUrl, title = "Browser", loadProgress = 15)
                                            }
                                        } ?: run {
                                            currentTabManager.createTab(url = destinationUrl, title = "Browser", select = true)
                                        }
                                    }
                                    prefs.edit()
                                        .putBoolean("has_completed_onboarding", true)
                                        .apply()
                                    hasCompletedOnboarding = true
                                    onboardingStep = 2
                                }
                            )
                        }
                        else -> {
                            BrowserScreen(
                                browserSettings = browserSettings,
                                tabManager = currentTabManager,
                                openDownloadsTrigger = openDownloadsTrigger
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        CpuBoostManager.onResume()
    }

    override fun onPause() {
        super.onPause()
        CpuBoostManager.onPause()
        activeSettings?.saveToPreferences(applicationContext)
        tabManager?.saveTabsState(applicationContext)
        try {
            android.webkit.CookieManager.getInstance().flush()
        } catch (_: Throwable) {}
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(EXTRA_OPEN_DOWNLOADS, false)) {
            openDownloadsTrigger = System.currentTimeMillis()
        }
        intent.dataString?.let { url ->
            if (url.isNotBlank()) {
                tabManager?.createTab(url = url, select = true)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        activeSettings?.saveToPreferences(applicationContext)
        tabManager?.saveTabsState(applicationContext)
        try {
            android.webkit.CookieManager.getInstance().flush()
        } catch (_: Throwable) {}
    }
}
