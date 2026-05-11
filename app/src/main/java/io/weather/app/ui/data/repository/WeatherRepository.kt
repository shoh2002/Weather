package io.weather.app.data.repository

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.weather.app.API_KEY
import io.weather.app.DayForecast
import io.weather.app.ForecastResponse
import io.weather.app.HourForecast
import io.weather.app.OpenMeteoResponse
import io.weather.app.WeatherResponse
import io.weather.app.client
import java.util.Calendar

class WeatherRepository {

    suspend fun getCurrentWeather(city: String): WeatherResponse =
        client.get("https://api.openweathermap.org/data/2.5/weather") {
            parameter("q", city)
            parameter("units", "metric")
            parameter("appid", API_KEY)
            parameter("lang", "ru")
        }.body()

    suspend fun getForecast(city: String): ForecastResponse =
        client.get("https://api.openweathermap.org/data/2.5/forecast") {
            parameter("q", city)
            parameter("units", "metric")
            parameter("appid", API_KEY)
            parameter("lang", "ru")
        }.body()

    suspend fun getHourlyForecast(lat: Double, lon: Double): OpenMeteoResponse =
        client.get("https://api.open-meteo.com/v1/forecast") {
            parameter("latitude", lat)
            parameter("longitude", lon)
            parameter("hourly", "temperature_2m,weathercode")
            parameter("timezone", "auto")
            parameter("forecast_days", "2")
        }.body()

    fun buildHourlyForecast(meteo: OpenMeteoResponse): List<HourForecast> {
        val nowHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        return meteo.hourly.time
            .mapIndexed { index, timeStr ->
                HourForecast(
                    time = timeStr.substringAfter("T"),
                    temp = meteo.hourly.temperature[index],
                    iconCode = meteo.hourly.weatherCode[index]
                )
            }
            .filter { hourItem ->
                val hour = hourItem.time.substringBefore(":").toIntOrNull() ?: 0
                hour >= nowHour
            }
            .take(24)
    }


    fun buildWeekForecast(forecast: ForecastResponse): List<DayForecast> {
        val dayNames = listOf(
            "Воскресенье",
            "Понедельник",
            "Вторник",
            "Среда",
            "Четверг",
            "Пятница",
            "Суббота"
        )
        val grouped = forecast.list.groupBy { it.dtTxt.take(10) }
        return grouped.entries
            .drop(1)
            .take(5)
            .map { (dateStr, items) ->
                val parts = dateStr.split("-")
                val dayOfWeek = if (parts.size == 3) {
                    val cal = Calendar.getInstance()
                    cal.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
                    dayNames[cal.get(Calendar.DAY_OF_WEEK) - 1]
                } else dateStr
                val middleItem = items[items.size / 2]
                DayForecast(
                    date = dayOfWeek,
                    tempMax = items.maxOf { it.main.temp },
                    tempMin = items.minOf { it.main.temp },
                    description = middleItem.weather.firstOrNull()?.description ?: "",
                    iconCode = owmIconToMeteoCode(middleItem.weather.firstOrNull()?.icon ?: "")
                )
            }
    }

    // Конвертер: иконка OpenWeatherMap → числовой код для weatherIcon()
    private fun owmIconToMeteoCode(icon: String): Int = when (icon.dropLast(1)) {
        "01" -> 0          // ясно → sunny
        "02" -> 1          // малооблачно → partly cloudy
        "03" -> 2          // облачно → cloudy
        "04" -> 3          // пасмурно → overcast
        "09" -> 61         // небольшой дождь → light rain
        "10" -> 63         // дождь → rain
        "11" -> 95         // гроза → thunderstorm
        "13" -> 71         // снег → snow
        "50" -> 45         // туман → fog
        else -> 0
    }
}