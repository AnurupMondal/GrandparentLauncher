package com.family.grandparentlauncher.view

import android.content.Context
import android.graphics.Rect
import android.os.Build
import android.util.Log
import android.view.*
import android.view.GestureDetector.SimpleOnGestureListener
import android.view.WindowManager

class StatusBarBlockerView(context: Context) : ViewGroup(context) {

    interface BlockadeCallback {
        fun onMultipleAttemptsDetected()
    }

    var blockadeCallback: BlockadeCallback? = null

    private var touchCount = 0
    private val expandedTouchArea = Rect()
    private var isExpandedMode = false
    private lateinit var gestureDetector: GestureDetector
    private var statusBarHeight = 0

    init {
        // Make sure the view doesn't interfere with other UI
        setBackgroundColor(android.graphics.Color.TRANSPARENT)
        // Ensure it's focusable to receive touch events
        isFocusable = true
        isFocusableInTouchMode = true
        // Prevent other views from gaining focus
        isClickable = true
        isLongClickable = true
        // Set high elevation to stay on top
        elevation = 9999f
        // Ensure hardware acceleration
        setLayerType(LAYER_TYPE_HARDWARE, null)

        // Initialize gesture detector to catch swipe gestures
        gestureDetector = GestureDetector(context, BlockerGestureListener())

        // Get status bar height
        statusBarHeight = getStatusBarHeight()
    }

    private fun getStatusBarHeight(): Int {
        val resourceId = resources.getIdentifier("status_bar_height", "dimen", "android")
        return if (resourceId > 0) {
            resources.getDimensionPixelSize(resourceId)
        } else {
            (24 * resources.displayMetrics.density).toInt() // Fallback: 24dp
        }
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        // Set the touch area for this status bar overlay
        expandedTouchArea.set(0, 0, r - l, b - t)
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        val x = ev.x.toInt()
        val y = ev.y.toInt()

        // Since this view now only covers the status bar area, all touches here are in the status bar
        // Always block touches in this view (status bar area)
        touchCount++
        val actionName = getActionName(ev.action)

        Log.w(TAG, "🚨 STATUS BAR ATTACK BLOCKED! #$touchCount at ($x,$y) - $actionName")

        // If this is a second attempt, go into aggressive mode and notify callback
        if (touchCount >= 2 && !isExpandedMode) {
            isExpandedMode = true
            Log.e(TAG, "🚨🚨 AGGRESSIVE MODE ACTIVATED - Double attack detected!")
            blockadeCallback?.onMultipleAttemptsDetected()
        }

        // Let gesture detector also process this
        gestureDetector.onTouchEvent(ev)

        // Modify the event to prevent any processing
        ev.action = MotionEvent.ACTION_CANCEL
        return true
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        // Since this view only covers the status bar area, all touches here should be blocked
        val x = event.x.toInt()
        val y = event.y.toInt()

        touchCount++
        val actionName = getActionName(event.action)
        Log.e(TAG, "🚨🚨 EMERGENCY BLOCK: Touch #$touchCount ($actionName) FORCE CONSUMED")

        // Process gesture
        gestureDetector.onTouchEvent(event)

        // Always cancel the event
        event.action = MotionEvent.ACTION_CANCEL
        return true
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        // Since this view only covers the status bar area, all touches here should be blocked
        val x = ev.x.toInt()
        val y = ev.y.toInt()

        val modeText = if (isExpandedMode) " (EXPANDED MODE)" else ""
        Log.w(TAG, "🚨 DISPATCH LEVEL BLOCK$modeText: (${x},${y})")
        gestureDetector.onTouchEvent(ev)
        ev.action = MotionEvent.ACTION_CANCEL
        return true
    }

    override fun onWindowFocusChanged(hasWindowFocus: Boolean) {
        super.onWindowFocusChanged(hasWindowFocus)
        if (hasWindowFocus) {
            // Re-establish our dominance when we regain focus
            bringToFront()
            requestFocus()
            Log.d(TAG, "Window focus regained - blocker dominance re-established")
        }
    }

    private fun getActionName(action: Int): String {
        return when (action) {
            MotionEvent.ACTION_DOWN -> "DOWN"
            MotionEvent.ACTION_UP -> "UP"
            MotionEvent.ACTION_MOVE -> "MOVE"
            MotionEvent.ACTION_CANCEL -> "CANCEL"
            MotionEvent.ACTION_OUTSIDE -> "OUTSIDE"
            MotionEvent.ACTION_POINTER_DOWN -> "POINTER_DOWN"
            MotionEvent.ACTION_POINTER_UP -> "POINTER_UP"
            else -> "UNKNOWN($action)"
        }
    }

    fun resetTouchCount() {
        touchCount = 0
        isExpandedMode = false
        Log.d(TAG, "Touch count reset")
    }

    private inner class BlockerGestureListener : SimpleOnGestureListener() {
        override fun onDown(e: MotionEvent): Boolean {
            Log.w(TAG, "🚨 GESTURE: onDown detected at (${e.x}, ${e.y})")
            return true
        }

        override fun onFling(
            e1: MotionEvent?,
            e2: MotionEvent,
            velocityX: Float,
            velocityY: Float
        ): Boolean {
            if (e1 != null) {
                val deltaY = e2.y - e1.y
                if (deltaY > 50 && Math.abs(velocityY) > 100) { // Swipe down gesture
                    Log.e(TAG, "🚨🚨 SWIPE DOWN GESTURE BLOCKED! deltaY=$deltaY, velocity=$velocityY")
                    return true
                }
            }
            return false
        }

        override fun onScroll(
            e1: MotionEvent?,
            e2: MotionEvent,
            distanceX: Float,
            distanceY: Float
        ): Boolean {
            if (e1 != null && e2.y > e1.y) { // Scrolling down
                Log.w(TAG, "🚨 SCROLL DOWN DETECTED: distanceY=$distanceY")
                return true
            }
            return false
        }
    }

    companion object {
        private const val TAG = "StatusBarBlocker"
    }
}
