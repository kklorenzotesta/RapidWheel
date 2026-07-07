package com.kklorenzotesta.rapidwheel.model

import android.graphics.drawable.Drawable

data class AppInfo(
    val packageName: String,
    val activityName: String,
    val name: String,
    val icon: (suspend () -> Drawable)?,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is AppInfo) return false
        return packageName == other.packageName && activityName == other.activityName
    }

    override fun hashCode(): Int = packageName.hashCode()
}
