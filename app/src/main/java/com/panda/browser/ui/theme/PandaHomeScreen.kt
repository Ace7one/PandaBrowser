package com.panda.browser.ui.theme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.zIndex
import com.panda.browser.engine.NetworkFilter
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.panda.browser.data.BrowserSettings
import com.panda.browser.data.QuickLinkItem
import com.panda.browser.data.ToolbarPosition
import com.panda.browser.util.HapticsManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Aesthetic Panda Home Screen (New Tab) inspired by modern minimalist aesthetic dashboards.
 * Displays dynamic live clock, calendar, weather, "Search anything..." search bar with default engine,
 * quicklinks tiles, and rotating daily quote over an Unsplash landscape background with configurable blur.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PandaHomeScreen(
    browserSettings: BrowserSettings,
    onNavigate: (String) -> Unit,
    onOpenCustomizationSettings: () -> Unit
) {
    val context = LocalContext.current
    val homeSettings = browserSettings.pandaHomeSettings
    val focusManager = LocalFocusManager.current

    // Rotation state for the settings cogwheel
    var isCogRotating by remember { mutableStateOf(false) }
    val cogRotation by animateFloatAsState(
        targetValue = if (isCogRotating) 90f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "HomeCogRotation"
    )

    // Live clock and date state
    var currentTimeString by remember { mutableStateOf("") }
    var currentDateString by remember { mutableStateOf("") }

    val currentHourKey = remember(currentTimeString) {
        val cal = java.util.Calendar.getInstance()
        (cal.get(java.util.Calendar.DAY_OF_YEAR) * 24) + cal.get(java.util.Calendar.HOUR_OF_DAY)
    }
    val currentDayKey = remember(currentDateString) {
        java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
    }

    LaunchedEffect(homeSettings.use12HourClock) {
        val timePattern = if (homeSettings.use12HourClock) "hh:mm a" else "HH:mm"
        val timeFormat = SimpleDateFormat(timePattern, Locale.getDefault())
        val dateFormat = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
        while (true) {
            val now = Date()
            currentTimeString = timeFormat.format(now)
            currentDateString = dateFormat.format(now)
            delay(1000)
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    var showAddLinkDialog by remember { mutableStateOf(false) }
    var showLocationNoticeDialog by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    // Automatic periodic wallpaper auto-rotation (Optimization & Fix for Bug 2)
    LaunchedEffect(homeSettings.updateFrequency) {
        if (homeSettings.updateFrequency == "EVERY_NEW_TAB") {
            homeSettings.autoRotateWallpaper(context)
        }
        while (true) {
            delay(60_000)
            if (homeSettings.updateFrequency == "EVERY_NEW_TAB") {
                homeSettings.autoRotateWallpaper(context)
            }
        }
    }

    // Speculative DNS pre-warming during search bar typing (Optimization #7)
    LaunchedEffect(searchQuery) {
        if (searchQuery.isNotBlank()) {
            delay(200)
            val q = searchQuery.trim()
            val hostToPrewarm = when {
                q.startsWith("http://") || q.startsWith("https://") -> NetworkFilter.extractHost(q)
                q.contains(".") && !q.contains(" ") -> q.substringBefore('/')
                else -> null
            }
            if (!hostToPrewarm.isNullOrEmpty()) {
                NetworkFilter.prewarmDns(hostToPrewarm)
            }
        }
    }

    fun submitSearch() {
        val q = searchQuery.trim()
        if (q.isNotEmpty()) {
            focusManager.clearFocus()
            HapticsManager.performTap(context, browserSettings.hapticIntensity)
            val destination = if (q.lowercase().startsWith("panda://")) {
                q.lowercase()
            } else if (q.startsWith("http://") || q.startsWith("https://")) {
                q
            } else if (q.contains(".") && !q.contains(" ")) {
                "https://$q"
            } else {
                browserSettings.selectedSearchEngine.buildSearchUrl(q)
            }
            onNavigate(destination)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // 1. Wallpaper Background (Toggled on or off)
        if (homeSettings.showBackgroundWallpaper) {
            val blurDp = homeSettings.backgroundBlurDp.coerceAtLeast(0f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                MaterialTheme.colorScheme.surfaceContainerHighest,
                                MaterialTheme.colorScheme.surface
                            ),
                            radius = 1600f
                        )
                    )
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(homeSettings.getEffectiveWallpaperUrl(currentHourKey, currentDayKey))
                        .crossfade(true)
                        .crossfade(400)
                        .build(),
                    contentDescription = "Background Wallpaper",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (blurDp > 0.5f) Modifier.blur(blurDp.dp) else Modifier)
                )

                // Scrim overlay to guarantee contrast against bright photos
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.20f),
                                    Color.Black.copy(alpha = 0.30f),
                                    Color.Black.copy(alpha = 0.45f)
                                )
                            )
                        )
                )
            }
        } else {
            // Sleek AMOLED / Material You Gradient Background when wallpaper is disabled
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surface,
                                MaterialTheme.colorScheme.surfaceContainerHighest,
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
            )
        }

        // 2. Main Center Content
        val isClassicTop = browserSettings.toolbarPosition == ToolbarPosition.TOP
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (!isClassicTop) Modifier.statusBarsPadding().navigationBarsPadding() else Modifier)
                .padding(horizontal = 20.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(30.dp))

            // Upper Block: Weather, Clock & Calendar
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Weather Pill
                if (homeSettings.showWeather) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Black.copy(alpha = 0.35f),
                        modifier = Modifier
                            .padding(bottom = 6.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable {
                                HapticsManager.performTap(context, browserSettings.hapticIntensity)
                                val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                                val isLocOn = lm?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true ||
                                              lm?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true
                                val hasPerm = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED ||
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED

                                if (!isLocOn || !hasPerm) {
                                    showLocationNoticeDialog = true
                                } else {
                                    Toast.makeText(context, "Updating weather for ${homeSettings.weatherLocation}...", Toast.LENGTH_SHORT).show()
                                    coroutineScope.launch {
                                        homeSettings.detectApproximateLocation(context, showFeedback = true)
                                    }
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = homeSettings.weatherIcon,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "${homeSettings.weatherTemperature} · ${homeSettings.weatherLocation}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                            Text(
                                text = "• ${homeSettings.weatherSource}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.65f)
                            )
                        }
                    }
                }

                // Clock & Calendar
                if (homeSettings.showClockAndDate) {
                    val clockScale = homeSettings.clockScale.coerceIn(0.75f, 1.4f)
                    val clockFontSize = (64 * clockScale).sp
                    val dateFontSize = (16 * clockScale).sp

                    Text(
                        text = currentTimeString.ifBlank { "00:00" },
                        style = TextStyle(
                            fontSize = clockFontSize,
                            fontWeight = FontWeight.Light,
                            letterSpacing = (-1.5).sp,
                            color = Color.White
                        ),
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = currentDateString,
                        style = TextStyle(
                            fontSize = dateFontSize,
                            fontWeight = FontWeight.Normal,
                            letterSpacing = 0.5.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Middle Block: "Search anything..." search bar & Quick Links
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Search Bar with customizable opacity and width fraction
                val barOpacity = homeSettings.searchBarOpacity.coerceIn(0.2f, 1.0f)
                val widthFraction = homeSettings.searchBarSizeFraction.coerceIn(0.70f, 1.0f)

                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = barOpacity),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth(widthFraction)
                        .height(56.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )

                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Search,
                                keyboardType = KeyboardType.Uri
                            ),
                            keyboardActions = KeyboardActions(
                                onSearch = { submitSearch() }
                            ),
                            modifier = Modifier.weight(1f),
                            decorationBox = { innerTextField ->
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search anything with ${browserSettings.selectedSearchEngine.name}...",
                                        style = TextStyle(
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.70f)
                                        )
                                    )
                                }
                                innerTextField()
                            }
                        )
                    }
                }

                // Quick Links Tiles
                FlowRow(
                    modifier = Modifier.fillMaxWidth(widthFraction),
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    maxItemsInEachRow = 5
                ) {
                    homeSettings.quickLinks.forEach { link ->
                        QuickLinkTile(
                            item = link,
                            onClick = {
                                HapticsManager.performTap(context, browserSettings.hapticIntensity)
                                onNavigate(link.url)
                            }
                        )
                    }

                    // Add Quick Link Tile
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .padding(horizontal = 10.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                HapticsManager.performTap(context, browserSettings.hapticIntensity)
                                showAddLinkDialog = true
                            }
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.30f),
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Add Shortcut",
                                    tint = Color.White.copy(alpha = 0.90f),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Add",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Bottom Block: Daily Quotes Line
            if (homeSettings.showQuotes) {
                val (quoteText, quoteAuthor) = homeSettings.getTodayQuote(currentHourKey, currentDayKey)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                ) {
                    Text(
                        text = "“$quoteText”",
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "— $quoteAuthor",
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color.White.copy(alpha = 0.65f),
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }

            // Bottom spacer so quote is fully visible above floating toolbar
            Spacer(modifier = Modifier.height(140.dp))
        }

        // 3. Top-right subtle customization button (Z-indexed above scroll content)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .zIndex(20f)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.40f),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable {
                        isCogRotating = !isCogRotating
                        HapticsManager.performTap(context, browserSettings.hapticIntensity)
                        onOpenCustomizationSettings()
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Panda Home Settings",
                        tint = Color.White.copy(alpha = 0.92f),
                        modifier = Modifier
                            .size(22.dp)
                            .rotate(cogRotation)
                    )
                }
            }
        }
    }

    // Add Quick Link Dialog (Webpage Logo automatically loaded)
    if (showAddLinkDialog) {
        var linkTitle by remember { mutableStateOf("") }
        var linkUrl by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddLinkDialog = false },
            title = {
                Text(
                    text = "Add Shortcut",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = linkTitle,
                        onValueChange = { linkTitle = it },
                        label = { Text("Title (e.g. YouTube)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = linkUrl,
                        onValueChange = { linkUrl = it },
                        label = { Text("URL (e.g. youtube.com)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (linkTitle.isNotBlank() && linkUrl.isNotBlank()) {
                            homeSettings.addQuickLink(linkTitle, linkUrl)
                            showAddLinkDialog = false
                        }
                    }
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddLinkDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Notice dialog when location is turned off or not permitted
    if (showLocationNoticeDialog) {
        AlertDialog(
            onDismissRequest = { showLocationNoticeDialog = false },
            title = {
                Text(
                    text = "Turn On Location for Weather",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Device location is currently turned off or not permitted.\n\nTo auto-detect your local city and weather, please turn on Location in Android settings, or enter your city manually in Panda Home settings.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLocationNoticeDialog = false
                        try {
                            val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        } catch (_: Exception) {}
                    }
                ) {
                    Text("Open Settings")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showLocationNoticeDialog = false
                        onOpenCustomizationSettings()
                    }
                ) {
                    Text("Set City Manually")
                }
            }
        )
    }
}

@Composable
private fun QuickLinkTile(
    item: QuickLinkItem,
    onClick: () -> Unit
) {
    val host = remember(item.url) {
        NetworkFilter.extractHost(item.url) ?: item.url.removePrefix("https://").removePrefix("http://").substringBefore('/')
    }
    val faviconUrl = remember(host) {
        "https://www.google.com/s2/favicons?domain=$host&sz=128"
    }
    var imageFailed by remember { mutableStateOf(false) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(horizontal = 10.dp)
            .pointerInput(item.url) {
                detectTapGestures(
                    onPress = {
                        // Speculative DNS pre-warming on touch-down (ACTION_DOWN) on Dispatchers.IO (Optimization #7)
                        NetworkFilter.prewarmDns(item.url)
                        tryAwaitRelease()
                        onClick()
                    }
                )
            }
    ) {
        Surface(
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.38f),
            shadowElevation = 4.dp,
            modifier = Modifier.size(54.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (!imageFailed) {
                    AsyncImage(
                        model = faviconUrl,
                        contentDescription = "${item.title} logo",
                        contentScale = ContentScale.Fit,
                        onError = { imageFailed = true },
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                    )
                } else {
                    // Fallback to crisp first letter of site title
                    Text(
                        text = item.title.firstOrNull()?.uppercase() ?: "•",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.90f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(60.dp),
            textAlign = TextAlign.Center
        )
    }
}
