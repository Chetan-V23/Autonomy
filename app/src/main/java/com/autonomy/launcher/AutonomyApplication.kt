package com.autonomy.launcher

import android.app.Application
import com.autonomy.launcher.data.db.AutonomyDatabase
import com.autonomy.launcher.data.db.UsageEventRepository

class AutonomyApplication : Application() {
    companion object {
        lateinit var instance: AutonomyApplication
            private set
    }

    val database: AutonomyDatabase by lazy { AutonomyDatabase.getInstance(this) }
    val repository: UsageEventRepository by lazy { UsageEventRepository(database.usageEventDao()) }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}
