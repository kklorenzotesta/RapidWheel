package com.kklorenzotesta.rapidwheel.service

import android.graphics.drawable.Drawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import com.kklorenzotesta.rapidwheel.model.Action
import com.kklorenzotesta.rapidwheel.model.DisplayableAction
import com.kklorenzotesta.rapidwheel.model.LaunchAppAction

class ActionsRendererService(
    private val appsService: AppsService,
) {
    suspend fun generateDisplayableAction(action: Action): DisplayableAction =
        when (action) {
            is LaunchAppAction -> {
                DisplayableAction(
                    action = action,
                    name =
                        try {
                            appsService.getName(action.packageName, action.activityName)
                        } catch (_: Exception) {
                            appsService.getCachedName(action.packageName)?.let { "Not Found! ($it)" }
                                ?: "Not Found (${action.packageName})"
                        },
                    painterGenerator = @Composable {
                        val context = LocalContext.current
                        var drawable by remember { mutableStateOf<Drawable?>(null) }
                        LaunchedEffect(Unit) {
                            drawable =
                                try {
                                    appsService.getIcon(action.packageName, action.activityName)
                                } catch (_: Exception) {
                                    context.packageManager.getApplicationIcon(context.packageName)
                                }
                        }
                        rememberDrawablePainter(drawable)
                    },
                )
            }
        }
}
