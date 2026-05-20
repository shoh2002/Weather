package io.weather.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.weather.app.ui.screen.MapScreen
import io.weather.app.ui.screen.WeatherScreen

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "weather"
    ) {
        composable("weather") {
            WeatherScreen(
                onOpenMap = { navController.navigate("map") }
            )
        }

        composable("map") {
            MapScreen(
                onBack = { lat, lon ->
                    navController.popBackStack()
                }
            )
        }
    }
}