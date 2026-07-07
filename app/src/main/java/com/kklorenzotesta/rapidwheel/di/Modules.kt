package com.kklorenzotesta.rapidwheel.di

import com.kklorenzotesta.rapidwheel.service.ActionsExecutionService
import com.kklorenzotesta.rapidwheel.service.ActionsRendererService
import com.kklorenzotesta.rapidwheel.service.AppsService
import com.kklorenzotesta.rapidwheel.service.ConfigurationStorageService
import com.kklorenzotesta.rapidwheel.viewmodel.ActionsViewModel
import com.kklorenzotesta.rapidwheel.viewmodel.AppsViewModel
import org.koin.android.ext.koin.androidApplication
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule =
    module {
        single { ConfigurationStorageService(androidContext()) }
        single { AppsService(androidContext()) }
        single { ActionsRendererService(get()) }
        single { ActionsExecutionService(androidApplication()) }
        viewModel { ActionsViewModel(get(), get(), get()) }
        viewModel { AppsViewModel(get()) }
    }
