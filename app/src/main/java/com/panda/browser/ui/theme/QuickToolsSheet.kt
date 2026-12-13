package com.panda.browser.ui.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FindInPage
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.panda.browser.data.BrowserSettings
import com.panda.browser.util.HapticsManager

/**
 * Dedicated full-page sheet housing all browsing Quick Tools & Quick Tiles.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickToolsSheet(
    visible: Boolean,
    settings: BrowserSettings,
    isInspectorActive: Boolean = false,
    onDismiss: () -> Unit,
    onNewPrivateTab: () -> Unit,
    onHistory: () -> Unit,
    onRecentlyClosedTabs: () -> Unit,
    onDownloads: () -> Unit,
    onBookmarks: () -> Unit,
    onFindOnPage: () -> Unit,
    onToggleDesktopSite: () -> Unit,
    onZoom: () -> Unit,
    onTranslate: () -> Unit,
    onReadingMode: () -> Unit,
    onShare: () -> Unit,
    onInspectPage: () -> Unit,
    onViewSource: () -> Unit,
    onCustomizeToolbar: () -> Unit
) {
    if (!visible) return

    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()
    var infoDialogTitle by remember { mutableStateOf<String?>(null) }
    var infoDialogMessage by remember { mutableStateOf<String?>(null) }

    fun triggerTapHaptic() {
        HapticsManager.performTap(context, settings.hapticIntensity)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .drawVerticalScrollbar(scrollState)
                .verticalScroll(scrollState)
        ) {
            // Header Bar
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
                        imageVector = Icons.Rounded.Dashboard,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Quick Tools & Tiles",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "Fast shortcuts and utilities for your active browsing session.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Main Tools Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    // New Private Tab
                    VerticalToolRow(
                        icon = Icons.Rounded.VisibilityOff,
                        title = "New Private Tab",
                        onClick = {
                            triggerTapHaptic()
                            onDismiss()
                            onNewPrivateTab()
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // History
                    VerticalToolRow(
                        icon = Icons.Rounded.History,
                        title = "History",
                        onClick = {
                            triggerTapHaptic()
                            onDismiss()
                            onHistory()
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Recent Tabs
                    VerticalToolRow(
                        icon = Icons.Rounded.History,
                        title = "Recently Closed Tabs",
                        onClick = {
                            triggerTapHaptic()
                            onDismiss()
                            onRecentlyClosedTabs()
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Bookmarks
                    VerticalToolRow(
                        icon = Icons.Rounded.Bookmark,
                        title = "Bookmarks",
                        onClick = {
                            triggerTapHaptic()
                            onDismiss()
                            onBookmarks()
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Downloads
                    VerticalToolRow(
                        icon = Icons.Rounded.Download,
                        title = "Downloads",
                        onClick = {
                            triggerTapHaptic()
                            onDismiss()
                            onDownloads()
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Share
                    VerticalToolRow(
                        icon = Icons.Rounded.Share,
                        title = "Share",
                        infoDescription = "Share URL to nearby devices, copy to clipboard, or send via apps.",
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
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Find on Page
                    VerticalToolRow(
                        icon = Icons.Rounded.FindInPage,
                        title = "Find on Page",
                        onClick = {
                            triggerTapHaptic()
                            onDismiss()
                            onFindOnPage()
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Desktop Site
                    VerticalToolRow(
                        icon = Icons.Rounded.DesktopWindows,
                        title = if (settings.isDesktopSite) "Desktop Site (Active)" else "Desktop Site",
                        infoDescription = "Requests full desktop layout instead of mobile view.",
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
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Zoom Page
                    VerticalToolRow(
                        icon = Icons.Rounded.ZoomIn,
                        title = "Zoom Page",
                        infoDescription = "Adjust web page scale and text magnification.",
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
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Translate
                    VerticalToolRow(
                        icon = Icons.Rounded.Translate,
                        title = "Translate",
                        infoDescription = "Translate foreign language web pages.",
                        onInfoClick = {
                            triggerTapHaptic()
                            infoDialogTitle = "Translate Web Page"
                            infoDialogMessage = "Automatically translates the current web page into your chosen preferred language."
                        },
                        onClick = {
                            triggerTapHaptic()
                            onDismiss()
                            onTranslate()
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Reading Mode
                    VerticalToolRow(
                        icon = Icons.Rounded.AutoStories,
                        title = "Reading Mode",
                        infoDescription = "Clutter-free reading layout.",
                        onInfoClick = {
                            triggerTapHaptic()
                            infoDialogTitle = "Reading Mode"
                            infoDialogMessage = "Strips away banners, ads, and distracting layouts, presenting articles in a clean, high-contrast, comfortable reader view."
                        },
                        onClick = {
                            triggerTapHaptic()
                            onDismiss()
                            onReadingMode()
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    if (settings.isWebInspectorEnabled) {
                        VerticalToolRow(
                            icon = if (isInspectorActive) Icons.Rounded.Close else Icons.Rounded.Info,
                            title = if (isInspectorActive) "Close Inspector" else "Inspect Page",
                            onClick = {
                                triggerTapHaptic()
                                onDismiss()
                                onInspectPage()
                            }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                        VerticalToolRow(
                            icon = Icons.Rounded.Info,
                            title = "View Source",
                            onClick = {
                                triggerTapHaptic()
                                onDismiss()
                                onViewSource()
                            }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    }

                    // Customise Toolbar
                    VerticalToolRow(
                        icon = Icons.Rounded.Tune,
                        title = "Customise Toolbar",
                        onClick = {
                            triggerTapHaptic()
                            onDismiss()
                            onCustomizeToolbar()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }

    if (infoDialogTitle != null && infoDialogMessage != null) {
        AlertDialog(
            onDismissRequest = {
                triggerTapHaptic()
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
                TextButton(
                    onClick = {
                        triggerTapHaptic()
                        infoDialogTitle = null
                        infoDialogMessage = null
                    }
                ) {
                    Text("Got it")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
private fun VerticalToolRow(
    icon: ImageVector,
    title: String,
    infoDescription: String? = null,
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
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (infoDescription != null && onInfoClick != null) {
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
    }
}
