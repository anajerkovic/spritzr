package com.jerkovic.spritzr.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(val route: String, val icon: ImageVector) {
    // We use Material Icons for now. WineBar is the closest standard icon to a Martini glass!
    object Shake : BottomNavItem("shake", Icons.Default.Build)
    object Home : BottomNavItem("home", Icons.Default.Home)
    object Favorites : BottomNavItem("favorites", Icons.Default.FavoriteBorder)
}