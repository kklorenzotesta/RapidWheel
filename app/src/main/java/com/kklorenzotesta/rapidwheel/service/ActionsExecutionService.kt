package com.kklorenzotesta.rapidwheel.service

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import com.kklorenzotesta.rapidwheel.model.Action
import com.kklorenzotesta.rapidwheel.model.LaunchAppAction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ActionsExecutionService(
    private val application: Application,
) {
    suspend fun execute(action: Action) {
        when (action) {
            is LaunchAppAction -> executeLaunchApp(action)
        }
    }

    private suspend fun executeLaunchApp(action: LaunchAppAction) {
        val intent =
            Intent().apply {
                setComponent(ComponentName(action.packageName, action.activityName))
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        withContext(Dispatchers.Main) {
            application.startActivity(intent)
        }
    }
}
