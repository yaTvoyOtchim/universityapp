package com.example.universityapp

import android.app.Application
import timber.log.Timber

class UniversityApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }
}
