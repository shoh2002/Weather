package io.weather.app.di

import android.content.Context
import io.weather.app.data.datasource.NetworkConfig
import io.weather.app.data.datasource.WeatherLocalDataSource
import io.weather.app.data.datasource.WeatherLocalDataSourceImpl
import io.weather.app.data.datasource.WeatherRemoteDataSource
import io.weather.app.data.datasource.WeatherRemoteDataSourceImpl
import io.weather.app.data.local.database.WeatherDatabase
import io.weather.app.data.repository.WeatherRepository
import io.weather.app.data.repository.WeatherRepositoryImpl

class AppModule(context: Context) {

    private val apiKey: String = "e45fc41e8957c71c8de6c3b0263fc9e3" // ← твой ключ

    // ── Сеть ───────────────────────────────────────────────
    private val httpClient by lazy {
        NetworkConfig.createHttpClient()
    }

    val remoteDataSource: WeatherRemoteDataSource by lazy {
        WeatherRemoteDataSourceImpl(
            httpClient = httpClient,
            apiKey = apiKey
        )
    }

    // ── База данных Room ────────────────────────────────────
    private val database by lazy {
        WeatherDatabase.getInstance(context)
    }

    private val searchHistoryDao by lazy { database.searchHistoryDao() }
    private val weatherCacheDao by lazy { database.weatherCacheDao() }

    // ── Локальный источник данных ───────────────────────────
    val localDataSource: WeatherLocalDataSource by lazy {
        WeatherLocalDataSourceImpl(
            searchHistoryDao = searchHistoryDao,
            weatherCacheDao = weatherCacheDao
        )
    }

    // ── Репозиторий ─────────────────────────────────────────
    val weatherRepository: WeatherRepository by lazy {
        WeatherRepositoryImpl(
            remoteDataSource = remoteDataSource,
            localDataSource = localDataSource
        )
    }
}