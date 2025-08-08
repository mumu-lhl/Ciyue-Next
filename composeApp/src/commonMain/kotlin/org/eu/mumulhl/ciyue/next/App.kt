package org.eu.mumulhl.ciyue.next

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import org.eu.mumulhl.ciyue.next.repositories.DictionaryRepository
import org.eu.mumulhl.ciyue.next.ui.navigation.AppNavigation
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject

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
            AppNavigation(navController = navController)
        }
    }
}
