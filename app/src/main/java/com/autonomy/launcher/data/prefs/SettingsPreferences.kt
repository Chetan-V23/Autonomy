package com.autonomy.launcher.data.prefs

import android.content.Context
import android.content.SharedPreferences
import com.autonomy.launcher.AutonomyApplication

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
