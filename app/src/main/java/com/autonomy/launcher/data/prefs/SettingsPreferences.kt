package com.autonomy.launcher.data.prefs

import android.content.Context
import android.content.SharedPreferences
import com.autonomy.launcher.AutonomyApplication

import com.autonomy.launcher.data.WidgetCellEntry

object SettingsPreferences {
    private const val PREF_NAME = "autonomy_settings"
    private const val KEY_TIMER_DURATION_MINUTES = "timer_duration_minutes"
    private const val KEY_WHITELISTED_PACKAGES = "whitelisted_packages"

    private val prefs: SharedPreferences by lazy {
        AutonomyApplication.instance.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun getTimerDurationMinutes(): Int {
        return prefs.getInt(KEY_TIMER_DURATION_MINUTES, 10)
    }

    fun setTimerDurationMinutes(minutes: Int) {
        prefs.edit().putInt(KEY_TIMER_DURATION_MINUTES, minutes).apply()
    }

    fun getWhitelistedPackages(): Set<String> {
        return prefs.getStringSet(KEY_WHITELISTED_PACKAGES, emptySet()) ?: emptySet()
    }

    fun setWhitelistedPackages(packages: Set<String>) {
        prefs.edit().putStringSet(KEY_WHITELISTED_PACKAGES, packages).apply()
    }

    fun getWidgetCellEntries(screenIndex: Int): List<WidgetCellEntry> {
        val raw = prefs.getString("widget_cells_$screenIndex", null)
        if (raw != null) {
            if (raw.isBlank()) return emptyList()
            return raw.split(",")
                .mapNotNull { entryStr ->
                    val parts = entryStr.trim().split(":")
                    when (parts.size) {
                        5 -> {
                            val id = parts[0].toIntOrNull() ?: return@mapNotNull null
                            val x = parts[1].toIntOrNull() ?: 0
                            val y = parts[2].toIntOrNull() ?: 0
                            val sx = parts[3].toIntOrNull() ?: 4
                            val sy = parts[4].toIntOrNull() ?: 2
                            WidgetCellEntry(id, x, y, sx, sy)
                        }
                        3 -> {
                            val id = parts[0].toIntOrNull() ?: return@mapNotNull null
                            val sx = parts[1].toIntOrNull() ?: 4
                            val sy = parts[2].toIntOrNull() ?: 2
                            WidgetCellEntry(id, 0, 0, sx, sy)
                        }
                        1 -> {
                            val id = parts[0].toIntOrNull() ?: return@mapNotNull null
                            WidgetCellEntry(id, 0, 0, 4, 2)
                        }
                        else -> null
                    }
                }
        }
        val legacy = getWidgetIds(screenIndex)
        return legacy.mapIndexed { index, id ->
            WidgetCellEntry(id = id, cellX = 0, cellY = index * 2, spanX = 4, spanY = 2)
        }
    }

    fun saveWidgetCellEntries(screenIndex: Int, entries: List<WidgetCellEntry>) {
        val raw = entries.joinToString(",") { "${it.id}:${it.cellX}:${it.cellY}:${it.spanX}:${it.spanY}" }
        prefs.edit().putString("widget_cells_$screenIndex", raw).apply()
    }

    fun addWidgetCellEntry(screenIndex: Int, entry: WidgetCellEntry) {
        val current = getWidgetCellEntries(screenIndex).toMutableList()
        val index = current.indexOfFirst { it.id == entry.id }
        if (index >= 0) {
            current[index] = entry
        } else {
            current.add(entry)
        }
        saveWidgetCellEntries(screenIndex, current)
    }

    fun removeWidgetCellEntry(screenIndex: Int, widgetId: Int) {
        val current = getWidgetCellEntries(screenIndex).filter { it.id != widgetId }
        saveWidgetCellEntries(screenIndex, current)
    }

    fun updateWidgetCellEntry(screenIndex: Int, widgetId: Int, cellX: Int, cellY: Int, spanX: Int, spanY: Int) {
        val current = getWidgetCellEntries(screenIndex).map {
            if (it.id == widgetId) {
                it.copy(cellX = cellX, cellY = cellY, spanX = spanX, spanY = spanY)
            } else {
                it
            }
        }
        saveWidgetCellEntries(screenIndex, current)
    }

    fun getWidgetIds(screenIndex: Int): List<Int> {
        val raw = prefs.getString("widget_ids_$screenIndex", "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
    }

    fun addWidgetId(screenIndex: Int, id: Int) {
        val current = getWidgetIds(screenIndex).toMutableList()
        if (!current.contains(id)) {
            current.add(id)
            prefs.edit().putString("widget_ids_$screenIndex", current.joinToString(",")).apply()
        }
    }

    fun removeWidgetId(screenIndex: Int, id: Int) {
        val current = getWidgetIds(screenIndex).toMutableList()
        if (current.remove(id)) {
            prefs.edit().putString("widget_ids_$screenIndex", current.joinToString(",")).apply()
        }
    }

    fun getQuickAccessApps(screenIndex: Int): List<String> {
        val raw = prefs.getString("quick_access_$screenIndex", "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    fun addQuickAccessApp(screenIndex: Int, componentKey: String) {
        val current = getQuickAccessApps(screenIndex).toMutableList()
        if (!current.contains(componentKey)) {
            current.add(componentKey)
            prefs.edit().putString("quick_access_$screenIndex", current.joinToString(",")).apply()
        }
    }

    fun removeQuickAccessApp(screenIndex: Int, componentKey: String) {
        val current = getQuickAccessApps(screenIndex).toMutableList()
        if (current.remove(componentKey)) {
            prefs.edit().putString("quick_access_$screenIndex", current.joinToString(",")).apply()
        }
    }
}
