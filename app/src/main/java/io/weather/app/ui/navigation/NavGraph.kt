package io.weather.app.ui.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.weather.app.WeatherApplication
import io.weather.app.ui.screen.MapScreen
import io.weather.app.ui.screen.WeatherScreen
import io.weather.app.ui.viewmodel.WeatherViewModel
import io.weather.app.ui.viewmodel.WeatherViewModelFactory

object Routes {
    const val WEATHER = "Погода"
    const val MAP = "Карта"
}

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    // Получаем Activity как ViewModelStoreOwner — VM живёт на уровне Activity,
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

    val weatherViewModel: WeatherViewModel = viewModel(
        viewModelStoreOwner = activity,
        factory = factory
    )

    NavHost(
        navController = navController,
        startDestination = Routes.WEATHER
    ) {

        composable(Routes.WEATHER) {
            WeatherScreen(
                onOpenMap = { navController.navigate(Routes.MAP) }
            )
        }

        composable(Routes.MAP) {
            MapScreen(
                onBack = { lat, lon ->
                    if (lat != null && lon != null) {
                        weatherViewModel.searchWeatherByLocation(lat, lon)
                    }
                    navController.popBackStack()
                }
            )
        }
    }
}