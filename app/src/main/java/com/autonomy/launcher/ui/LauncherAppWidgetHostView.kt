package com.autonomy.launcher.ui

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.util.Log
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.RemoteViews
import kotlin.math.hypot

class LauncherAppWidgetHostView(context: Context) : AppWidgetHostView(context.applicationContext) {

    private var onWidgetLongClickListener: (() -> Unit)? = null
    private var longPressRunnable: Runnable? = null
    private var downX = 0f
    private var downY = 0f
    private var isLongPressTriggered = false
    private val slop = ViewConfiguration.get(context).scaledTouchSlop
    private val longPressTimeout = ViewConfiguration.getLongPressTimeout().toLong()

    fun setOnWidgetLongClickListener(listener: () -> Unit) {
        this.onWidgetLongClickListener = listener
    }

    override fun updateAppWidget(remoteViews: RemoteViews?) {
        try {
            super.updateAppWidget(remoteViews)
        } catch (e: Exception) {
            Log.e("LauncherAppWidgetHostView", "Error updating widget $appWidgetId: ${e.message}", e)
        }
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = ev.x
                downY = ev.y
                isLongPressTriggered = false
                cancelLongPressTimer()
                val runnable = Runnable {
                    isLongPressTriggered = true
                    performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    onWidgetLongClickListener?.invoke()
                }
                longPressRunnable = runnable
                postDelayed(runnable, longPressTimeout)
            }
            MotionEvent.ACTION_MOVE -> {
                if (hypot((ev.x - downX).toDouble(), (ev.y - downY).toDouble()) > slop) {
                    cancelLongPressTimer()
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                cancelLongPressTimer()
            }
        }
        return isLongPressTriggered
    }

    override fun onTouchEvent(ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                cancelLongPressTimer()
            }
        }
        return super.onTouchEvent(ev)
    }

    override fun cancelLongPress() {
        super.cancelLongPress()
        cancelLongPressTimer()
    }

    private fun cancelLongPressTimer() {
        longPressRunnable?.let { removeCallbacks(it) }
        longPressRunnable = null
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        cancelLongPressTimer()
    }
}

class LauncherAppWidgetHost(context: Context, hostId: Int) : AppWidgetHost(context.applicationContext, hostId) {
    override fun onCreateView(
        context: Context,
        appWidgetId: Int,
        appWidgetInfo: AppWidgetProviderInfo?
    ): AppWidgetHostView {
        return LauncherAppWidgetHostView(context.applicationContext)
    }
}
