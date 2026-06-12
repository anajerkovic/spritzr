package com.jerkovic.spritzr.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.jerkovic.spritzr.ui.navigation.BottomNavItem
import com.jerkovic.spritzr.ui.theme.CardBackground
import com.jerkovic.spritzr.ui.theme.Dimens
import com.jerkovic.spritzr.ui.theme.PrimaryButton
import com.jerkovic.spritzr.ui.theme.TextSecondary

@Composable
fun SpritzrBottomBar(navController: NavController) {
    val items = listOf(
        BottomNavItem.Shake,
        BottomNavItem.Home,
        BottomNavItem.Favorites
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Row(
        modifier = Modifier
            .navigationBarsPadding()
            .padding(
                start = Dimens.PaddingMedium,
                end = Dimens.PaddingMedium,
                bottom = Dimens.PaddingMedium
            )
            .fillMaxWidth()
            .height(64.dp) // Sleek, controlled height
            .clip(RoundedCornerShape(24.dp))
            .background(CardBackground.copy(alpha = 0.75f)) // Slightly more transparent
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.15f), // Slightly brighter reflection
                shape = RoundedCornerShape(24.dp)
            ),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { item ->
            val isSelected = currentRoute == item.route
            val iconColor = if (isSelected) PrimaryButton else TextSecondary

            IconButton(
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(28.dp) // Slightly larger icons
                )
            }
        }
    }
}