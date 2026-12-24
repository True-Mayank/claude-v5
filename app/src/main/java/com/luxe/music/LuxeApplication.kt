package com.luxe.music

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class LuxeApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Initialize logging, crash reporting, etc.
        com.luxe.music.util.Logger.init(this)
    }
}