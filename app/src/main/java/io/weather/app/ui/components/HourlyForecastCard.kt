package io.weather.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.weather.app.HourForecast
import io.weather.app.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HourlyForecastCard(hours: List<HourForecast>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = "Сегодня",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)

        )
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                hours.forEach { hour -> HourItem(hour = hour) }
            }
        }
    }
}


@Composable
fun TodayDateDisplay() {

    val currentDate = LocalDate.now()

    val formatter = DateTimeFormatter.ofPattern("d MMMM", Locale("ru"))
    val formattedDate = currentDate.format(formatter)


    Text(text = "Сегодня: $formattedDate")
}




@Composable
private fun HourItem(hour: HourForecast) {
    Column(
        modifier = Modifier
            .widthIn(min = 56.dp)
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = hour.time,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Image(

            imageVector = weatherIcon(hour.iconCode),
            contentDescription = null, modifier = Modifier.size(40.dp)
        )

        Text(
            text = "${String.format("%.0f", hour.temp)}°",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun weatherIcon(code: Int): ImageVector {
    val res = when (code) {
        0 -> R.drawable.sunny
        1, 2, 3 -> R.drawable.cloudy
        45, 48 -> R.drawable.fug
        51, 53, 55 -> R.drawable.sun_cloud_rain
        61, 63, 65 -> R.drawable.light_rain
        71, 73, 75 -> R.drawable.snow
        80, 81, 82 -> R.drawable.rain_drop // heavy rain
        95 -> R.drawable.thunderstorm
        else -> R.drawable.sunny
    }
    return ImageVector.vectorResource(res)
}
