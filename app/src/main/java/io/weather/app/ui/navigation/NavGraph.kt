package io.weather.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.weather.app.ui.screen.MapScreen
import io.weather.app.ui.screen.WeatherScreen

// Маршруты — названия экранов для навигации
object Routes {
    const val WEATHER = "Погода"  // главный экран погоды
    const val MAP = "Карта"          // экран карты
}

@Composable
fun NavGraph() {
    // navController — это "менеджер" навигации, помнит историю экранов
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.WEATHER  // стартовый экран — погода
    ) {

        // Экран погоды
        composable(Routes.WEATHER) {
            WeatherScreen(
                // при нажатии на карту — переходим на MapScreen
                onOpenMap = { navController.navigate(Routes.MAP) }
            )
        }

        // Экран карты
        composable(Routes.MAP) {
            MapScreen(
                // при нажатии назад — возвращаемся на предыдущий экран
                onBack = { navController.popBackStack() }
            )
        }
    }
}