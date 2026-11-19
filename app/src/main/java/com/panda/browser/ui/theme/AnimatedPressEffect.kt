package com.panda.browser.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Produces an animated gradient glow border around any pill container upon press or continuous selection.
 */
fun Modifier.glowBorder(
    primaryColor: Color = Color.Unspecified,
    secondaryColor: Color = Color.Unspecified,
    cornerRadius: Dp = 20.dp,
    strokeWidth: Dp = 2.5.dp,
    isActive: Boolean = false
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pColor = if (primaryColor != Color.Unspecified) primaryColor else MaterialTheme.colorScheme.primary
    val sColor = if (secondaryColor != Color.Unspecified) secondaryColor else MaterialTheme.colorScheme.tertiary

    val glowAlpha by animateFloatAsState(
        targetValue = if (isPressed || isActive) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "GlowAlpha"
    )

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "GlowScale"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .drawWithContent {
            drawContent()
            if (glowAlpha > 0.01f) {
                // Outer vibrant gradient aura
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            pColor.copy(alpha = 0.55f * glowAlpha),
                            sColor.copy(alpha = 0.45f * glowAlpha),
                            pColor.copy(alpha = 0.2f * glowAlpha)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    ),
                    cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
                    size = size,
                    style = Stroke(width = strokeWidth.toPx() * 2.2f)
                )

                // Crisp multi-tone gradient highlight rim
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            pColor.copy(alpha = 0.95f * glowAlpha),
                            sColor.copy(alpha = 0.85f * glowAlpha)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    ),
                    cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
                    size = size,
                    style = Stroke(width = strokeWidth.toPx())
                )
            }
        }
}

/**
 * Clickable modifier that wraps an item in an animated dual-tone gradient glow on tap.
 */
fun Modifier.bouncyClick(
    enabled: Boolean = true,
    primaryColor: Color = Color.Unspecified,
    secondaryColor: Color = Color.Unspecified,
    cornerRadius: Dp = 16.dp,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pColor = if (primaryColor != Color.Unspecified) primaryColor else MaterialTheme.colorScheme.primary
    val sColor = if (secondaryColor != Color.Unspecified) secondaryColor else MaterialTheme.colorScheme.tertiary

    val glowAlpha by animateFloatAsState(
        targetValue = if (isPressed && enabled) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "BouncyGlowAlpha"
    )

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.95f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "BouncyScale"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .drawWithContent {
            drawContent()
            if (glowAlpha > 0.01f) {
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            pColor.copy(alpha = 0.5f * glowAlpha),
                            sColor.copy(alpha = 0.4f * glowAlpha),
                            pColor.copy(alpha = 0.15f * glowAlpha)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    ),
                    cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
                    size = size,
                    style = Stroke(width = 4.dp.toPx())
                )

                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            pColor.copy(alpha = 0.9f * glowAlpha),
                            sColor.copy(alpha = 0.8f * glowAlpha)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    ),
                    cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
                    size = size,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * IconButton with radiant circular gradient glow animation on press.
 */
@Composable
fun BouncyIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primaryColor: Color = MaterialTheme.colorScheme.primary,
    secondaryColor: Color = MaterialTheme.colorScheme.tertiary,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val jumpOffsetY by animateFloatAsState(
        targetValue = if (isPressed && enabled) -8f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "ButtonJumpY"
    )

    val glowAlpha by animateFloatAsState(
        targetValue = if (isPressed && enabled) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "ButtonGlowAlpha"
    )

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "ButtonGlowScale"
    )

    IconButton(
        onClick = onClick,
        modifier = modifier
            .graphicsLayer {
                translationY = jumpOffsetY
                scaleX = scale
                scaleY = scale
            }
            .drawWithContent {
                drawContent()
                if (glowAlpha > 0.01f) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                primaryColor.copy(alpha = 0.5f * glowAlpha),
                                secondaryColor.copy(alpha = 0.6f * glowAlpha),
                                primaryColor.copy(alpha = 0.2f * glowAlpha),
                                secondaryColor.copy(alpha = 0.5f * glowAlpha)
                            )
                        ),
                        radius = size.minDimension / 1.15f
                    )
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                primaryColor.copy(alpha = 0.85f * glowAlpha),
                                secondaryColor.copy(alpha = 0.85f * glowAlpha)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, size.height)
                        ),
                        radius = size.minDimension / 2.2f,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            },
        enabled = enabled,
        interactionSource = interactionSource,
        content = content
    )
}

/**
 * Subtle liquid-translucent progress fill that sweeps smoothly inside the address pill.
 * Features a high-transparency radiant gradient fill with a crisp leading wave edge.
 */
