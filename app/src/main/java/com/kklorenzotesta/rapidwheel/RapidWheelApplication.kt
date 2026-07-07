package com.kklorenzotesta.rapidwheel

import android.app.Application
import com.kklorenzotesta.rapidwheel.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class RapidWheelApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@RapidWheelApplication)
            modules(appModule)
        }
    }
}
