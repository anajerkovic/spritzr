package com.jerkovic.spritzr.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// We map our custom colors to the Material 3 standard slots.
// Since the app is dark-themed by design, we use darkColorScheme.
private val SpritzrColorScheme = darkColorScheme(
    primary = PrimaryButton,
    background = AppBackground,
    surface = CardBackground,
    onPrimary = TextPrimary,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun SpritzrTheme(
    darkTheme: Boolean = isSystemInDarkTheme(), // We leave this here for standard signature
    content: @Composable () -> Unit
) {
    // Force our custom color scheme regardless of system settings
    val colorScheme = SpritzrColorScheme

    // This block colors the system status bar at the top of the phone
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Ensure icons in the status bar stay white
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}