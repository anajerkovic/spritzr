package com.jerkovic.spritzr.ui.screens.shake

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jerkovic.spritzr.ui.components.CocktailCard
import com.jerkovic.spritzr.ui.components.SpritzrButton
import com.jerkovic.spritzr.ui.components.SpritzrTopBar
import com.jerkovic.spritzr.ui.theme.AppBackground
import com.jerkovic.spritzr.ui.theme.Dimens
import com.jerkovic.spritzr.ui.theme.PrimaryButton
import com.jerkovic.spritzr.ui.theme.TextPrimary
import com.jerkovic.spritzr.ui.theme.TextSecondary
import kotlin.math.sqrt

@Composable
fun ShakeScreen(
    onNavigateToDetail: (String) -> Unit,
    onLogoutClick: () -> Unit,
    viewModel: ShakeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var lastShakeTime by remember { mutableLongStateOf(0L) }

    // Use DisposableEffect to manage the sensor exactly as taught in the PDF
    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val sensorListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                    val x = event.values[0]
                    val y = event.values[1]
                    val z = event.values[2]

                    // Calculate magnitude: sqrt(x^2 + y^2 + z^2)
                    val magnitude = sqrt((x * x + y * y + z * z).toDouble()).toFloat()

                    // > 15f requires a deliberate, hard shake
                    if (magnitude > 15f) {
                        val now = System.currentTimeMillis()
                        // 1.5-second cooldown so one shake doesn't fire 10 times
                        if (now - lastShakeTime > 1500) {
                            lastShakeTime = now
                            viewModel.loadRandomCocktail(context)
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (accelerometer != null) {
            sensorManager.registerListener(
                sensorListener,
                accelerometer,
                SensorManager.SENSOR_DELAY_UI
            )
        }

        onDispose {
            sensorManager.unregisterListener(sensorListener)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        SpritzrTopBar(onLogoutClick = onLogoutClick)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Dimens.PaddingLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(color = PrimaryButton)
                Spacer(modifier = Modifier.height(Dimens.PaddingMedium))
                Text("Mixing it up...", color = TextSecondary)
            } else if (uiState.cocktail != null) {
                Text(
                    text = "We found a drink for you!",
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = Dimens.PaddingLarge)
                )

                CocktailCard(
                    cocktail = uiState.cocktail!!,
                    isFavorite = false,
                    onFavoriteClick = {  },
                    onClick = { onNavigateToDetail(uiState.cocktail!!.id) },
                    modifier = Modifier.width(250.dp)
                )

                Spacer(modifier = Modifier.height(Dimens.PaddingExtraLarge))

                Text(
                    text = "Don't like it? Shake again!",
                    color = TextSecondary
                )
            } else {
                Text(
                    text = "Don't know what to drink?",
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = Dimens.PaddingSmall)
                )

                Text(
                    text = "Physically shake your phone to get a random cocktail recommendation!",
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = Dimens.PaddingExtraLarge)
                )

                // Fallback button for emulators
                SpritzrButton(
                    text = "Or click here to mix!",
                    onClick = { viewModel.loadRandomCocktail(context) }
                )
            }
        }
    }
}