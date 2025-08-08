package org.eu.mumulhl.ciyue.next.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import org.eu.mumulhl.ciyue.next.ui.screens.DictionaryManagementPage
import org.eu.mumulhl.ciyue.next.ui.screens.MainScreen
import org.eu.mumulhl.ciyue.next.ui.screens.WordDisplayScreen

@Composable
fun AppNavigation(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = Screen.Main.route,
        modifier = modifier
    ) {
        composable(Screen.Main.route) {
            MainScreen(mainNavController = navController)
        }
        composable(Screen.DictionaryManagement.route) {
            DictionaryManagementPage(onNavigateBack = { navController.popBackStack() })
        }
        composable(
            Screen.WordDisplay.route,
            arguments = listOf(
                navArgument("word") { type = NavType.StringType },
                navArgument("dictionaryId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val word = backStackEntry.savedStateHandle.get<String>("word")
            val dictionaryId = backStackEntry.savedStateHandle.get<Long>("dictionaryId")
            if (word != null && dictionaryId != null) {
                WordDisplayScreen(
                    onNavigateBack = { navController.popBackStack() },
                    word = word,
                    dictionaryId = dictionaryId
                )
            }
        }
    }
}
