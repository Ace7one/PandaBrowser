package com.panda.browser.util

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Handles tactile haptic feedback with configurable intensity levels (Off, Soft, Mild, Hard).
 * Baseline is Android 12+ (minSdk = 31), leveraging VibratorManager and VibrationEffect directly.
 */
object HapticsManager {

    enum class Intensity(val label: String) {
        OFF("Off"),
        SOFT("Soft"),
        MODERATE("Moderate"),
        HARD("Hard")
    }

    private fun getVibrator(context: Context): Vibrator? {
        val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        return vm?.defaultVibrator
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
            vibrator.vibrate(VibrationEffect.createOneShot(duration, amplitude))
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
            vibrator.vibrate(VibrationEffect.createOneShot(duration, amplitude))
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
            vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        } catch (_: Exception) {}
    }

    /**
     * Very sharp, subtle tick for snap-to-reorder and gesture threshold tactile feedback.
     */
    fun performTick(context: Context, intensity: Intensity = Intensity.MODERATE) {
        if (intensity == Intensity.OFF) return
        val vibrator = getVibrator(context) ?: return
        if (!vibrator.hasVibrator()) return

        try {
            vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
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

        try {
            vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
        } catch (_: Exception) {}
    }

    /**
     * Tactile vibration for stationary long press (tab menu, context menu).
     */
    fun performLongPress(context: Context, intensity: Intensity) {
        if (intensity == Intensity.OFF) return
        val vibrator = getVibrator(context) ?: return
        if (!vibrator.hasVibrator()) return

        val (duration, amplitude) = when (intensity) {
            Intensity.SOFT -> 25L to 80
            Intensity.MODERATE -> 35L to 150
            Intensity.HARD -> 45L to 255
            Intensity.OFF -> return
        }
        try {
            vibrator.vibrate(VibrationEffect.createOneShot(duration, amplitude))
        } catch (_: Exception) {}
    }
}
