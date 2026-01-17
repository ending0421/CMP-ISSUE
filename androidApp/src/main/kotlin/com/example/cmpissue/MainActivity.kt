package com.example.cmpissue

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

/**
 * Main Activity for the Android application.
 *
 * This activity sets up the Compose UI by calling the shared App() composable
 * from the composeApp module.
 *
 * When running, the app will crash with MissingResourceException because
 * the compose resources from composeApp are not included in the APK assets.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            // This will crash because stringResource() in App() cannot find
            // the resources at runtime
            App()
        }
    }
}
