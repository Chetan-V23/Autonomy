package com.autonomy.launcher.ui

import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.os.Build
import android.os.Bundle
import kotlin.math.ceil

object WidgetGridHelper {

    fun getDefaultSpans(info: AppWidgetProviderInfo): Pair<Int, Int> {
        // 1. If targetCellWidth / targetCellHeight are specified (API 31+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (info.targetCellWidth > 0 && info.targetCellHeight > 0) {
                return Pair(
                    info.targetCellWidth.coerceIn(1, CellLayout.COLUMN_COUNT),
                    maxOf(1, info.targetCellHeight)
                )
            }
        }

        // 2. Use minWidth and minHeight (in DP) with ceiling to ensure the widget is never smaller than requested
        val rawSpanX = if (info.minWidth > 0) {
            ceil(info.minWidth.toFloat() / 80f).toInt().coerceIn(1, CellLayout.COLUMN_COUNT)
        } else {
            4
        }

        val rawSpanY = if (info.minHeight > 0) {
            maxOf(1, ceil(info.minHeight.toFloat() / CellLayout.CELL_HEIGHT_DP.toFloat()).toInt())
        } else {
            2
        }

        return Pair(rawSpanX, rawSpanY)
    }

    fun getMinSpans(info: AppWidgetProviderInfo): Pair<Int, Int> {
        return Pair(1, 1)
    }

    fun updateWidgetSize(
        context: Context,
        appWidgetId: Int,
        hostView: AppWidgetHostView,
        spanX: Int,
        spanY: Int,
        cellWidthPx: Int,
        cellHeightPx: Int,
        density: Float
    ) {
        val widthDp = if (density > 0 && cellWidthPx > 0) ((spanX * cellWidthPx) / density).toInt() else spanX * 80
        val heightDp = if (density > 0 && cellHeightPx > 0) ((spanY * cellHeightPx) / density).toInt() else spanY * CellLayout.CELL_HEIGHT_DP

        val options = Bundle().apply {
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, widthDp)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, heightDp)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, widthDp)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, heightDp)
        }

        try {
            if (appWidgetId != -1) {
                AppWidgetManager.getInstance(context).updateAppWidgetOptions(appWidgetId, options)
            }
            hostView.updateAppWidgetSize(options, widthDp, heightDp, widthDp, heightDp)
        } catch (e: Exception) {
            try {
                hostView.updateAppWidgetSize(Bundle(), widthDp, heightDp, widthDp, heightDp)
            } catch (e2: Exception) {
                // Ignore
            }
        }
    }
}
