package com.panda.browser.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Android media-player style squiggly animated loading line that runs along the top
 * edge of the floating address pill.
 */
@Composable
fun SquigglyPillProgressBar(
    progressFraction: Float,
    isSquiggly: Boolean = true,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
    modifier: Modifier = Modifier
) {
    if (progressFraction <= 0f) return

    val infiniteTransition = rememberInfiniteTransition(label = "SquigglyWave")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "WavePhase"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
    ) {
        val totalWidth = size.width
        val activeWidth = (totalWidth * progressFraction.coerceIn(0f, 1f))

        // Subtle background track
        drawLine(
            color = trackColor,
            start = androidx.compose.ui.geometry.Offset(0f, size.height / 2),
            end = androidx.compose.ui.geometry.Offset(totalWidth, size.height / 2),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )

        if (activeWidth > 0f) {
            if (isSquiggly) {
                val path = Path()
                val amplitude = 2.dp.toPx()
                val wavelength = 24.dp.toPx()
                val centerY = size.height / 2

                var x = 0f
                val step = 3f
                path.moveTo(0f, centerY)

                while (x <= activeWidth) {
                    val angle = (x / wavelength) * (2 * PI).toFloat() - wavePhase
                    val y = centerY + amplitude * sin(angle)
                    path.lineTo(x, y)
                    x += step
                }

                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            } else {
                // Sleek straight progress line
                drawLine(
                    color = color,
                    start = androidx.compose.ui.geometry.Offset(0f, size.height / 2),
                    end = androidx.compose.ui.geometry.Offset(activeWidth, size.height / 2),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

/**
 * Play Store style circular squiggly progress indicator that wraps around a file/app icon
 * during active downloads.
 */
@Composable
fun PlayStoreSquigglyProgress(
    progressFraction: Float,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "CircularSquiggly")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "CircularPhase"
    )

    Canvas(modifier = modifier.size(52.dp)) {
        val center = androidx.compose.ui.geometry.Offset(size.width / 2, size.height / 2)
        val baseRadius = (size.minDimension / 2) - 4.dp.toPx()
        val amplitude = 1.8.dp.toPx()
        val numWaves = 10

        // Base circular background track
        drawCircle(
            color = trackColor,
            radius = baseRadius,
            center = center,
            style = Stroke(width = 2.dp.toPx())
        )

        // Active squiggly circular arc
        if (progressFraction > 0.01f) {
            val path = Path()
            val totalAngle = (2 * PI * progressFraction.coerceIn(0f, 1f)).toFloat()
            val angleStep = (PI / 60).toFloat()

            var currentAngle = 0f
            var first = true

            while (currentAngle <= totalAngle) {
                val waveOffset = amplitude * sin(currentAngle * numWaves - phase)
                val r = baseRadius + waveOffset
                // Offset by -PI/2 so progress starts at 12 o'clock
                val drawAngle = currentAngle - (PI / 2).toFloat()
                val x = center.x + r * cos(drawAngle)
                val y = center.y + r * sin(drawAngle)

                if (first) {
                    path.moveTo(x, y)
                    first = false
                } else {
                    path.lineTo(x, y)
                }
                currentAngle += angleStep
            }

            drawPath(
                path = path,
                color = color,
                style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}
