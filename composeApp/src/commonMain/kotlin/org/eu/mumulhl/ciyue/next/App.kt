package org.eu.mumulhl.ciyue.next

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import org.eu.mumulhl.ciyue.next.repositories.DictionaryRepository
import org.eu.mumulhl.ciyue.next.ui.navigation.Screen
import org.eu.mumulhl.ciyue.next.ui.screens.DictionaryManagementPage
import org.eu.mumulhl.ciyue.next.ui.screens.HomeScreen
import org.eu.mumulhl.ciyue.next.ui.screens.SettingsScreen
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.KoinApplication

import org.koin.compose.koinInject

import androidx.navigation.NavType
import androidx.navigation.navArgument
import org.eu.mumulhl.ciyue.next.ui.screens.WordDisplayScreen

@Composable
@Preview
fun App() {
    KoinApplication(
        application = {
            modules(appModule)
        }
    ) {
        val dictionaryRepository: DictionaryRepository = koinInject()
        dictionaryRepository.initializeAllSelected()
        MaterialTheme {
            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination

            Scaffold(
                bottomBar = {
                    if (currentDestination?.route == Screen.Home.route || currentDestination?.route == Screen.Settings.route) {
                        NavigationBar {
                            NavigationBarItem(
                                icon = {
                                    Icon(
                                        Icons.Default.Home,
                                        contentDescription = "Home"
                                    )
                                },
                                label = { Text("Home") },
                                selected = currentDestination.route == Screen.Home.route,
                                onClick = {
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(navController.graph.startDestinationId)
                                        launchSingleTop = true
                                    }
                                }
                            )
                            NavigationBarItem(
                                icon = {
                                    Icon(
                                        Icons.Default.Settings,
                                        contentDescription = "Settings"
                                    )
                                },
                                label = { Text("Settings") },
                                selected = currentDestination.route == Screen.Settings.route,
                                onClick = {
                                    navController.navigate(Screen.Settings.route) {
                                        popUpTo(navController.graph.startDestinationId)
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = Screen.Home.route,
                    modifier = Modifier.padding(innerPadding)
                ) {
                    composable(Screen.Home.route) {
                        HomeScreen(
                            onNavigateToWordDisplay = { word ->
                                navController.navigate(Screen.WordDisplay.createRoute(word))
                            }
                        )
                    }
                    composable(Screen.Settings.route) {
                        SettingsScreen(
                            onNavigateToDictionaryManagement = {
                                navController.navigate(
                                    Screen.DictionaryManagement.route
                                )
                            }
                        )
                    }
                    composable(Screen.DictionaryManagement.route) {
                        DictionaryManagementPage(onNavigateBack = { navController.popBackStack() })
                    }
                    composable(
                        Screen.WordDisplay.route,
                        arguments = listOf(
                            navArgument("word") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val word = backStackEntry.savedStateHandle.get<String>("word")
                        if (word != null) {
                            WordDisplayScreen(word)
                        }
                    }
                }
            }
        }
    }
}