package com.panda.browser.util

import android.content.Context
import android.os.Build
import android.os.CombinedVibration
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Handles tactile haptic feedback with configurable intensity levels (Off, Soft, Mild, Hard).
 */
object HapticsManager {

    enum class Intensity(val label: String) {
        OFF("Off"),
        SOFT("Soft"),
        MODERATE("Moderate"),
        HARD("Hard")
    }

    private fun getVibrator(context: Context): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    /**
     * Light tap for button clicks, switches, and tabs.
     */
    fun performTap(context: Context, intensity: Intensity) {
        if (intensity == Intensity.OFF) return
        val vibrator = getVibrator(context) ?: return
        if (!vibrator.hasVibrator()) return

        val (duration, amplitude) = when (intensity) {
            Intensity.SOFT -> 8L to 40
            Intensity.MODERATE -> 15L to 110
            Intensity.HARD -> 25L to 230
            Intensity.OFF -> return
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(duration, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(duration)
            }
        } catch (_: Exception) {}
    }

    /**
     * Distinct confirmation pulse for page load completion or action finished.
     */
    fun performSuccess(context: Context, intensity: Intensity) {
        if (intensity == Intensity.OFF) return
        val vibrator = getVibrator(context) ?: return
        if (!vibrator.hasVibrator()) return

        val (duration, amplitude) = when (intensity) {
            Intensity.SOFT -> 12L to 60
            Intensity.MODERATE -> 22L to 140
            Intensity.HARD -> 35L to 255
            Intensity.OFF -> return
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(duration, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(duration)
            }
        } catch (_: Exception) {}
    }

    /**
     * Subtle double-tap pulse for back/forward navigation.
     */
    fun performNavigation(context: Context, intensity: Intensity) {
        if (intensity == Intensity.OFF) return
        val vibrator = getVibrator(context) ?: return
        if (!vibrator.hasVibrator()) return

        val timings = when (intensity) {
            Intensity.SOFT -> longArrayOf(0, 8, 40, 8)
            Intensity.MODERATE -> longArrayOf(0, 14, 50, 14)
            Intensity.HARD -> longArrayOf(0, 22, 60, 22)
            Intensity.OFF -> return
        }
        val amplitudes = when (intensity) {
            Intensity.SOFT -> intArrayOf(0, 45, 0, 45)
            Intensity.MODERATE -> intArrayOf(0, 120, 0, 120)
            Intensity.HARD -> intArrayOf(0, 240, 0, 240)
            Intensity.OFF -> return
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(timings, -1)
            }
        } catch (_: Exception) {}
    }

    /**
     * Very sharp, subtle tick for snap-to-reorder tactile feedback.
     */
    fun performTick(context: Context, intensity: Intensity) {
        if (intensity == Intensity.OFF) return
        val vibrator = getVibrator(context) ?: return
        if (!vibrator.hasVibrator()) return

        val (duration, amplitude) = when (intensity) {
            Intensity.SOFT -> 6L to 30
            Intensity.MODERATE -> 10L to 80
            Intensity.HARD -> 16L to 180
            Intensity.OFF -> return
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
            } else {
                vibrator.vibrate(VibrationEffect.createOneShot(duration, amplitude))
            }
        } catch (_: Exception) {}
    }

    /**
     * Crisp dismiss pulse when a tab is swiped away or closed.
     */
    fun performDismiss(context: Context, intensity: Intensity) {
        if (intensity == Intensity.OFF) return
        val vibrator = getVibrator(context) ?: return
        if (!vibrator.hasVibrator()) return

        val (duration, amplitude) = when (intensity) {
            Intensity.SOFT -> 12L to 60
            Intensity.MODERATE -> 22L to 140
            Intensity.HARD -> 32L to 255
            Intensity.OFF -> return
        }
        try {
            vibrator.vibrate(VibrationEffect.createOneShot(duration, amplitude))
        } catch (_: Exception) {}
    }

    /**
     * Tactile bump when user reaches the boundary (top or bottom end of scroll).
     */
    fun performBoundary(context: Context, intensity: Intensity) {
        if (intensity == Intensity.OFF) return
        val vibrator = getVibrator(context) ?: return
        if (!vibrator.hasVibrator()) return

        val (duration, amplitude) = when (intensity) {
            Intensity.SOFT -> 8L to 45
            Intensity.MODERATE -> 14L to 100
            Intensity.HARD -> 22L to 200
            Intensity.OFF -> return
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
            } else {
                vibrator.vibrate(VibrationEffect.createOneShot(duration, amplitude))
            }
        } catch (_: Exception) {}
    }
}
