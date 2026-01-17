package com.example.cmpissue

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.cmpissue.resources.Res
import com.example.cmpissue.resources.button_label
import com.example.cmpissue.resources.description
import com.example.cmpissue.resources.greeting
import org.jetbrains.compose.resources.stringResource

/**
 * Main Application Composable
 *
 * This composable uses Compose Multiplatform Resources via stringResource().
 * When running on Android with AGP 9.0 + com.android.kotlin.multiplatform.library,
 * this will crash with MissingResourceException because the resources are not
 * properly packaged into the APK.
 *
 * Expected: Resources load successfully and text is displayed.
 * Actual: App crashes at runtime with:
 *   org.jetbrains.compose.resources.MissingResourceException:
 *   Missing resource with path: composeResources/com.example.cmpissue.resources/values/strings.commonMain.cvr
 */
@Composable
fun App() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // This line will cause the crash - stringResource tries to load
                // from assets/composeResources/... which doesn't exist in the APK
                Text(
                    text = stringResource(Res.string.greeting),
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(Res.string.description),
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(32.dp))

                Button(onClick = { /* No-op */ }) {
                    Text(text = stringResource(Res.string.button_label))
                }
            }
        }
    }
}
