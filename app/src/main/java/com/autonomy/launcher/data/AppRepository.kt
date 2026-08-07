package com.autonomy.launcher.data

import android.content.Context
import android.content.pm.LauncherApps
import android.os.Process
import android.os.UserManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {

    suspend fun getInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
        val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
        val pm = context.packageManager
        val myUserHandle = Process.myUserHandle()
        val selfPackageName = context.packageName

        val profiles = userManager.userProfiles
        val appList = mutableListOf<AppInfo>()

        for (profile in profiles) {
            val activities = launcherApps.getActivityList(null, profile)
            for (activityInfo in activities) {
                val componentName = activityInfo.componentName
                val packageName = componentName.packageName
                if (packageName == selfPackageName) {
                    continue
                }
                val label = activityInfo.label.toString()
                val rawIcon = activityInfo.getIcon(0)
                val icon = if (profile != myUserHandle) {
                    pm.getUserBadgedIcon(rawIcon, profile)
                } else {
                    rawIcon
                }
                appList.add(AppInfo(packageName, label, icon, profile, componentName))
            }
        }

        appList.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })
    }
}
