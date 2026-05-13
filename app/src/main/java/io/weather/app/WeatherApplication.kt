package io.weather.app

import android.app.Application
import io.weather.app.di.AppModule
import timber.log.Timber

class WeatherApplication : Application() {

    lateinit var appModule: AppModule
        private set

    override fun onCreate() {
        super.onCreate()
        appModule = AppModule(this)
        Timber.plant(Timber.DebugTree())
    }
}