package com.example.examnest

import android.app.Application
import com.example.examnest.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class BaseClass : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@BaseClass)
            modules(appModule)
        }
    }
}