package com.autonomy.launcher.ui

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetProviderInfo
import android.content.Context

object WidgetHostManager {
    const val HOST_ID = 1024
    private var appWidgetHost: AppWidgetHost? = null

    fun init(context: Context) {
        if (appWidgetHost == null) {
            appWidgetHost = LauncherAppWidgetHost(context.applicationContext, HOST_ID)
        }
    }

    fun getHost(): AppWidgetHost? = appWidgetHost

    fun startListening() {
        try {
            appWidgetHost?.startListening()
        } catch (e: Exception) {
            // Ignore if already listening or error
        }
    }

    fun stopListening() {
        try {
            appWidgetHost?.stopListening()
        } catch (e: Exception) {
            // Ignore
        }
    }

    fun allocateId(): Int {
        return appWidgetHost?.allocateAppWidgetId() ?: -1
    }

    fun deleteId(id: Int) {
        try {
            appWidgetHost?.deleteAppWidgetId(id)
        } catch (e: Exception) {
            // Ignore
        }
    }

    fun createView(context: Context, appWidgetId: Int, appWidgetInfo: AppWidgetProviderInfo): AppWidgetHostView {
        val appContext = context.applicationContext
        val view = appWidgetHost?.createView(appContext, appWidgetId, appWidgetInfo)
            ?: AppWidgetHostView(appContext).apply {
                setAppWidget(appWidgetId, appWidgetInfo)
            }
        return view
    }
}
