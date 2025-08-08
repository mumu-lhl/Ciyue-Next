package org.eu.mumulhl.ciyue.next.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.eu.mumulhl.ciyue.next.repositories.DictionaryRepository

class WordDisplayViewModel(
    private val dictionaryRepository: DictionaryRepository,
    private val word: String,
    private val dictionaryId: Long,
) : ViewModel() {

    private val _definition = MutableStateFlow<String?>(null)
    val definition = _definition.asStateFlow()

    init {
        getDefinition()
    }

    private fun getDefinition() {
        viewModelScope.launch {
            _definition.value = dictionaryRepository.getDefinition(word, dictionaryId)
        }
    }
}
