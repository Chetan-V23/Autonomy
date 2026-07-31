package com.autonomy.launcher.ui

import android.os.Handler
import android.os.Looper
import android.view.MotionEvent

class EmergencyUnlockDetector(private val onTrigger: () -> Unit) {

    private val handler = Handler(Looper.getMainLooper())
    private var isTimerRunning = false

    private val triggerRunnable = Runnable {
        onTrigger()
        isTimerRunning = false
    }

    fun onTouchEvent(event: MotionEvent) {
        val action = event.actionMasked

        when (action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                if (event.pointerCount >= 5) {
                    if (!isTimerRunning) {
                        isTimerRunning = true
                        handler.postDelayed(triggerRunnable, 1000)
                    }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_CANCEL -> {
                val countAfterRelease = if (action == MotionEvent.ACTION_POINTER_UP) {
                    event.pointerCount - 1
                } else {
                    event.pointerCount
                }

                if (countAfterRelease < 5) {
                    cancelTimer()
                }
            }
        }
    }

    private fun cancelTimer() {
        if (isTimerRunning) {
            handler.removeCallbacks(triggerRunnable)
            isTimerRunning = false
        }
    }
}
