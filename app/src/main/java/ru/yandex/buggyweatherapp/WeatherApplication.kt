package ru.yandex.buggyweatherapp

import android.app.Application
import android.content.Context

/** Holds the application context. */
class WeatherApplication : Application() {
    
    
    /** Holds the shared application context. */
    companion object {
        lateinit var appContext: Context
            private set
    }
    
    /** Stores the application context. */
    override fun onCreate() {
        super.onCreate()
        
        
        appContext = this
    }
}
