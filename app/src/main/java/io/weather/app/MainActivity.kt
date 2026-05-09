package io.weather.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.google.android.libraries.places.api.Places
import io.weather.app.ui.screen.MapScreen
import io.weather.app.ui.screen.WeatherScreen
import io.weather.app.ui.theme.WeatherAppTheme
import io.weather.app.util.ManifestUtils

//class MainActivity : ComponentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//        setContent {
//            WeatherAppTheme {
//                var showMap by rememberSaveable { mutableStateOf(false) }
//                if (showMap) {
//                    MapScreen()
//                } else {
//                    WeatherScreen(onOpenMap = { showMap = true })
//                }
//            }
//        }
//    }
//}
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Retrieve the API key from the manifest file
        val apiKey = ManifestUtils.getApiKeyFromManifest(this)
        // Initialize the Places API with the retrieved API key
        if (!Places.isInitialized() && apiKey != null) {
            Places.initialize(applicationContext, apiKey)
        }

        enableEdgeToEdge()

        setContent {
            WeatherAppTheme {

                var showMap by rememberSaveable { mutableStateOf(false) }

                if (showMap) {
                    MapScreen()
                } else {
                    WeatherScreen(onOpenMap = { showMap = true })
                }
            }
        }
    }
}