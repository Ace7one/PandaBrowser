package com.panda.browser.ui.theme

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.webkit.WebView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.panda.browser.util.HapticsManager
import kotlin.math.abs

/**
 * PandaSwipeRefreshLayout — Precision-calibrated pull-to-refresh container for PandaBrowser.
 *
 * Implements strict gesture gating:
 * 1. Multi-Touch Pinch Guard: Strictly disabled if pointerCount > 1.
 * 2. Touch-Down Top Gate: Pull-to-refresh can ONLY initiate if scrollY == 0 at ACTION_DOWN.
 * 3. Deadzone & Trigger Threshold: 28dp deadzone, 140dp trigger threshold with ~0.45f drag multiplier.
 * 4. Strict Vertical Dominance Angle Lock: deltaY >= 2.0f * abs(deltaX). Disabled for remainder if horizontal.
 */
class PandaSwipeRefreshLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : SwipeRefreshLayout(context, attrs) {

    private val touchSlop: Int = ViewConfiguration.get(context).scaledTouchSlop
    private val density: Float = resources.displayMetrics.density

    // Touch-Down Top Gate state
    private var isTopAtDown: Boolean = false
    private var isGestureDisabledForPointer: Boolean = false
    private var downX: Float = 0f
    private var downY: Float = 0f
    private var isGestureCaptured: Boolean = false
    private var hasFiredCommitHaptic: Boolean = false

    // Target child WebView
    var targetWebView: WebView? = null

    // Deadzone (28dp) and Trigger Threshold (140dp)
    private val deadZonePx: Float = 28f * density
    private val commitThresholdPx: Float = 140f * density

    init {
        setDistanceToTriggerSync(commitThresholdPx.toInt())
    }

    override fun canChildScrollUp(): Boolean {
        val wv = targetWebView ?: (getChildAt(0) as? WebView) ?: return super.canChildScrollUp()
        return wv.canScrollVertically(-1) || wv.scrollY > 0
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        // Multi-Touch Pinch Guard: disable if pointerCount > 1
        if (ev.pointerCount > 1) {
            isTopAtDown = false
            isGestureCaptured = false
            isGestureDisabledForPointer = true
            return false
        }

        val wv = targetWebView ?: (getChildAt(0) as? WebView)

        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = ev.x
                downY = ev.y
                isGestureCaptured = false
                hasFiredCommitHaptic = false
                isGestureDisabledForPointer = false

                val canScrollUp = wv?.canScrollVertically(-1) == true || (wv?.scrollY ?: 0) > 0
                isTopAtDown = !canScrollUp

                if (!isTopAtDown) {
                    return false
                }
            }

            MotionEvent.ACTION_MOVE -> {
                if (!isTopAtDown || isGestureDisabledForPointer) {
                    return false
                }

                if (canChildScrollUp()) {
                    isTopAtDown = false
                    return false
                }

                val dx = ev.x - downX
                val dy = ev.y - downY

                // Check deadzone
                if (dy < deadZonePx && abs(dx) < touchSlop) {
                    return false
                }

                // Strict Vertical Dominance Angle Lock: dy >= 2.0f * abs(dx)
                if (dy >= deadZonePx && dy >= 2.0f * abs(dx)) {
                    isGestureCaptured = true
                } else if (abs(dx) > touchSlop || dy < -touchSlop) {
                    // Lock disabled for remainder of gesture if horizontal or upward drag occurs first
                    isGestureDisabledForPointer = true
                    isTopAtDown = false
                    return false
                }
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                isTopAtDown = false
                isGestureCaptured = false
                hasFiredCommitHaptic = false
                isGestureDisabledForPointer = false
            }
        }

        return if (isGestureCaptured) {
            super.onInterceptTouchEvent(ev)
        } else {
            false
        }
    }

    override fun onTouchEvent(ev: MotionEvent): Boolean {
        if (ev.pointerCount > 1) {
            isTopAtDown = false
            isGestureCaptured = false
            isGestureDisabledForPointer = true
            return false
        }

        if (!isTopAtDown && !isGestureCaptured) {
            return false
        }

        when (ev.actionMasked) {
            MotionEvent.ACTION_MOVE -> {
                val currentPullDistance = ((ev.y - downY) - deadZonePx).coerceAtLeast(0f) * 0.45f
                if (currentPullDistance >= commitThresholdPx && !hasFiredCommitHaptic) {
                    HapticsManager.performTick(context)
                    hasFiredCommitHaptic = true
                } else if (currentPullDistance < commitThresholdPx * 0.85f) {
                    hasFiredCommitHaptic = false
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                isTopAtDown = false
                isGestureCaptured = false
                hasFiredCommitHaptic = false
                isGestureDisabledForPointer = false
                if (ev.actionMasked == MotionEvent.ACTION_UP) {
                    performClick()
                }
            }
        }

        return super.onTouchEvent(ev)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
