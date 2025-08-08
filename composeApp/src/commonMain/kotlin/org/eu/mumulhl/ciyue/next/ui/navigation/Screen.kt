package org.eu.mumulhl.ciyue.next.ui.navigation

sealed class Screen(val route: String) {
    object Main : Screen("main")
    object Home : Screen("home")
    object Settings : Screen("settings")
    object DictionaryManagement : Screen("dictionary_management")
    object WordDisplay : Screen("word_display/{word}") {
        fun createRoute(word: String) = "word_display/$word"
    }
}
