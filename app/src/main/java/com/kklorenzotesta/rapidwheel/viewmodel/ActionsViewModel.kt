package com.kklorenzotesta.rapidwheel.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kklorenzotesta.rapidwheel.model.Action
import com.kklorenzotesta.rapidwheel.model.AppInfo
import com.kklorenzotesta.rapidwheel.model.DisplayableAction
import com.kklorenzotesta.rapidwheel.model.LaunchAppAction
import com.kklorenzotesta.rapidwheel.service.ActionsExecutionService
import com.kklorenzotesta.rapidwheel.service.ActionsRendererService
import com.kklorenzotesta.rapidwheel.service.ConfigurationStorageService
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ActionsViewModel(
    private val configurationService: ConfigurationStorageService,
    actionsRendererService: ActionsRendererService,
    private val actionsExecutionService: ActionsExecutionService,
) : ViewModel() {
    val actions: StateFlow<List<Action>> =
        configurationService.actions().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val displayableActions: StateFlow<List<DisplayableAction>> =
        configurationService
            .actions()
            .map {
                it.map { action -> actionsRendererService.generateDisplayableAction(action) }
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList(),
            )

    fun addLaunchAppAction(app: AppInfo) {
        viewModelScope.launch {
            configurationService.addAction(
                LaunchAppAction(
                    packageName = app.packageName,
                    activityName = app.activityName,
                ),
            )
        }
    }

    fun removeLaunchAppAction(app: AppInfo) {
        viewModelScope.launch {
            configurationService.removeAction(
                LaunchAppAction(
                    packageName = app.packageName,
                    activityName = app.activityName,
                ),
            )
        }
    }

    fun removeAction(action: Action) {
        viewModelScope.launch {
            configurationService.removeAction(action)
        }
    }

    fun moveAction(
        action: Action,
        to: Int,
    ) {
        viewModelScope.launch {
            configurationService.moveAction(action, to)
        }
    }

    fun executeAction(action: Action) {
        viewModelScope.launch {
            actionsExecutionService.execute(action)
        }
    }
}
