package com.panda.browser.util

import android.content.Context
import android.os.PerformanceHintManager
import android.os.Process
import androidx.core.content.getSystemService
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Organic Interaction-Driven CPU Clock Boost & Governor Hint Manager using Android PerformanceHintManager (API 31+).
 * Binds to the main UI/WebView thread (Process.myTid()) with an 8.33ms target duration (120Hz frame budget).
 * Boosts prime CPU cores organically during real user activity (touch down, move, fling deceleration for 2s)
 * and active page loading, naturally scaling down when the user is reading to conserve battery.
 */
object CpuBoostManager {

    private const val TARGET_FRAME_DURATION_NS = 8_333_333L // ~8.33ms (120 Hz)

    private var hintSession: PerformanceHintManager.Session? = null
    private val initialized = AtomicBoolean(false)

    @Volatile
    private var isLoading = false

    @Volatile
    private var lastUserInteractionTime = 0L

    fun initialize(context: Context) {
        if (initialized.compareAndSet(false, true)) {
            try {
                val phm = context.getSystemService<PerformanceHintManager>()
                if (phm != null) {
                    val tids = intArrayOf(Process.myTid())
                    hintSession = phm.createHintSession(tids, TARGET_FRAME_DURATION_NS)
                }
            } catch (_: Exception) {}
        }
    }

    fun onPageStarted() {
        isLoading = true
        reportWorkDurationInternal(TARGET_FRAME_DURATION_NS)
    }

    fun onPageFinished() {
        isLoading = false
    }

    fun onTouchDownOrMove() {
        lastUserInteractionTime = System.currentTimeMillis()
        reportWorkDurationInternal(TARGET_FRAME_DURATION_NS)
    }

    fun onTouchUp() {
        lastUserInteractionTime = System.currentTimeMillis()
        // 2-second tail to cover fling deceleration smoothly
        reportWorkDurationInternal(TARGET_FRAME_DURATION_NS)
    }

    fun onScroll() {
        lastUserInteractionTime = System.currentTimeMillis()
        reportWorkDurationInternal(TARGET_FRAME_DURATION_NS)
    }

    fun isBoostActive(): Boolean {
        if (isLoading) return true
        return (System.currentTimeMillis() - lastUserInteractionTime) < 2000L
    }

    private fun reportWorkDurationInternal(durationNs: Long) {
        try {
            hintSession?.reportActualWorkDuration(durationNs)
        } catch (_: Exception) {}
    }

    /**
     * Reports an actual duration to the CPU governor session if boost is currently active.
     */
    fun reportWorkDuration(actualDurationNs: Long) {
        if (isBoostActive()) {
            reportWorkDurationInternal(actualDurationNs)
        }
    }

    /**
     * Boosts CPU governor for high load events (page start, active scroll, touch).
     */
    fun boostCpu() {
        if (isBoostActive()) {
            reportWorkDurationInternal(TARGET_FRAME_DURATION_NS)
        }
    }

    fun close() {
        try {
            hintSession?.close()
        } catch (_: Exception) {}
        hintSession = null
        initialized.set(false)
        isLoading = false
        lastUserInteractionTime = 0L
    }
}
