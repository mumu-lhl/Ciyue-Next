package org.eu.mumulhl.ciyue.next.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import org.adman.kmp.webview.KWebView
import org.eu.mumulhl.ciyue.next.ui.components.WebView
import org.eu.mumulhl.ciyue.next.viewModels.WordDisplayViewModel
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordDisplayScreen(
    onNavigateBack: () -> Unit,
    word: String,
    dictionaryId: Long,
    viewModel: WordDisplayViewModel = koinInject(parameters = { parametersOf(word, dictionaryId) })
) {
    val definition by viewModel.definition.collectAsState()

    Scaffold(topBar = {
        TopAppBar(title = { Text("$word's Definition") }, navigationIcon = {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Return",
                )
            }
        })
    }) {
//        WebView(
//            modifier = Modifier.fillMaxSize(),
//            htmlContent = definition,
//            dictionaryId = dictionaryId,
//        )
        KWebView(htmlContent = definition)
    }
}

