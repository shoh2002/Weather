package io.weather.app.di

import android.content.Context
import io.weather.app.data.datasource.NetworkConfig
import io.weather.app.data.datasource.WeatherRemoteDataSource
import io.weather.app.data.datasource.WeatherRemoteDataSourceImpl
import io.weather.app.data.repository.WeatherRepository
import io.weather.app.data.repository.WeatherRepositoryImpl


class AppModule(context: Context) {

    private val apiKey: String = "e45fc41e8957c71c8de6c3b0263fc9e3"

    private val httpClient by lazy {
        NetworkConfig.createHttpClient()
    }

    val remoteDataSource: WeatherRemoteDataSource by lazy {
        WeatherRemoteDataSourceImpl(
            httpClient = httpClient,
            apiKey = apiKey
        )
    }

    val weatherRepository: WeatherRepository by lazy {
        WeatherRepositoryImpl(remoteDataSource)
    }
}
