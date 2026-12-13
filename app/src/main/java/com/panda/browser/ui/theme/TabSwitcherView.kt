package com.panda.browser.ui.theme

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.panda.browser.data.BrowserSettings
import com.panda.browser.data.BrowserTab
import com.panda.browser.engine.NetworkFilter
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class TabSection {
    OPEN_TABS,
    ARCHIVED
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TabSwitcherView(
    visible: Boolean,
    tabs: List<BrowserTab>,
    archivedTabs: List<BrowserTab> = emptyList(),
    activeTabId: String,
    settings: BrowserSettings? = null,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onCloseAllTabs: () -> Unit,
    onUndoCloseTab: () -> Unit = {},
    canUndoClose: Boolean = false,
    onArchiveTab: (String) -> Unit = {},
    onUnarchiveTab: (String, Boolean) -> Unit = { _, _ -> },
    onCloseArchivedTab: (String) -> Unit = {},
    onCloseAllArchivedTabs: () -> Unit = {},
    onFreezeTab: (String) -> Unit = {},
    onMoveTab: (Int, Int) -> Unit = { _, _ -> },
    onOpenRecentlyClosedTabs: (() -> Unit)? = null,
    onNewTab: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentSection by remember { mutableStateOf(TabSection.OPEN_TABS) }
    var longPressedTab by remember { mutableStateOf<BrowserTab?>(null) }
    var selectedTabId by remember(activeTabId) { mutableStateOf(activeTabId) }
    var draggingIndex by remember { mutableStateOf<Int?>(null) }
    var dropTargetIndex by remember { mutableStateOf<Int?>(null) }
    val density = androidx.compose.ui.platform.LocalDensity.current

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            initialOffsetY = { it }
        ) + fadeIn(),
        exit = slideOutVertically(
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            targetOffsetY = { it }
        ) + fadeOut(),
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (longPressedTab != null) Modifier.blur(20.dp) else Modifier
                    ),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    // TOP CENTER ONLY: Clean animated pill switcher + Recent Tabs button.
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp, bottom = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(4.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PillSegment(
                                    label = "Tabs (${tabs.size})",
                                    isSelected = currentSection == TabSection.OPEN_TABS,
                                    onClick = { currentSection = TabSection.OPEN_TABS }
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                PillSegment(
                                    label = "Archived (${archivedTabs.size})",
                                    isSelected = currentSection == TabSection.ARCHIVED,
                                    onClick = { currentSection = TabSection.ARCHIVED }
                                )
                            }
                        }

                        onOpenRecentlyClosedTabs?.let { onOpen ->
                            BouncyIconButton(
                                onClick = onOpen,
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 16.dp)
                                    .size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = "Recently Closed Tabs",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // MAIN BODY: Grid with smooth animated crossfade between Sections
                    AnimatedContent(
                        targetState = currentSection,
                        transitionSpec = {
                            fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) togetherWith
                                fadeOut(spring(stiffness = Spring.StiffnessMediumLow))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) { section ->
                        when (section) {
                            TabSection.OPEN_TABS -> {
                                if (tabs.isEmpty()) {
                                    EmptyStateView(
                                        emoji = "🐼",
                                        title = "No Open Tabs",
                                        subtitle = "Tap 'New' below to start exploring the web."
                                    )
                                } else {
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(2),
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        itemsIndexed(items = tabs, key = { _, tab -> tab.id }) { index, tab ->
                                            val isDragging = draggingIndex == index
                                            val isDropTarget = dropTargetIndex == index && draggingIndex != null && draggingIndex != index
                                            InteractiveTabCard(
                                                tab = tab,
                                                index = index,
                                                totalTabs = tabs.size,
                                                isActive = tab.id == activeTabId,
                                                isSelected = tab.id == selectedTabId,
                                                isArchived = false,
                                                isDragging = isDragging,
                                                isDropTarget = isDropTarget,
                                                swipeToCloseEnabled = settings?.swipeToCloseTabs ?: true,
                                                settings = settings,
                                                onClick = {
                                                    selectedTabId = tab.id
                                                    onSelectTab(tab.id)
                                                },
                                                onClose = { onCloseTab(tab.id) },
                                                onLongPress = { longPressedTab = tab },
                                                onStartDrag = { idx ->
                                                    draggingIndex = idx
                                                    dropTargetIndex = idx
                                                },
                                                onDragDelta = { deltaX, deltaY ->
                                                    val fromIdx = draggingIndex ?: return@InteractiveTabCard
                                                    val cardHeightPx = with(density) { 185.dp.toPx() }
                                                    val cardWidthPx = with(density) { 160.dp.toPx() }
                                                    val rowOffset = (deltaY / cardHeightPx).roundToInt()
                                                    val colOffset = (deltaX / cardWidthPx).roundToInt()
                                                    val calculated = (fromIdx + rowOffset * 2 + colOffset).coerceIn(0, tabs.size - 1)
                                                    if (calculated != dropTargetIndex) {
                                                        dropTargetIndex = calculated
                                                    }
                                                },
                                                onFinishDrag = {
                                                    val from = draggingIndex
                                                    val to = dropTargetIndex
                                                    if (from != null && to != null && from != to) {
                                                        onMoveTab(from, to)
                                                    }
                                                    draggingIndex = null
                                                    dropTargetIndex = null
                                                },
                                                onMove = onMoveTab
                                            )
                                        }
                                    }
                                }
                            }
                            TabSection.ARCHIVED -> {
                                if (archivedTabs.isEmpty()) {
                                    EmptyStateView(
                                        emoji = "📦",
                                        title = "No Archived Tabs",
                                        subtitle = "Long press any open tab and select 'Archive Tab' to save it here without using system memory."
                                    )
                                } else {
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(2),
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        itemsIndexed(items = archivedTabs, key = { _, tab -> tab.id }) { index, tab ->
                                            InteractiveTabCard(
                                                tab = tab,
                                                index = index,
                                                totalTabs = archivedTabs.size,
                                                isActive = false,
                                                isSelected = false,
                                                isArchived = true,
                                                swipeToCloseEnabled = false,
                                                settings = settings,
                                                onClick = {
                                                    onUnarchiveTab(tab.id, true)
                                                },
                                                onClose = { onCloseArchivedTab(tab.id) },
                                                onLongPress = { longPressedTab = tab },
                                                onMove = { _, _ -> }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // BOTTOM BAR:
                    // Left: Close Cross (X)
                    // Center: Clear All Tabs (delete button)
                    // Right: Large New Tab Button (Material You primary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Bottom Left: Close Switcher Button
                        Surface(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onDismiss),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close Switcher",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        // Bottom Center: Clear all tabs / Clear archived button
                        FilledTonalButton(
                            onClick = {
                                if (currentSection == TabSection.OPEN_TABS) {
                                    onCloseAllTabs()
                                } else {
                                    onCloseAllArchivedTabs()
                                }
                            },
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.height(48.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (currentSection == TabSection.OPEN_TABS) "Clear all tabs" else "Clear archived",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Bottom Right: Large New Tab button in Material You primary color
                        Button(
                            onClick = onNewTab,
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                            modifier = Modifier.height(52.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "New",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // HOVERING LONG-PRESSED TAB OVERLAY WITH BLURRED & DIMMED BACKGROUND
            if (longPressedTab != null) {
                val targetTab = longPressedTab!!
                val isArchived = currentSection == TabSection.ARCHIVED

                // Dimmed click-to-dismiss background scrim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable { longPressedTab = null },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 28.dp)
                    ) {
                        // Hovering card with 1.08x scale and glowing drop shadow
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .height(210.dp)
                                .scale(1.08f)
                                .shadow(
                                    elevation = 32.dp,
                                    shape = RoundedCornerShape(24.dp),
                                    ambientColor = MaterialTheme.colorScheme.primary,
                                    spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                                ),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Public,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = targetTab.title.ifBlank { "Untitled" },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .padding(vertical = 8.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = NetworkFilter.extractHost(targetTab.url) ?: targetTab.url,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (targetTab.isFrozen) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.tertiaryContainer
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.AcUnit,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(12.dp),
                                                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                                                    )
                                                    Text(
                                                        text = "Frozen (0 RAM)",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = targetTab.url,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.outline,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Floating Action Menu Options Card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .shadow(elevation = 16.dp, shape = RoundedCornerShape(20.dp)),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        ) {
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                if (!isArchived) {
                                    // Option a: Archive Tab
                                    HoverActionRow(
                                        icon = Icons.Rounded.Archive,
                                        title = "Archive Tab",
                                        subtitle = "Store tab without keeping it active in open list",
                                        onClick = {
                                            onArchiveTab(targetTab.id)
                                            longPressedTab = null
                                        }
                                    )

                                    // Option b: Close Tab
                                    HoverActionRow(
                                        icon = Icons.Rounded.Close,
                                        title = "Close Tab",
                                        subtitle = "Permanently close and remove this tab",
                                        onClick = {
                                            onCloseTab(targetTab.id)
                                            longPressedTab = null
                                        }
                                    )

                                    // Option c: Freeze Tab
                                    HoverActionRow(
                                        icon = Icons.Rounded.AcUnit,
                                        title = if (targetTab.isFrozen) "Unfreeze Tab" else "Freeze Tab",
                                        subtitle = if (targetTab.isFrozen) "Tab is frozen (0 MB RAM)" else "Freezes page and unloads WebView from RAM",
                                        onClick = {
                                            onFreezeTab(targetTab.id)
                                            longPressedTab = null
                                        }
                                    )
                                } else {
                                    // Archived mode options: Restore, Close, Open Now
                                    HoverActionRow(
                                        icon = Icons.Rounded.Unarchive,
                                        title = "Restore to Open Tabs",
                                        subtitle = "Move tab back into your active tabs list",
                                        onClick = {
                                            onUnarchiveTab(targetTab.id, false)
                                            longPressedTab = null
                                        }
                                    )

                                    HoverActionRow(
                                        icon = Icons.Rounded.OpenInNew,
                                        title = "Open Tab Now",
                                        subtitle = "Restore and immediately view this website",
                                        onClick = {
                                            onUnarchiveTab(targetTab.id, true)
                                            longPressedTab = null
                                        }
                                    )

                                    HoverActionRow(
                                        icon = Icons.Rounded.Delete,
                                        title = "Delete Archived Tab",
                                        subtitle = "Permanently remove this archived tab",
                                        onClick = {
                                            onCloseArchivedTab(targetTab.id)
                                            longPressedTab = null
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PillSegment(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        label = "pill_bg"
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "pill_text"
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = bgColor,
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = textColor,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

private enum class TabCardGestureMode {
    IDLE,
    SWIPE_DISMISS,
    DRAG_REORDER,
    LONG_PRESS
}

@Composable
private fun InteractiveTabCard(
    tab: BrowserTab,
    index: Int,
    totalTabs: Int,
    isActive: Boolean,
    isSelected: Boolean,
    isArchived: Boolean,
    isDragging: Boolean = false,
    isDropTarget: Boolean = false,
    swipeToCloseEnabled: Boolean = true,
    settings: BrowserSettings? = null,
    onClick: () -> Unit,
    onClose: () -> Unit,
    onLongPress: () -> Unit,
    onStartDrag: (Int) -> Unit = {},
    onDragDelta: (Float, Float) -> Unit = { _, _ -> },
    onFinishDrag: () -> Unit = {},
    onMove: (Int, Int) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val hapticIntensity = settings?.hapticIntensity ?: com.panda.browser.util.HapticsManager.Intensity.MODERATE
    val offsetX = remember(tab.id) { Animatable(0f) }
    var hasHapticWarnedDismiss by remember { mutableStateOf(false) }

    val borderWidth = when {
        isDragging || isDropTarget -> 3.dp
        isActive || isSelected -> 2.dp
        else -> 1.dp
    }

    val borderColor = when {
        isDragging || isDropTarget || isActive || isSelected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    }

    val containerColor = when {
        isDropTarget -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        isActive || isSelected || isDragging -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDragging) 0.35f else 0.22f)
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }

    val host = NetworkFilter.extractHost(tab.url) ?: tab.url

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(185.dp)
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .graphicsLayer {
                    if (isDragging) {
                        scaleX = 1.05f
                        scaleY = 1.05f
                        shadowElevation = 18f
                    }
                    val progress = (kotlin.math.abs(offsetX.value) / 360f).coerceIn(0f, 0.75f)
                    alpha = if (isDragging) 0.90f else (1f - progress)
                }
                .pointerInput(tab.id, swipeToCloseEnabled) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val startTime = System.currentTimeMillis()
                        val startPos = down.position
                        var gestureMode = TabCardGestureMode.IDLE
                        var isFinished = false

                        try {
                            while (!isFinished) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                val elapsed = System.currentTimeMillis() - startTime
                                val currentPos = change.position
                                val deltaX = currentPos.x - startPos.x
                                val deltaY = currentPos.y - startPos.y
                                val distSq = deltaX * deltaX + deltaY * deltaY

                                if (!change.pressed) {
                                    isFinished = true
                                    when (gestureMode) {
                                        TabCardGestureMode.DRAG_REORDER -> {
                                            onFinishDrag()
                                        }
                                        TabCardGestureMode.SWIPE_DISMISS -> {
                                            if (swipeToCloseEnabled && kotlin.math.abs(offsetX.value) >= 160f) {
                                                coroutineScope.launch {
                                                    com.panda.browser.util.HapticsManager.performDismiss(context, hapticIntensity)
                                                    val target = if (offsetX.value > 0) 1500f else -1500f
                                                    offsetX.animateTo(target, spring(stiffness = Spring.StiffnessMedium))
                                                    onClose()
                                                }
                                            } else {
                                                coroutineScope.launch {
                                                    offsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                                                }
                                            }
                                        }
                                        TabCardGestureMode.LONG_PRESS -> {
                                            // Menu already shown
                                        }
                                        TabCardGestureMode.IDLE -> {
                                            if (elapsed < 300L && distSq < 150f) {
                                                onClick()
                                            }
                                        }
                                    }
                                    break
                                }

                                if (gestureMode == TabCardGestureMode.IDLE) {
                                    // Immediate horizontal swipe-to-dismiss (strict horizontal dominance)
                                    if (swipeToCloseEnabled && kotlin.math.abs(deltaX) > 24f && kotlin.math.abs(deltaX) > kotlin.math.abs(deltaY) * 1.5f) {
                                        gestureMode = TabCardGestureMode.SWIPE_DISMISS
                                    }
                                    // Quick hold ~180ms + movement -> DRAG_REORDER
                                    else if (elapsed >= 180L && distSq >= 250f) {
                                        gestureMode = TabCardGestureMode.DRAG_REORDER
                                        com.panda.browser.util.HapticsManager.performTick(context, hapticIntensity)
                                        onStartDrag(index)
                                    }
                                    // Stationary hold >= 500ms -> LONG_PRESS
                                    else if (elapsed >= 500L && distSq < 250f) {
                                        gestureMode = TabCardGestureMode.LONG_PRESS
                                        com.panda.browser.util.HapticsManager.performLongPress(context, hapticIntensity)
                                        onLongPress()
                                    }
                                }

                                when (gestureMode) {
                                    TabCardGestureMode.SWIPE_DISMISS -> {
                                        change.consume()
                                        val absOffset = kotlin.math.abs(deltaX)
                                        coroutineScope.launch { offsetX.snapTo(deltaX) }
                                        if (absOffset >= 160f && !hasHapticWarnedDismiss) {
                                            com.panda.browser.util.HapticsManager.performTick(context, hapticIntensity)
                                            hasHapticWarnedDismiss = true
                                        } else if (absOffset < 140f) {
                                            hasHapticWarnedDismiss = false
                                        }
                                    }
                                    TabCardGestureMode.DRAG_REORDER -> {
                                        change.consume()
                                        onDragDelta(deltaX, deltaY)
                                    }
                                    TabCardGestureMode.LONG_PRESS -> {
                                        change.consume()
                                    }
                                    TabCardGestureMode.IDLE -> {
                                        // Pending decision
                                    }
                                }
                            }
                        } finally {
                            if (gestureMode == TabCardGestureMode.DRAG_REORDER) {
                                onFinishDrag()
                            }
                            if (gestureMode != TabCardGestureMode.SWIPE_DISMISS || kotlin.math.abs(offsetX.value) < 160f) {
                                if (kotlin.math.abs(offsetX.value) > 0f) {
                                    coroutineScope.launch {
                                        offsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                                    }
                                }
                            }
                        }
                    }
                }
                .clip(RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(borderWidth, borderColor),
            colors = CardDefaults.outlinedCardColors(containerColor = containerColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Bar: Favicon/Icon, Title & Close Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (tab.isFrozen) Icons.Rounded.AcUnit else Icons.Rounded.Public,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (tab.isFrozen) MaterialTheme.colorScheme.tertiary else if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = tab.title.ifBlank { "Untitled" },
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = {
                            com.panda.browser.util.HapticsManager.performDismiss(context, hapticIntensity)
                            onClose()
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Tab",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Preview Body
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (tab.isFrozen) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.25f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Text(
                            text = host,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (tab.isFrozen) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.tertiaryContainer
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AcUnit,
                                        contentDescription = null,
                                        modifier = Modifier.size(11.dp),
                                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                    Text(
                                        text = "Frozen (0 RAM)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }
                        } else if (tab.blockedCount > 0) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shield,
                                        contentDescription = null,
                                        modifier = Modifier.size(12.dp),
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        text = "${tab.blockedCount}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }

                // Footer URL
                Text(
                    text = tab.url,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HoverActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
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
}

@Composable
private fun EmptyStateView(
    emoji: String,
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = emoji, fontSize = 48.sp)
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
