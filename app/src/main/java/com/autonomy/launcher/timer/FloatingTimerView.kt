package com.autonomy.launcher.timer

import android.content.Context
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.TextView
import com.autonomy.launcher.R

class FloatingTimerView(private val context: Context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var overlayView: View? = null
    private var isVisible = false

    fun show() {
        if (isVisible) return

        val inflater = LayoutInflater.from(context)
        val view = inflater.inflate(R.layout.timer_overlay, null)
        overlayView = view

        val density = context.resources.displayMetrics.density
        val marginX = (24 * density).toInt()
        val marginY = (96 * density).toInt() // bottom-24 offset matching tailwind bottom-24 right-6

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.END
            x = marginX
            y = marginY
        }

        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f

        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - initialTouchX).toInt()
                    val dy = (event.rawY - initialTouchY).toInt()
                    params.x = initialX - dx
                    params.y = initialY - dy
                    try {
                        windowManager.updateViewLayout(view, params)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    true
                }
                else -> false
            }
        }

        try {
            windowManager.addView(view, params)
            isVisible = true
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateTime(timeStr: String) {
        overlayView?.findViewById<TextView>(R.id.tvTimerOverlayText)?.text = timeStr
    }

    fun hide() {
        if (!isVisible) return
        overlayView?.let {
            try {
                windowManager.removeView(it)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        overlayView = null
        isVisible = false
    }
}
