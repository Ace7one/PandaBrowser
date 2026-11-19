package com.panda.browser.ui.theme

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Hd
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.panda.browser.data.BrowserSettings
import com.panda.browser.data.SitePermissionState
import com.panda.browser.util.HapticsManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaSettingsSheet(
    visible: Boolean,
    settings: BrowserSettings,
    onDismiss: () -> Unit
) {
    if (!visible) return

    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()

    var showSponsorBlockDialog by remember { mutableStateOf(false) }
    var showYouTubeEnhancerDialog by remember { mutableStateOf(false) }

    fun triggerTap() {
        HapticsManager.performTap(context, settings.hapticIntensity)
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "Media & Streaming",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                BouncyIconButton(onClick = {
                    triggerTap()
                    settings.saveToPreferences(context)
                    onDismiss()
                }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Section 1: Playback & Core Media
            Text(
                text = "General Playback",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Protected Content (Widevine DRM)
                    MediaToggleRow(
                        icon = Icons.Rounded.Lock,
                        title = "Protected Content (DRM)",
                        subtitle = "Hardware Widevine L1/L3 encrypted playback for DRM media (Netflix, Prime, Spotify)",
                        checked = settings.isDrmProtectedContentEnabled,
                        onCheckedChange = {
                            triggerTap()
                            settings.isDrmProtectedContentEnabled = it
                            settings.siteSettings.protectedContent = if (it) SitePermissionState.ALLOWED else SitePermissionState.BLOCKED
                            settings.saveToPreferences(context)
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Background Media Playback
                    MediaToggleRow(
                        icon = Icons.Rounded.PlayCircle,
                        title = "Background Play",
                        subtitle = "Audio and video continue playing when tab or browser is backgrounded or minimized",
                        checked = settings.isBackgroundPlayEnabled,
                        onCheckedChange = {
                            triggerTap()
                            settings.isBackgroundPlayEnabled = it
                            settings.siteSettings.backgroundMediaPlay = it
                            settings.saveToPreferences(context)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Section 2: YouTube Experience (Subheading)
            Text(
                text = "YouTube Experience",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // SponsorBlock with configuration
                    MediaConfigurableRow(
                        icon = Icons.Rounded.VideoLibrary,
                        title = "SponsorBlock",
                        subtitle = "Auto-skip sponsor segments with colored timeline markers. Tap to configure.",
                        checked = settings.isSponsorBlockEnabled,
                        onCheckedChange = {
                            triggerTap()
                            settings.isSponsorBlockEnabled = it
                            settings.saveToPreferences(context)
                        },
                        onConfigureClick = {
                            triggerTap()
                            showSponsorBlockDialog = true
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Return YouTube Dislike
                    MediaToggleRow(
                        icon = Icons.Rounded.ThumbDown,
                        title = "Return YouTube Dislike",
                        subtitle = "Show authentic dislike counts and ratings via open-source RYD API",
                        checked = settings.isReturnYouTubeDislikeEnabled,
                        onCheckedChange = {
                            triggerTap()
                            settings.isReturnYouTubeDislikeEnabled = it
                            settings.saveToPreferences(context)
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // YouTube Enhancer with configuration
                    MediaConfigurableRow(
                        icon = Icons.Rounded.Tv,
                        title = "YouTube Enhancer",
                        subtitle = "Cinema theater layout, quality matching & ad banner suppression. Tap to configure.",
                        checked = settings.isYouTubeEnhancerEnabled,
                        onCheckedChange = {
                            triggerTap()
                            settings.isYouTubeEnhancerEnabled = it
                            settings.saveToPreferences(context)
                        },
                        onConfigureClick = {
                            triggerTap()
                            showYouTubeEnhancerDialog = true
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Section 3: Twitch & Live Streaming
            Text(
                text = "Twitch & Live Streaming",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Twitch Stream Optimizer
                    MediaToggleRow(
                        icon = Icons.Rounded.Hd,
                        title = "Twitch Stream Optimizer",
                        subtitle = "Low-latency buffer tuning, promo cleaner, and hardware decode acceleration",
                        checked = settings.isTwitchEnhancerEnabled,
                        onCheckedChange = {
                            triggerTap()
                            settings.isTwitchEnhancerEnabled = it
                            settings.saveToPreferences(context)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }

    // SponsorBlock Customization Dialog
    if (showSponsorBlockDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showSponsorBlockDialog = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Customize SponsorBlock",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        BouncyIconButton(onClick = { showSponsorBlockDialog = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    DialogSwitchRow(
                        title = "Show colored timeline markers",
                        subtitle = "Renders green, yellow and blue bars on the YouTube progress bar",
                        checked = settings.sponsorBlockShowMarkers,
                        onCheckedChange = {
                            triggerTap()
                            settings.sponsorBlockShowMarkers = it
                            settings.saveToPreferences(context)
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    DialogSwitchRow(
                        title = "Show skip notice notification",
                        subtitle = "Displays on-screen toast when a segment is skipped",
                        checked = settings.sponsorBlockShowNotice,
                        onCheckedChange = {
                            triggerTap()
                            settings.sponsorBlockShowNotice = it
                            settings.saveToPreferences(context)
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    Text(
                        text = "Categories to Skip Automatically",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    DialogSwitchRow(
                        title = "Sponsor segments",
                        subtitle = "Paid promotions & sponsored showcases",
                        checked = settings.sponsorBlockSkipSponsors,
                        onCheckedChange = {
                            triggerTap()
                            settings.sponsorBlockSkipSponsors = it
                            settings.saveToPreferences(context)
                        }
                    )

                    DialogSwitchRow(
                        title = "Intermissions & Intros",
                        subtitle = "Animation sequences, intros & static breaks",
                        checked = settings.sponsorBlockSkipIntros,
                        onCheckedChange = {
                            triggerTap()
                            settings.sponsorBlockSkipIntros = it
                            settings.saveToPreferences(context)
                        }
                    )

                    DialogSwitchRow(
                        title = "Outros & End credits",
                        subtitle = "Closing sequences, credits & subscribe screens",
                        checked = settings.sponsorBlockSkipOutros,
                        onCheckedChange = {
                            triggerTap()
                            settings.sponsorBlockSkipOutros = it
                            settings.saveToPreferences(context)
                        }
                    )

                    DialogSwitchRow(
                        title = "Self-promotions & Merch",
                        subtitle = "Creators pitching their own merch or channels",
                        checked = settings.sponsorBlockSkipSelfPromo,
                        onCheckedChange = {
                            triggerTap()
                            settings.sponsorBlockSkipSelfPromo = it
                            settings.saveToPreferences(context)
                        }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Button(
                            onClick = {
                                triggerTap()
                                settings.saveToPreferences(context)
                                showSponsorBlockDialog = false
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

    // YouTube Enhancer Customization Dialog
    if (showYouTubeEnhancerDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showYouTubeEnhancerDialog = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "YouTube Enhancer",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        BouncyIconButton(onClick = { showYouTubeEnhancerDialog = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Wi-Fi Resolution
                    Text(
                        text = "Preferred Resolution on Wi-Fi",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val wifiRow1 = listOf("Auto", "2160p (4K)", "1440p")
                    val wifiRow2 = listOf("1080p", "720p", "480p")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        wifiRow1.forEach { res ->
                            val isSelected = settings.youtubeWifiResolution == res
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    triggerTap()
                                    settings.youtubeWifiResolution = res
                                    settings.saveToPreferences(context)
                                },
                                label = { Text(res, fontSize = 11.sp, maxLines = 1, softWrap = false) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        wifiRow2.forEach { res ->
                            val isSelected = settings.youtubeWifiResolution == res
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    triggerTap()
                                    settings.youtubeWifiResolution = res
                                    settings.saveToPreferences(context)
                                },
                                label = { Text(res, fontSize = 11.sp, maxLines = 1, softWrap = false) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Cellular Resolution
                    Text(
                        text = "Preferred Resolution on Mobile Data",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val cellularRow1 = listOf("Auto", "1080p", "720p")
                    val cellularRow2 = listOf("480p", "360p")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        cellularRow1.forEach { res ->
                            val isSelected = settings.youtubeCellularResolution == res
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    triggerTap()
                                    settings.youtubeCellularResolution = res
                                    settings.saveToPreferences(context)
                                },
                                label = { Text(res, fontSize = 11.sp, maxLines = 1, softWrap = false) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        cellularRow2.forEach { res ->
                            val isSelected = settings.youtubeCellularResolution == res
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    triggerTap()
                                    settings.youtubeCellularResolution = res
                                    settings.saveToPreferences(context)
                                },
                                label = { Text(res, fontSize = 11.sp, maxLines = 1, softWrap = false) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    DialogSwitchRow(
                        title = "Cinema / Theater Layout",
                        subtitle = "Expands video player to fill the screen width automatically",
                        checked = settings.youtubeEnhancerCinemaMode,
                        onCheckedChange = {
                            triggerTap()
                            settings.youtubeEnhancerCinemaMode = it
                            settings.saveToPreferences(context)
                        }
                    )

                    DialogSwitchRow(
                        title = "Block Video Annotations & End Cards",
                        subtitle = "Suppresses distracting video overlays and end-screen video cards",
                        checked = settings.youtubeEnhancerBlockAnnotations,
                        onCheckedChange = {
                            triggerTap()
                            settings.youtubeEnhancerBlockAnnotations = it
                            settings.saveToPreferences(context)
                        }
                    )

                    DialogSwitchRow(
                        title = "Auto-expand Video Description",
                        subtitle = "Automatically expands video description text without tapping 'More'",
                        checked = settings.youtubeEnhancerAutoExpandDesc,
                        onCheckedChange = {
                            triggerTap()
                            settings.youtubeEnhancerAutoExpandDesc = it
                            settings.saveToPreferences(context)
                        }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Button(
                            onClick = {
                                triggerTap()
                                settings.saveToPreferences(context)
                                showYouTubeEnhancerDialog = false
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
}

@Composable
private fun MediaConfigurableRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onConfigureClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onConfigureClick() }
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
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            BouncyIconButton(onClick = onConfigureClick, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Customize",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}

@Composable
private fun DialogSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun MediaToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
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
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
