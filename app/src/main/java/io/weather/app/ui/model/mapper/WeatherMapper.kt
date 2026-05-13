package io.weather.app.data.model.mapper

import io.weather.app.data.model.domain.CurrentWeather
import io.weather.app.data.model.domain.DayForecast
import io.weather.app.data.model.domain.HourForecast
import io.weather.app.data.model.remote.ForecastResponseDto
import io.weather.app.data.model.remote.OpenMeteoResponseDto
import io.weather.app.data.model.remote.WeatherResponseDto
import java.util.Calendar


object WeatherMapper {

    fun toCurrentWeather(dto: WeatherResponseDto): CurrentWeather = CurrentWeather(
        cityName = dto.name,
        lat = dto.coord.lat,
        lon = dto.coord.lon,
        temp = dto.main.temp,
        feelsLike = dto.main.feelsLike,
        tempMin = dto.main.tempMin,
        tempMax = dto.main.tempMax,
        humidity = dto.main.humidity,
        windSpeed = dto.wind.speed,
        description = dto.weather.firstOrNull()?.description ?: "",
        iconCode = dto.weather.firstOrNull()?.icon ?: ""
    )

    fun toHourlyForecast(dto: OpenMeteoResponseDto, nowHour: Int): List<HourForecast> =
        dto.hourly.time
            .mapIndexed { index, timeStr ->
                HourForecast(
                    time = timeStr.substringAfter("T"),
                    temp = dto.hourly.temperature[index],
                    iconCode = dto.hourly.weatherCode[index]
                )
            }
            .filter { hourItem ->
                val hour = hourItem.time.substringBefore(":").toIntOrNull() ?: 0
                hour >= nowHour
            }
            .take(24)

    fun toWeekForecast(dto: ForecastResponseDto): List<DayForecast> {
        val dayNames = listOf(
            "Воскресенье", "Понедельник", "Вторник",
            "Среда", "Четверг", "Пятница", "Суббота"
        )
        val grouped = dto.list.groupBy { it.dtTxt.take(10) }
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

    fun extractPrecipitation(dto: ForecastResponseDto): Int =
        ((dto.list.firstOrNull()?.pop ?: 0.0) * 100).toInt()

    // Конвертирует строковый код иконки OWM ("01d", "10n" и т.д.)
    // в числовой код Open-Meteo для единой функции weatherIcon()
    private fun owmIconToMeteoCode(icon: String): Int = when (icon.dropLast(1)) {
        "01" -> 0
        "02" -> 1
        "03" -> 2
        "04" -> 3
        "09" -> 61
        "10" -> 63
        "11" -> 95
        "13" -> 71
        "50" -> 45
        else -> 0
    }
}
