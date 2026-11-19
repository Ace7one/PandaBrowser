package com.panda.browser.ui.theme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.panda.browser.util.HapticsManager
import kotlinx.coroutines.delay

/**
 * Animated Panda Mascot replicating the app launcher icon geometry
 * with animated wiggling ears and a periodic wink!
 */
@Composable
fun AnimatedPandaMascot(
    modifier: Modifier = Modifier,
    sizeDp: Int = 130
) {
    val infiniteTransition = rememberInfiniteTransition(label = "PandaAnimations")

    // Ear wiggling animation (ears twitch and wiggle back and forth)
    val earAngle by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "EarWiggle"
    )

    // Breathing / gentle floating bob animation
    val bobOffset by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PandaBob"
    )

    // Periodic wink animation on right eye: winks every 3.2 seconds
    val winkProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3200
                0f at 0 using LinearEasing
                0f at 2200 using LinearEasing
                1f at 2350 using FastOutSlowInEasing // Fully closed wink
                1f at 2500 using LinearEasing      // Hold wink
                0f at 2650 using FastOutSlowInEasing // Open back
                0f at 3200 using LinearEasing
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "PandaWink"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(sizeDp.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            val scale = size.minDimension / 108f
            val offsetY = bobOffset * scale

            // Colors matching ic_launcher_foreground.xml
            val earOuterColor = Color(0xFF1E2530)
            val earInnerColor = Color(0xFF475569)
            val faceColor = Color.White
            val cheekColor = Color(0xFFFFB3BA)
            val darkColor = Color(0xFF1E2530)

            // 1. Left Ear (rotates around its base at x=36, y=36)
            rotate(degrees = earAngle, pivot = Offset(36f * scale, (36f * scale) + offsetY)) {
                drawCircle(
                    color = earOuterColor,
                    radius = 10f * scale,
                    center = Offset(36f * scale, (26f * scale) + offsetY)
                )
                drawCircle(
                    color = earInnerColor,
                    radius = 5f * scale,
                    center = Offset(36f * scale, (31f * scale) + offsetY)
                )
            }

            // 2. Right Ear (rotates symmetrically around its base at x=72, y=36)
            rotate(degrees = -earAngle, pivot = Offset(72f * scale, (36f * scale) + offsetY)) {
                drawCircle(
                    color = earOuterColor,
                    radius = 10f * scale,
                    center = Offset(72f * scale, (26f * scale) + offsetY)
                )
                drawCircle(
                    color = earInnerColor,
                    radius = 5f * scale,
                    center = Offset(72f * scale, (31f * scale) + offsetY)
                )
            }

            // 3. Face Base
            drawCircle(
                color = faceColor,
                radius = 25f * scale,
                center = Offset(54f * scale, (55f * scale) + offsetY)
            )

            // Subtle outline around face for depth
            drawCircle(
                color = Color(0x15, 0x00, 0x00, 0x00),
                radius = 25f * scale,
                center = Offset(54f * scale, (55f * scale) + offsetY),
                style = Stroke(width = 1f * scale)
            )

            // 4. Soft Cheeks
            drawCircle(
                color = cheekColor,
                radius = 4.2f * scale,
                center = Offset(36f * scale, (57f * scale) + offsetY)
            )
            drawCircle(
                color = cheekColor,
                radius = 4.2f * scale,
                center = Offset(72f * scale, (57f * scale) + offsetY)
            )

            // 5. Left Eye Patch & Left Pupil (Always Open)
            drawEyePatch(
                centerX = 42f * scale,
                centerY = (51f * scale) + offsetY,
                radiusX = 6.5f * scale,
                radiusY = 8f * scale,
                tiltDegrees = -15f,
                color = darkColor
            )
            drawCircle(
                color = Color.White,
                radius = 2.2f * scale,
                center = Offset(43.5f * scale, (49.5f * scale) + offsetY)
            )
            // Left eye twinkle highlight
            drawCircle(
                color = Color.White,
                radius = 0.9f * scale,
                center = Offset(41.8f * scale, (52f * scale) + offsetY)
            )

            // 6. Right Eye Patch & Right Eye (Winks!)
            drawEyePatch(
                centerX = 66f * scale,
                centerY = (51f * scale) + offsetY,
                radiusX = 6.5f * scale,
                radiusY = 8f * scale,
                tiltDegrees = 15f,
                color = darkColor
            )

            if (winkProgress > 0.05f) {
                // Draw cute curved wink line when winking
                val winkPath = Path().apply {
                    val startX = 61.5f * scale
                    val endX = 69f * scale
                    val y = (51.5f * scale) + offsetY
                    moveTo(startX, y)
                    quadraticTo(
                        65.2f * scale,
                        y - (4.5f * scale * winkProgress),
                        endX,
                        y
                    )
                }
                drawPath(
                    path = winkPath,
                    color = Color.White,
                    style = Stroke(width = 2.2f * scale, cap = StrokeCap.Round)
                )
            } else {
                // Open Right Pupil
                drawCircle(
                    color = Color.White,
                    radius = 2.2f * scale,
                    center = Offset(64.5f * scale, (49.5f * scale) + offsetY)
                )
                // Right eye twinkle highlight
                drawCircle(
                    color = Color.White,
                    radius = 0.9f * scale,
                    center = Offset(66.2f * scale, (52f * scale) + offsetY)
                )
            }

            // 7. Cute Nose
            val nosePath = Path().apply {
                moveTo(51f * scale, (60.5f * scale) + offsetY)
                lineTo(57f * scale, (60.5f * scale) + offsetY)
                quadraticTo(
                    54f * scale,
                    (64.5f * scale) + offsetY,
                    51f * scale,
                    (60.5f * scale) + offsetY
                )
                close()
            }
            drawPath(path = nosePath, color = darkColor)
            // Nose highlight
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = 0.9f * scale,
                center = Offset(53.2f * scale, (61f * scale) + offsetY)
            )

            // 8. Cute Smile
            val smilePath = Path().apply {
                val mouthStartY = (64.2f * scale) + offsetY
                moveTo(54f * scale, mouthStartY)
                lineTo(54f * scale, mouthStartY + (2f * scale))
                moveTo(49.5f * scale, mouthStartY + (2f * scale))
                quadraticTo(
                    54f * scale,
                    mouthStartY + (5.5f * scale),
                    58.5f * scale,
                    mouthStartY + (2f * scale)
                )
            }
            drawPath(
                path = smilePath,
                color = darkColor,
                style = Stroke(width = 1.6f * scale, cap = StrokeCap.Round)
            )
        }
    }
}

