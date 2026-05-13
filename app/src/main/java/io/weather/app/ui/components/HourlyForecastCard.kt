package io.weather.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.weather.app.R
import io.weather.app.data.model.domain.HourForecast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HourlyForecastCard(hours: List<HourForecast>) {

    val todayDate = remember {
        SimpleDateFormat("d MMMM", Locale("ru")).format(Date())
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {

        Surface(
            shape = MaterialTheme.shapes.medium,
            color = Black.copy(alpha = 0.25f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Сегодня",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontSize = 16.sp
                    )
                    Text(
                        text = todayDate,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    hours.forEach { hour -> HourItem(hour = hour) }
                }
            }
        }
    }
}


@Composable
fun TodayDateDisplay() {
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
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Image(
            imageVector = weatherIcon(hour.iconCode),
            contentDescription = null,
            modifier = Modifier.size(40.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "${String.format("%.0f", hour.temp)}°",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = Color.White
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
        80, 81, 82 -> R.drawable.rain_drop
        95 -> R.drawable.thunderstorm
        else -> R.drawable.sunny
    }
    return ImageVector.vectorResource(res)
}