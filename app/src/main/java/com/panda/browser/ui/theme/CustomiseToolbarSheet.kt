package com.panda.browser.ui.theme

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HistoryToggleOff
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tab
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlin.math.roundToInt
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.panda.browser.data.BrowserSettings
import com.panda.browser.data.ToolbarAction
import com.panda.browser.data.ToolbarPosition
import com.panda.browser.util.HapticsManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomiseToolbarSheet(
    visible: Boolean,
    settings: BrowserSettings,
    onDismiss: () -> Unit
) {
    if (!visible) return

    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Build unified display list: enabled items in active order, followed by disabled items
    val allActions = remember(settings.toolbarActions.toList()) {
        val enabled = settings.toolbarActions.toList()
        val disabled = ToolbarAction.entries.filter { !enabled.contains(it) }
        enabled + disabled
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
                .fillMaxWidth()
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Customise Toolbar",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                BouncyIconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "Hold and drag the three lines ≡ to reorder actions. Toggle switches to show or hide.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Address Bar Position (Option 3 & 4)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Address Bar Position",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Choose whether the URL and tool bar sits at the bottom or top of the screen.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ToolbarPosition.entries.forEach { pos ->
                            val isSelected = settings.toolbarPosition == pos
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        HapticsManager.performTap(context, settings.hapticIntensity)
                                        settings.toolbarPosition = pos
                                        settings.saveToPreferences(context)
                                    }
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp, horizontal = 8.dp)
                                ) {
                                    Text(
                                        text = if (pos == ToolbarPosition.BOTTOM) "Bottom" else "Top",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (pos == ToolbarPosition.BOTTOM) "(thumb-friendly)" else "Classic",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            var draggedActionId by remember { mutableStateOf<String?>(null) }
            var dragStartActiveIndex by remember { mutableIntStateOf(-1) }
            var dragOffsetY by remember { mutableFloatStateOf(0f) }
            var projectedTargetIndex by remember { mutableIntStateOf(-1) }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(allActions, key = { _, action -> action.id }) { _, action ->
                    val isEnabled = settings.isToolbarActionEnabled(action)
                    val activeIndex = settings.toolbarActions.indexOf(action)
                    val isBeingDragged = draggedActionId == action.id
                    val animatedElevation by animateFloatAsState(
                        targetValue = if (isBeingDragged) 22f else 0f,
                        label = "elevation"
                    )

                    // Dynamic Material You insertion indicator bar highlighting the destination slot
                    if (draggedActionId != null && isEnabled && activeIndex == projectedTargetIndex && projectedTargetIndex != dragStartActiveIndex) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .padding(horizontal = 14.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            shadowElevation = 6.dp
                        ) {}
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .zIndex(if (isBeingDragged) 10f else 1f)
                            .graphicsLayer {
                                translationY = if (isBeingDragged) dragOffsetY else 0f
                                scaleX = if (isBeingDragged) 1.05f else 1f
                                scaleY = if (isBeingDragged) 1.05f else 1f
                                shadowElevation = animatedElevation
                            }
                            .clip(RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        border = if (isBeingDragged) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                        colors = CardDefaults.cardColors(
                            containerColor = if (isBeingDragged) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f)
                            } else if (isEnabled) {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.6f)
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                // Three horizontal lines drag handle (smooth drag without snapping)
                                if (isEnabled && activeIndex != -1) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .pointerInput(action.id, activeIndex, settings.toolbarActions.size) {
                                                detectDragGesturesAfterLongPress(
                                                    onDragStart = {
                                                        draggedActionId = action.id
                                                        dragStartActiveIndex = activeIndex
                                                        dragOffsetY = 0f
                                                        projectedTargetIndex = activeIndex
                                                        HapticsManager.performTick(context, settings.hapticIntensity)
                                                    },
                                                    onDrag = { change, dragAmount ->
                                                        change.consume()
                                                        dragOffsetY += dragAmount.y
                                                        val approxItemHeightPx = 180f
                                                        val slotDelta = (dragOffsetY / approxItemHeightPx).roundToInt()
                                                        val newTarget = (dragStartActiveIndex + slotDelta).coerceIn(0, settings.toolbarActions.size - 1)
                                                        if (newTarget != projectedTargetIndex) {
                                                            projectedTargetIndex = newTarget
                                                            HapticsManager.performTick(context, settings.hapticIntensity)
                                                        }
                                                    },
                                                    onDragEnd = {
                                                        if (dragStartActiveIndex != -1 && projectedTargetIndex != -1 && dragStartActiveIndex != projectedTargetIndex) {
                                                            settings.moveToolbarAction(dragStartActiveIndex, projectedTargetIndex)
                                                            HapticsManager.performTap(context, settings.hapticIntensity)
                                                        }
                                                        draggedActionId = null
                                                        dragStartActiveIndex = -1
                                                        dragOffsetY = 0f
                                                        projectedTargetIndex = -1
                                                    },
                                                    onDragCancel = {
                                                        draggedActionId = null
                                                        dragStartActiveIndex = -1
                                                        dragOffsetY = 0f
                                                        projectedTargetIndex = -1
                                                    }
                                                )
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DragHandle,
                                            contentDescription = "Hold and drag to reorder",
                                            tint = if (isBeingDragged) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.width(36.dp))
                                }

                                Icon(
                                    imageVector = getToolbarIcon(action),
                                    contentDescription = null,
                                    tint = if (isEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )

                                Text(
                                    text = action.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isEnabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                // Up/Down fine arrows for accessible precision reordering
                                if (isEnabled && activeIndex != -1) {
                                    if (activeIndex > 0) {
                                        BouncyIconButton(
                                            onClick = {
                                                HapticsManager.performTick(context, settings.hapticIntensity)
                                                settings.moveToolbarAction(activeIndex, activeIndex - 1)
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.KeyboardArrowUp,
                                                contentDescription = "Move up",
                                                modifier = Modifier.size(20.dp),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (activeIndex < settings.toolbarActions.size - 1) {
                                        BouncyIconButton(
                                            onClick = {
                                                HapticsManager.performTick(context, settings.hapticIntensity)
                                                settings.moveToolbarAction(activeIndex, activeIndex + 1)
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                                contentDescription = "Move down",
                                                modifier = Modifier.size(20.dp),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                Switch(
                                    checked = isEnabled,
                                    onCheckedChange = {
                                        HapticsManager.performTap(context, settings.hapticIntensity)
                                        settings.toggleToolbarAction(action)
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

private fun getToolbarIcon(action: ToolbarAction): ImageVector {
    return when (action) {
        ToolbarAction.HOME -> Icons.Rounded.Home
        ToolbarAction.BACK -> Icons.AutoMirrored.Rounded.ArrowBack
        ToolbarAction.FORWARD -> Icons.AutoMirrored.Rounded.ArrowForward
        ToolbarAction.RELOAD -> Icons.Rounded.Refresh
        ToolbarAction.BOOKMARKS -> Icons.Rounded.Bookmark
        ToolbarAction.HISTORY -> Icons.Rounded.History
        ToolbarAction.DOWNLOADS -> Icons.Rounded.Download
        ToolbarAction.DESKTOP_SITE -> Icons.Rounded.DesktopWindows
        ToolbarAction.ZOOM -> Icons.Rounded.ZoomIn
        ToolbarAction.TRANSLATE -> Icons.Rounded.Translate
        ToolbarAction.READING_MODE -> Icons.Rounded.AutoStories
        ToolbarAction.SHARE -> Icons.Rounded.Share
        ToolbarAction.TABS -> Icons.Rounded.Tab
        ToolbarAction.QUICK_TOOLS -> Icons.Rounded.MoreVert
        ToolbarAction.NEW_TAB -> Icons.Rounded.Add
        ToolbarAction.RECENT_TABS -> Icons.Rounded.HistoryToggleOff
        ToolbarAction.INSPECT_PAGE -> Icons.Rounded.BugReport
        ToolbarAction.VIEW_SOURCE -> Icons.Rounded.Code
    }
}
