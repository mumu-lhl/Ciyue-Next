package org.eu.mumulhl.ciyue.next.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import org.eu.mumulhl.ciyue.next.services.DictionaryRepository
import org.eu.mumulhl.ciyue.next.viewModels.DictionaryManagementViewModel
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DictionaryManagementPage(
    onNavigateBack: () -> Unit,
    repository: DictionaryRepository = koinInject(),
) {
    val viewModel = viewModel { DictionaryManagementViewModel(repository) }
    val dictionaries by viewModel.dictionaries.collectAsState()
    val message by viewModel.message.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(message) {
        message?.let {
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = it, actionLabel = "Dismiss"
                )
            }
        }
    }

    Scaffold(topBar = {
        TopAppBar(title = { Text("词典管理") }, navigationIcon = {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "返回"
                )
            }
        })
    }, snackbarHost = { SnackbarHost(snackbarHostState) }, floatingActionButton = {
        Button(onClick = { viewModel.onSelectFiles() }) {
            Text("Select Files")
        }
    }) {
        LazyColumn(modifier = Modifier.padding(it)) {
            items(dictionaries) { dictionary ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp, horizontal = 8.dp)
                        .clickable {
                            viewModel.toggleDictionarySelection(dictionary.id)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Checkbox(
                            checked = dictionary.selected,
                            onCheckedChange = { viewModel.toggleDictionarySelection(dictionary.id) }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = dictionary.name)
                        }
                        IconButton(onClick = { viewModel.deleteDictionary(dictionary.id.toInt()) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                }
            }
        }
    }
}