@Composable
fun Modifier.addressBarFillProgress(
    progressFraction: Float,
    isLoading: Boolean,
    fillColor: Color = MaterialTheme.colorScheme.primary,
    accentColor: Color = MaterialTheme.colorScheme.tertiary,
    cornerRadius: Dp = 22.dp
): Modifier = composed {
    val fillAlpha by animateFloatAsState(
        targetValue = if (isLoading) 1f else 0f,
        animationSpec = if (isLoading) tween(durationMillis = 150) else tween(durationMillis = 350, delayMillis = 260),
        label = "FillAlpha"
    )

    this.drawWithContent {
        drawContent()

        if (fillAlpha > 0.01f) {
            val currentFillWidth = size.width * progressFraction.coerceIn(0.04f, 1f)

            // High-transparency gradient liquid body inside the pill
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        fillColor.copy(alpha = 0.16f * fillAlpha),
                        accentColor.copy(alpha = 0.25f * fillAlpha),
                        fillColor.copy(alpha = 0.32f * fillAlpha)
                    ),
                    startX = 0f,
                    endX = currentFillWidth
                ),
                cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
                size = Size(currentFillWidth, size.height)
            )

            // Crisp radiant leading-edge gradient highlight
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        accentColor.copy(alpha = 0.50f * fillAlpha),
                        fillColor.copy(alpha = 0.90f * fillAlpha)
                    ),
                    startX = (currentFillWidth - 28.dp.toPx()).coerceAtLeast(0f),
                    endX = currentFillWidth
                ),
                cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
                size = Size(currentFillWidth, size.height),
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}

/**
 * Renders a lightweight, smooth vertical scrollbar that follows Material Theme colors
 * and visually indicates position and scroll depth.
 */
fun Modifier.drawVerticalScrollbar(
    scrollState: ScrollState,
    color: Color = Color.Unspecified,
    width: Dp = 6.dp,
    paddingEnd: Dp = 4.dp
): Modifier = composed {
    val barColor = if (color != Color.Unspecified) color else MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    this.drawWithContent {
        drawContent()
        val totalLength = scrollState.maxValue.toFloat()
        if (totalLength > 0f) {
            val viewportLength = size.height
            val totalContentHeight = totalLength + viewportLength
            // Sleek, compact thumb size that stays indicator-sized rather than giant
            val thumbHeight = (viewportLength * (viewportLength / totalContentHeight)).coerceIn(36.dp.toPx(), 72.dp.toPx())
            val thumbOffset = (scrollState.value.toFloat() / totalLength) * (viewportLength - thumbHeight)

            drawRoundRect(
                color = barColor,
                topLeft = Offset(size.width - width.toPx() - paddingEnd.toPx(), thumbOffset),
                size = Size(width.toPx(), thumbHeight),
                cornerRadius = CornerRadius(width.toPx() / 2, width.toPx() / 2)
            )
        }
    }
}

/**
 * Renders a matching smooth vertical scrollbar for LazyColumn / LazyListState lists.
 */
fun Modifier.drawVerticalScrollbar(
    lazyListState: LazyListState,
    color: Color = Color.Unspecified,
    width: Dp = 6.dp,
    paddingEnd: Dp = 4.dp
): Modifier = composed {
    val barColor = if (color != Color.Unspecified) color else MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    this.drawWithContent {
        drawContent()
        val layoutInfo = lazyListState.layoutInfo
        val totalItems = layoutInfo.totalItemsCount
        val visibleItems = layoutInfo.visibleItemsInfo
        if (totalItems > 1 && visibleItems.isNotEmpty()) {
            val firstItem = visibleItems.first()
            val lastItem = visibleItems.last()

            // Check if all items fit comfortably in viewport without scrolling
            val isAllVisible = firstItem.index == 0 && lastItem.index == totalItems - 1 &&
                    (lastItem.offset + lastItem.size - firstItem.offset) <= size.height

            if (!isAllVisible) {
                val viewportHeight = size.height
                val itemsSpan = (lastItem.index - firstItem.index + 1).coerceAtLeast(1)
                val pixelSpan = (lastItem.offset + lastItem.size - firstItem.offset).toFloat().coerceAtLeast(1f)
                val avgItemHeight = pixelSpan / itemsSpan.toFloat()
                val totalEstimatedHeight = (avgItemHeight * totalItems).coerceAtLeast(viewportHeight + 1f)

                val currentScrollY = (firstItem.index.toFloat() * avgItemHeight) - firstItem.offset.toFloat()
                val maxScrollY = (totalEstimatedHeight - viewportHeight).coerceAtLeast(1f)
                val scrollProgress = (currentScrollY / maxScrollY).coerceIn(0f, 1f)

                val thumbHeight = (viewportHeight * (viewportHeight / totalEstimatedHeight)).coerceIn(36.dp.toPx(), 72.dp.toPx())
                val thumbOffset = scrollProgress * (viewportHeight - thumbHeight)

                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(size.width - width.toPx() - paddingEnd.toPx(), thumbOffset),
                    size = Size(width.toPx(), thumbHeight),
                    cornerRadius = CornerRadius(width.toPx() / 2, width.toPx() / 2)
                )
            }
        }
    }
}
