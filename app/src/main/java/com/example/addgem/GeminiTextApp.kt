package com.example.addgem

import android.app.Application
import com.example.addgem.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class GeminiTextApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@GeminiTextApp)
            modules(appModule)
        }
    }
}