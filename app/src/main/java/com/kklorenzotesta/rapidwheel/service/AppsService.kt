package com.kklorenzotesta.rapidwheel.service

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import androidx.core.content.edit
import com.kklorenzotesta.rapidwheel.R
import com.kklorenzotesta.rapidwheel.model.AppInfo
import com.kklorenzotesta.rapidwheel.model.LaunchAppAction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppsService(
    private val context: Context,
) {
    private fun nameCachePreferences() =
        context.getSharedPreferences(
            context.getString(R.string.app_name_cache_preference_file_key),
            Context.MODE_PRIVATE,
        )

    suspend fun listApps(): List<AppInfo> =
        withContext(Dispatchers.IO) {
            val intent =
                Intent(Intent.ACTION_MAIN, null).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                }
            context.packageManager
                .queryIntentActivities(intent, PackageManager.MATCH_ALL)
                .filter { app ->
                    (app.activityInfo.flags and ApplicationInfo.FLAG_SYSTEM) == 0 || (app.activityInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
                }.map {
                    AppInfo(
                        packageName = it.activityInfo.packageName,
                        activityName = it.activityInfo.name,
                        name = it.loadLabel(context.packageManager).toString(),
                        icon = { withContext(Dispatchers.IO) { it.loadIcon(context.packageManager) } },
                    )
                }.sortedBy(AppInfo::name)
        }

    suspend fun getIcon(
        packageName: String,
        activityName: String,
    ): Drawable =
        withContext(Dispatchers.IO) {
            context.packageManager
                .getActivityInfo(ComponentName(packageName, activityName), 0)
                .loadIcon(context.packageManager)
        }

    suspend fun getName(
        packageName: String,
        activityName: String,
    ): String =
        withContext(Dispatchers.IO) {
            context.packageManager
                .getActivityInfo(ComponentName(packageName, activityName), 0)
                .loadLabel(context.packageManager)
                .toString()
                .also { name ->
                    launch {
                        nameCachePreferences().edit {
                            putString(packageName, name)
                        }
                    }
                }
        }

    fun getCachedName(packageName: String): String? = nameCachePreferences().getString(packageName, null)
}
