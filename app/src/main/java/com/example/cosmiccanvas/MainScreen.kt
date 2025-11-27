package com.example.cosmiccanvas

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.getValue
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.cosmiccanvas.controller.ApodController
import com.example.cosmiccanvas.ui.detail.DetailScreen
import com.example.cosmiccanvas.ui.gallery.FavoritesScreen
import com.example.cosmiccanvas.ui.gallery.GalleryScreen
import com.example.cosmiccanvas.ui.settings.SettingsScreen

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    // In a real app, use Hilt or a ViewModelFactory to inject dependencies
    // For this strict MVC/manual DI, we access via Application in ViewModel constructor
    val controller: ApodController = viewModel()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Gallery") },
                    label = { Text("Gallery") },
                    selected = currentRoute == "gallery",
                    onClick = {
                        if (currentRoute != "gallery") {
                            navController.navigate("gallery") {
                                popUpTo(navController.graph.startDestinationId)
                                launchSingleTop = true
                            }
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.DateRange, contentDescription = "Favorites") },
                    label = { Text("Favorites") },
                    selected = currentRoute == "favorites",
                    onClick = {
                        if (currentRoute != "favorites") {
                            navController.navigate("favorites") {
                                popUpTo(navController.graph.startDestinationId)
                                launchSingleTop = true
                            }
                        }
                    }
                )
                 NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                    selected = currentRoute == "settings",
                    onClick = {
                        if (currentRoute != "settings") {
                            navController.navigate("settings") {
                                popUpTo(navController.graph.startDestinationId)
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "gallery",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("gallery") {
                GalleryScreen(controller) {
                    navController.navigate("detail")
                }
            }
            composable("favorites") {
                FavoritesScreen(controller) {
                    navController.navigate("detail")
                }
            }
            composable("detail") {
                DetailScreen(controller) {
                    navController.popBackStack()
                }
            }
            composable("settings") {
                SettingsScreen(controller)
            }
        }
    }
}
