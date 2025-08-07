package org.eu.mumulhl.ciyue.next.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Settings : Screen("settings")
    object DictionaryManagement : Screen("dictionary_management")
}
