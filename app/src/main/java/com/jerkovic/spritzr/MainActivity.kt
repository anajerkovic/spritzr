package com.jerkovic.spritzr

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.jerkovic.spritzr.ui.components.SpritzrBottomBar
import com.jerkovic.spritzr.ui.navigation.BottomNavItem
import com.jerkovic.spritzr.ui.screens.detail.DetailScreen
import com.jerkovic.spritzr.ui.screens.favorites.FavoritesScreen
import com.jerkovic.spritzr.ui.screens.home.HomeScreen
import com.jerkovic.spritzr.ui.screens.login.LoginScreen
import com.jerkovic.spritzr.ui.screens.login.RegisterScreen
import com.jerkovic.spritzr.ui.screens.shake.ShakeScreen
import com.jerkovic.spritzr.ui.theme.SpritzrTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
        }
        requestPermission()
        setContent {
            SpritzrTheme {
                val navController = rememberNavController()

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val bottomBarRoutes = listOf(
                    BottomNavItem.Shake.route,
                    BottomNavItem.Home.route,
                    BottomNavItem.Favorites.route
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                ) {

                    NavHost(
                        navController = navController,
                        startDestination = "login",
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable("login") {
                            LoginScreen(
                                onLoginSuccess = {
                                    navController.navigate(BottomNavItem.Home.route) {
                                        popUpTo("login") { inclusive = true }
                                    }
                                },
                                onNavigateToRegister = {
                                    // Navigate to the register screen
                                    navController.navigate("register")
                                }
                            )
                        }

// ADD THIS NEW BLOCK RIGHT BELOW LOGIN
                        composable("register") {
                            RegisterScreen(
                                onRegisterSuccess = {
                                    // If they register successfully, take them straight to Home
                                    navController.navigate(BottomNavItem.Home.route) {
                                        // Clear the whole auth flow from the back stack
                                        popUpTo("login") { inclusive = true }
                                    }
                                },
                                onNavigateToLogin = {
                                    // If they click "Already have an account", just pop the register
                                    // screen off the stack to naturally reveal the login screen beneath it
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable(BottomNavItem.Home.route) {
                            HomeScreen(
                                { cocktailId ->
                                    navController.navigate("detail/$cocktailId")
                                }, onLogoutClick = {
                                    navController.navigate("login") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable(BottomNavItem.Shake.route) {
                            ShakeScreen(
                                onNavigateToDetail = { cocktailId ->
                                    navController.navigate("detail/$cocktailId")
                                },
                                onLogoutClick = {
                                    navController.navigate("login") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable(BottomNavItem.Favorites.route) {
                            FavoritesScreen(
                                onCocktailClick = { cocktailId ->
                                    navController.navigate("detail/$cocktailId")
                                },
                                onLogoutClick = {
                                    navController.navigate("login") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("detail/{cocktailId}") { backStackEntry ->
                            val cocktailId = backStackEntry.arguments?.getString("cocktailId")
                                ?: return@composable
                            DetailScreen(
                                cocktailId = cocktailId,
                                onBackClick = {
                                    navController.popBackStack()
                                },
                                onLogoutClick = {
                                    navController.navigate("login") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }
                    }

                    // Floating Bottom Bar overlaid on top
                    if (currentRoute in bottomBarRoutes) {
                        Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                            SpritzrBottomBar(navController = navController)
                        }
                    }
                }
            }
        }
    }

    private fun requestPermission() {
        val permissionsToRequest = mutableListOf<String>()

        // Dozvola za praćenje aktivnosti (koraci) [cite: 283]
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionsToRequest.add(Manifest.permission.ACTIVITY_RECOGNITION)
        }



        if (permissionsToRequest.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                this,
                permissionsToRequest.toTypedArray(),
                1
            )
        }
    }
}

