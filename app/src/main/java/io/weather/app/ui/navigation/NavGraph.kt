package io.weather.app.ui.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.weather.app.ui.screen.MapScreen
import io.weather.app.ui.screen.WeatherScreen
import io.weather.app.ui.viewmodel.WeatherViewModel

object Routes {
    const val WEATHER = "Погода"
    const val MAP = "Карта"
}

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    // Получаем WeatherViewModel на уровне Activity, чтобы он был ОДИН
    // для WeatherScreen и MapScreen — именно так координаты "долетят" до WeatherScreen
    val activity = LocalActivity.current as ViewModelStoreOwner
    val weatherViewModel: WeatherViewModel = viewModel(viewModelStoreOwner = activity)

    NavHost(
        navController = navController,
        startDestination = Routes.WEATHER
    ) {

        // ── Экран погоды ─────────────────────────────────────────────────
        composable(Routes.WEATHER) {
            WeatherScreen(
                onOpenMap = { navController.navigate(Routes.MAP) }
            )
        }

        // ── Экран карты ──────────────────────────────────────────────────
        composable(Routes.MAP) {
            MapScreen(
                onBack = { lat, lon ->
                    // Если координаты переданы (пользователь нажал "Выбрать"):
                    if (lat != null && lon != null) {
                        // Вызываем новый метод ViewModel — он загрузит погоду по координатам
                        weatherViewModel.searchWeatherByLocation(lat, lon)
                    }
                    // В любом случае возвращаемся на экран погоды
                    navController.popBackStack()
                }
            )
        }
    }
}