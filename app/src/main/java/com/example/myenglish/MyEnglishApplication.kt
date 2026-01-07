package com.example.myenglish

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class for MyEnglish
 * Initializes Hilt dependency injection
 */
@HiltAndroidApp
class MyEnglishApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Application initialization code here
    }
}
