package com.kklorenzotesta.rapidwheel.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kklorenzotesta.rapidwheel.model.AppInfo
import com.kklorenzotesta.rapidwheel.service.AppsService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AppsViewModel(
    private val service: AppsService,
) : ViewModel() {
    val apps: StateFlow<List<AppInfo>>
        field = MutableStateFlow(emptyList())

    val loading: StateFlow<Boolean>
        field = MutableStateFlow(false)

    init {
        refreshApps()
    }

    fun refreshApps() {
        if (!loading.value) {
            viewModelScope.launch {
                loading.value = true
                apps.value = service.listApps()
                loading.value = false
            }
        }
    }
}
