package com.panda.browser.util

import android.content.Context
import android.os.PerformanceHintManager
import android.os.Process
import androidx.core.content.getSystemService
import java.util.concurrent.atomic.AtomicBoolean

/**
 * CPU Clock Boost & Governor Hint Manager using Android PerformanceHintManager (API 31+).
 * Binds to the main UI/WebView thread (Process.myTid()) with an 8.33ms target duration (120Hz frame budget).
 * Boosts prime CPU cores immediately during page loading and active touch scrolling.
 */
object CpuBoostManager {

    private const val TARGET_FRAME_DURATION_NS = 8_333_333L // ~8.33ms (120 Hz)

    private var hintSession: PerformanceHintManager.Session? = null
    private val initialized = AtomicBoolean(false)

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

    /**
     * Reports an actual duration to the CPU governor session.
     * When heavy operations occur (page load, touch scroll), signaling duration keeps the governor on prime frequencies.
     */
    fun reportWorkDuration(actualDurationNs: Long) {
        try {
            hintSession?.reportActualWorkDuration(actualDurationNs)
        } catch (_: Exception) {}
    }

    /**
     * Boosts CPU governor for high load events (page start, active scroll, benchmark running).
     */
    fun boostCpu() {
        // Reporting an intentional 8.33ms duration keeps the governor active in the highest performance p-state
        reportWorkDuration(TARGET_FRAME_DURATION_NS)
    }

    fun close() {
        try {
            hintSession?.close()
        } catch (_: Exception) {}
        hintSession = null
        initialized.set(false)
    }
}
