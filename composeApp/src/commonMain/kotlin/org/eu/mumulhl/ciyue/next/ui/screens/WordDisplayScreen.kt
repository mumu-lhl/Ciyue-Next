package org.eu.mumulhl.ciyue.next.ui.screens

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import org.eu.mumulhl.ciyue.next.viewModels.WordDisplayViewModel
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf

@Composable
fun WordDisplayScreen(word: String, viewModel: WordDisplayViewModel = koinInject(parameters = { parametersOf(word) })) {
    val definition by viewModel.definition.collectAsState()
    Text(definition ?: "Loading...")
}