/**
 * Helper to draw tilted elliptical eye patch.
 */
private fun DrawScope.drawEyePatch(
    centerX: Float,
    centerY: Float,
    radiusX: Float,
    radiusY: Float,
    tiltDegrees: Float,
    color: Color
) {
    rotate(degrees = tiltDegrees, pivot = Offset(centerX, centerY)) {
        drawOval(
            color = color,
            topLeft = Offset(centerX - radiusX, centerY - radiusY),
            size = Size(radiusX * 2f, radiusY * 2f)
        )
    }
}

/**
 * First-run Welcome / Splash Screen displayed when the app is installed for the first time.
 */
@Composable
fun WelcomeSplashScreen(
    onGettingStarted: () -> Unit
) {
    val context = LocalContext.current
    var visibleContent by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(120)
        visibleContent = true
    }

    val contentAlpha by animateFloatAsState(
        targetValue = if (visibleContent) 1f else 0f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "ContentAlpha"
    )

    val mascotTransition = rememberInfiniteTransition(label = "MascotBounceGlow")
    val bounceTranslationY by mascotTransition.animateFloat(
        initialValue = 0f,
        targetValue = -12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "BounceY"
    )
    val glowElevation by mascotTransition.animateFloat(
        initialValue = 12f,
        targetValue = 28f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Glow"
    )

    val buttonTransition = rememberInfiniteTransition(label = "ButtonPulse")
    val buttonScale by buttonTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.025f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ButtonScale"
    )

    val scrollState = rememberScrollState()

    // Saturated Material You Gradient Background
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surface,
            MaterialTheme.colorScheme.surfaceContainerHighest,
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            MaterialTheme.colorScheme.surfaceContainerHigh
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .drawVerticalScrollbar(scrollState)
                .padding(horizontal = 24.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(28.dp))

            // 1. Animated Mascot Container with playful bounce & pulsing glow
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .graphicsLayer { translationY = bounceTranslationY }
                    .size(160.dp)
                    .shadow(glowElevation.dp, CircleShape, spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
                        shape = CircleShape
                    )
            ) {
                AnimatedPandaMascot(
                    sizeDp = 140
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 2. Fading-In Welcome Message Card (Preserved text exactly)
            AnimatedVisibility(
                visible = visibleContent,
                enter = fadeIn(tween(800, delayMillis = 150)) + slideInVertically(
                    initialOffsetY = { 60 },
                    animationSpec = spring(stiffness = Spring.StiffnessLow)
                )
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f)
                    ),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Title
                        Text(
                            text = "Welcome to your new favorite way to explore the web!",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            lineHeight = 30.sp
                        )

                        // Paragraph 1 with Material You styled Panda Browser and Agnish Chatterjee
                        val p1Annotated = buildAnnotatedString {
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)) {
                                append("Panda Browser")
                            }
                            append(" was hand-built for you by ")
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)) {
                                append("Agnish Chatterjee")
                            }
                            append(" with one goal: to make the internet feel fast, quiet, and private again.")
                        }
                        Text(
                            text = p1Annotated,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 22.sp
                        )

                        // Paragraph 2
                        Text(
                            text = "Unlike the big, heavy browsers, this app is lightweight and completely stripped of corporate clutter. There are no account sign-ups, no endless setup screens, and no tracking, just a quick, focused doorway to the web. We’ve already turned on the built-in ad blocker so you can browse, watch, and search without the usual noise right from your very first tap.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 22.sp
                        )

                        // Paragraph 3
                        Text(
                            text = "You’re already good to go. Tap below to explore, eat some bamboo, and make yourself at home!",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 22.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 3. Feature Highlights (3 Compact Material 3 Cards / Rows with Material You bullets)
            AnimatedVisibility(
                visible = visibleContent,
                enter = fadeIn(tween(800, delayMillis = 260)) + slideInVertically(
                    initialOffsetY = { 50 },
                    animationSpec = spring(stiffness = Spring.StiffnessLow)
                )
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        FeatureHighlightRow(
                            bulletColor = MaterialTheme.colorScheme.primary,
                            title = "Engineered for Raw Speed",
                            description = "Tuned from the ground up with smart memory management and zero bloat so pages load fast and scroll effortlessly on any device."
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        FeatureHighlightRow(
                            bulletColor = MaterialTheme.colorScheme.secondary,
                            title = "Hardened Privacy, Pre-Armed",
                            description = "Ads, trackers, and telemetry are blocked at the network level from your very first tap. No accounts, no tracking, no compromises."
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        FeatureHighlightRow(
                            bulletColor = MaterialTheme.colorScheme.tertiary,
                            title = "Built to Stay Out of Your Way",
                            description = "A clean, distraction-free interface puts your content front and center."
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Subtle italic note
            Text(
                text = "Zero telemetry. Ready out of the box.",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 4. Big Material You Saturated "Get Started" Button (Glows & pulses gently)
            AnimatedVisibility(
                visible = visibleContent,
                enter = fadeIn(tween(600, delayMillis = 380)) + slideInVertically(
                    initialOffsetY = { 40 },
                    animationSpec = spring(stiffness = Spring.StiffnessLow)
                )
            ) {
                Button(
                    onClick = {
                        HapticsManager.performTap(context, HapticsManager.Intensity.HARD)
                        onGettingStarted()
                    },
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = buttonScale
                            scaleY = buttonScale
                        }
                        .fillMaxWidth()
                        .height(60.dp)
                        .shadow(12.dp, RoundedCornerShape(20.dp), spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Get Started",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Get Started",
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }

        // Slide-down affordance indicator slider
        AnimatedVisibility(
            visible = scrollState.value < 40 && scrollState.maxValue > 0,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Slide down to explore",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureHighlightRow(
    bulletColor: Color,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = CircleShape,
            color = bulletColor,
            modifier = Modifier
                .padding(top = 5.dp)
                .size(10.dp)
        ) {}
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 18.sp
            )
        }
    }
}
