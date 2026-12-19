package com.tallyon.app

import android.app.Application
import com.tallyon.app.app.di.initKoin
import org.koin.android.ext.koin.androidContext

class TallyonApp: Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@TallyonApp)
        }
    }
}