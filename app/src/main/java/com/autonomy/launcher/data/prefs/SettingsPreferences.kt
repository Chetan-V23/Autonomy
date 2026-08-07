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
}
