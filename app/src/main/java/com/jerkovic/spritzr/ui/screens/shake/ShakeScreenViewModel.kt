package com.jerkovic.spritzr.ui.screens.shake

import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jerkovic.spritzr.data.model.Cocktail
import com.jerkovic.spritzr.data.repository.CocktailRepository
import com.jerkovic.spritzr.data.repository.NetworkCocktailRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ShakeUiState(
    val isLoading: Boolean = false,
    val cocktail: Cocktail? = null,
    val error: String? = null
)

class ShakeViewModel(
    private val repository: CocktailRepository = NetworkCocktailRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ShakeUiState())
    val uiState: StateFlow<ShakeUiState> = _uiState.asStateFlow()

    fun loadRandomCocktail(context: Context) {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val randomDrink = repository.getRandomCocktail()
                _uiState.update { it.copy(isLoading = false, cocktail = randomDrink) }

                // Fulfill the assignment requirement: Send a notification!
                sendDrinkNotification(context, randomDrink.name)

            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Failed to fetch a drink.") }
            }
        }
    }

    private fun sendDrinkNotification(context: Context, drinkName: String) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create the channel for Android 8.0+ as required by the OS
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelId = "shake_channel"
            val channelName = "Drink Notifications"
            val channel = android.app.NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }

        // Build the notification using the PDF's recommended method
        val notification = NotificationCompat.Builder(context, "shake_channel")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Drink Mixed!")
            .setContentText("We found a perfect $drinkName for you.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}