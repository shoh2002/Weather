package io.weather.app.ui.screen

import android.annotation.SuppressLint
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import io.weather.app.WeatherApplication
import io.weather.app.ui.components.HourlyForecastCard
import io.weather.app.ui.components.WeatherCard
import io.weather.app.ui.components.WeatherTopBar
import io.weather.app.ui.components.WeekForecastCard
import io.weather.app.ui.viewmodel.WeatherViewModel
import io.weather.app.ui.viewmodel.WeatherViewModelFactory

@SuppressLint("RestrictedApi")
@Composable
fun WeatherScreen(
    onOpenMap: () -> Unit,
) {    // Получаем Activity как ViewModelStoreOwner — VM живёт на уровне Activity,
    // поэтому WeatherScreen и MapScreen разделяют один экземпляр
    val activity = LocalActivity.current as ViewModelStoreOwner

    // Фабрика берёт репозиторий из AppModule (ручной DI)
    val factory = WeatherViewModelFactory(
        repository = (activity as androidx.activity.ComponentActivity)
            .application
            .let { it as WeatherApplication }
            .appModule
            .weatherRepository
    )

    val viewModel: WeatherViewModel = viewModel(
        viewModelStoreOwner = activity,
        factory = factory
    )

    val uiState by viewModel.uiState.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var showSearch by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF08244F),
                        Color(0xFF134CB5),
                        Color(0xFF0B42AB)
                    )
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // ── Топ-бар: карта | город | поиск ──
            item {
                WeatherTopBar(
                    cityName = if (uiState.hasData) uiState.cityName else "Поиск города",
                    onOpenMap = onOpenMap,
                    onOpenSearch = { showSearch = true }
                )
            }

            // ── Ошибка ──
            if (uiState.errorMessage.isNotEmpty()) {
                item {
                    Text(
                        text = uiState.errorMessage,
                        color = Color(0xFFFF6B6B),
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                    )
                }
            }

            // ── Загрузка ──
            if (uiState.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }
            }

            // ── Карточка погоды ──
            if (uiState.hasData) {
                item {
                    WeatherCard(
                        name = uiState.cityName,
                        temp = uiState.temp,
                        feelsLike = uiState.feelsLike,
                        tempMin = uiState.tempMin,
                        tempMax = uiState.tempMax,
                        humidity = uiState.humidity,
                        windSpeed = uiState.windSpeed,
                        description = uiState.description,
                        iconCode = uiState.iconCode,
                        precipitation = uiState.precipitation,
                    )
                }

                // ── Почасовой прогноз ──
                if (uiState.hourlyForecast.isNotEmpty()) {
                    item {
                        HourlyForecastCard(hours = uiState.hourlyForecast)
                    }
                }

                // ── Недельный прогноз ──
                if (uiState.weekForecast.isNotEmpty()) {
                    item {
                        WeekForecastCard(days = uiState.weekForecast)
                    }
                }
            }

            // ── Заглушка если данных нет ──
            if (!uiState.hasData && !uiState.isLoading && uiState.errorMessage.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 80.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Введите название города\nчтобы узнать погоду",
                            color = Color.White.copy(alpha = 0.6f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }

        // ── Поиск поверх всего ──
        if (showSearch) {
            SearchScreen(onBackClick = { showSearch = false })
        }
    }
}

