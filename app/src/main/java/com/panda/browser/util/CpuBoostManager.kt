package com.panda.browser.util

import android.content.Context
import android.os.PerformanceHintManager
import android.os.Process
import androidx.core.content.getSystemService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Organic Interaction-Driven CPU Clock Boost & Governor Hint Manager using Android PerformanceHintManager (API 31+).
 * Binds to the main UI/WebView thread (Process.myTid()) with an 8.33ms target duration (120Hz frame budget).
 * Keeps the Energy-Aware Scheduler (EAS) governor actively prioritizing prime performance cores
 * while the browser is in the foreground, and automatically releases when backgrounded.
 */
object CpuBoostManager {

    private const val TARGET_FRAME_DURATION_NS = 8_333_333L // ~8.33ms (120 Hz)
    private const val OVER_BUDGET_DURATION_NS = 14_000_000L // 14ms (signals high workload to scheduler)

    private var hintSession: PerformanceHintManager.Session? = null
    private val initialized = AtomicBoolean(false)
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var boostJob: Job? = null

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
        startBoostLoop()
    }

    fun onResume() {
        startBoostLoop()
    }

    fun onPause() {
        stopBoostLoop()
    }

    private fun startBoostLoop() {
        boostJob?.cancel()
        boostJob = scope.launch {
            while (isActive) {
                reportWorkDurationInternal(OVER_BUDGET_DURATION_NS)
                delay(250) // Signal every 250ms to keep governor on high performance cores
            }
        }
    }

    private fun stopBoostLoop() {
        boostJob?.cancel()
        boostJob = null
    }

    fun onPageStarted() {
        isLoading = true
        reportWorkDurationInternal(OVER_BUDGET_DURATION_NS)
    }

    fun onPageFinished() {
        isLoading = false
    }

    fun onTouchDownOrMove() {
        lastUserInteractionTime = System.currentTimeMillis()
        reportWorkDurationInternal(OVER_BUDGET_DURATION_NS)
    }

    fun onTouchUp() {
        lastUserInteractionTime = System.currentTimeMillis()
        reportWorkDurationInternal(OVER_BUDGET_DURATION_NS)
    }

    fun onScroll() {
        lastUserInteractionTime = System.currentTimeMillis()
        reportWorkDurationInternal(OVER_BUDGET_DURATION_NS)
    }

    fun isBoostActive(): Boolean = true

    private fun reportWorkDurationInternal(durationNs: Long) {
        try {
            hintSession?.reportActualWorkDuration(durationNs)
        } catch (_: Exception) {}
    }

    /**
     * Reports an actual duration to the CPU governor session if boost is currently active.
     */
    fun reportWorkDuration(actualDurationNs: Long) {
        reportWorkDurationInternal(actualDurationNs)
    }

    /**
     * Boosts CPU governor for high load events (page start, active scroll, touch).
     */
    fun boostCpu() {
        reportWorkDurationInternal(OVER_BUDGET_DURATION_NS)
    }

    fun close() {
        stopBoostLoop()
        try {
            hintSession?.close()
        } catch (_: Exception) {}
        hintSession = null
        initialized.set(false)
        isLoading = false
        lastUserInteractionTime = 0L
    }
}
