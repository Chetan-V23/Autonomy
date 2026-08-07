package com.autonomy.launcher.data

import android.content.ComponentName
import android.graphics.drawable.Drawable
import android.os.UserHandle

class AppInfo(
    val packageName: String,
    val label: String,
    val icon: Drawable,
    val userHandle: UserHandle,
    val componentName: ComponentName
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as AppInfo

        if (componentName != other.componentName) return false
        if (userHandle != other.userHandle) return false

        return true
    }

    override fun hashCode(): Int {
        var result = componentName.hashCode()
        result = 31 * result + userHandle.hashCode()
        return result
    }
}
