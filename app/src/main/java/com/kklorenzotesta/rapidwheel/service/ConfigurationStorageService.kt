package com.kklorenzotesta.rapidwheel.service

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import com.kklorenzotesta.rapidwheel.model.Action
import com.kklorenzotesta.rapidwheel.model.Configuration
import com.kklorenzotesta.rapidwheel.model.ConfigurationSerializer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.min

private val Context.configurationDataStore: DataStore<Configuration> by dataStore(
    fileName = "configuration.json",
    serializer = ConfigurationSerializer,
)

class ConfigurationStorageService(
    private val context: Context,
) {
    fun actions(): Flow<List<Action>> = context.configurationDataStore.data.map { it.actions }

    suspend fun addAction(action: Action) {
        context.configurationDataStore.updateData { it.copy(actions = it.actions + action) }
    }

    suspend fun removeAction(action: Action) {
        context.configurationDataStore.updateData { it.copy(actions = it.actions - action) }
    }

    suspend fun moveAction(
        action: Action,
        toIndex: Int,
    ) {
        context.configurationDataStore.updateData {
            it.copy(
                actions =
                    it.actions
                        .toMutableList()
                        .apply {
                            remove(action)
                            add(min(toIndex, size), action)
                        }.toList(),
            )
        }
    }
}
