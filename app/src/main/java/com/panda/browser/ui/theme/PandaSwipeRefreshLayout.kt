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
 * 1. Strict Touch-Down Top Gate: Pull-to-refresh can ONLY initiate if the page was ALREADY at
 *    scrollY == 0 at ACTION_DOWN. Continuous upward momentum scrolls overshooting the top edge
 *    are blocked from hijacking the gesture until the finger lifts.
 * 2. Raised Trigger Distance & Damping: Requires >= 145dp of physical downward pull with visual
 *    damping (~0.42) before committing. Releasing early springs back smoothly without reloading.
 * 3. Strict Vertical Angle Locking: Only claims gesture if dy > touchSlop * 2 and |dy| > 2.2 * |dx|.
 *    Diagonal swipes, horizontal carousels, and edge-back swipes never trigger refresh.
 * 4. Commit Feedback: Exactly one subtle tactile haptic tick and visual lock-in state fires when
 *    crossing the commit threshold.
 */
class PandaSwipeRefreshLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : SwipeRefreshLayout(context, attrs) {

    private val touchSlop: Int = ViewConfiguration.get(context).scaledTouchSlop
    private val density: Float = resources.displayMetrics.density

    // Touch-Down Top Gate state
    private var isTopAtDown: Boolean = false
    private var downX: Float = 0f
    private var downY: Float = 0f
    private var isGestureCaptured: Boolean = false
    private var hasFiredCommitHaptic: Boolean = false

    // Target child WebView
    var targetWebView: WebView? = null

    // Threshold in pixels (~145dp)
    private val commitThresholdPx: Float = 145f * density

    init {
        // Set higher commit distance (145dp)
        setDistanceToTriggerSync(commitThresholdPx.toInt())
    }

    override fun canChildScrollUp(): Boolean {
        val wv = targetWebView ?: (getChildAt(0) as? WebView) ?: return super.canChildScrollUp()
        return wv.canScrollVertically(-1) || wv.scrollY > 0
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        val wv = targetWebView ?: (getChildAt(0) as? WebView)

        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = ev.x
                downY = ev.y
                isGestureCaptured = false
                hasFiredCommitHaptic = false

                // 1. Strict Touch-Down Top Gate: Page MUST be at scrollY == 0 right at ACTION_DOWN
                val canScrollUp = wv?.canScrollVertically(-1) == true || (wv?.scrollY ?: 0) > 0
                isTopAtDown = !canScrollUp

                // If not at top at ACTION_DOWN, block interception for the entire duration of this gesture
                if (!isTopAtDown) {
                    return false
                }
            }

            MotionEvent.ACTION_MOVE -> {
                // If the gesture did not start at top, strictly reject interception
                if (!isTopAtDown) {
                    return false
                }

                // If webview has somehow scrolled down during movement, reject
                if (canChildScrollUp()) {
                    isTopAtDown = false
                    return false
                }

                val dx = ev.x - downX
                val dy = ev.y - downY

                // 2. Strict Vertical Angle Locking:
                // Only allow pull-down if dy > touchSlop * 2 AND |dy| > 2.2 * |dx|
                if (dy > touchSlop * 2 && dy > 2.2f * abs(dx)) {
                    isGestureCaptured = true
                } else if (abs(dx) > touchSlop || (dy < 0 && abs(dy) > touchSlop)) {
                    // Moving horizontally or upward -> release gate
                    isTopAtDown = false
                    return false
                }
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                isTopAtDown = false
                isGestureCaptured = false
                hasFiredCommitHaptic = false
            }
        }

        return if (isGestureCaptured) {
            super.onInterceptTouchEvent(ev)
        } else {
            false
        }
    }

    override fun onTouchEvent(ev: MotionEvent): Boolean {
        if (!isTopAtDown && !isGestureCaptured) {
            return false
        }

        when (ev.actionMasked) {
            MotionEvent.ACTION_MOVE -> {
                val currentPullDistance = (ev.y - downY) * 0.42f // Visual damping multiplier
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
