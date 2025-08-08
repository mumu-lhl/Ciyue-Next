package org.eu.mumulhl.ciyue.next.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.eu.mumulhl.ciyue.next.repositories.DictionaryRepository

class HomeViewModel(private val dictionaryRepository: DictionaryRepository) : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Pair<String, Long>>>(emptyList())
    val searchResults = _searchResults.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        if (query.isNotBlank()) {
            search(query)
        } else {
            _searchResults.value = emptyList()
        }
    }

    private fun search(query: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _searchResults.value = dictionaryRepository.search(query)
            _isLoading.value = false
        }
    }
}
