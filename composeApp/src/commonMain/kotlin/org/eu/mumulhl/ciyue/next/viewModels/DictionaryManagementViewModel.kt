package org.eu.mumulhl.ciyue.next.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.eu.mumulhl.ciyue.next.Platform
import org.eu.mumulhl.ciyue.next.repositories.DictionaryRepository


import org.eu.mumulhl.ciyue.next.db.Dictionary
import kotlinx.coroutines.flow.asStateFlow

import org.eu.mumulhl.ciyue.next.services.DictionaryService

class DictionaryManagementViewModel(
    private val dictionaryRepository: DictionaryRepository,
    private val dictionaryService: DictionaryService,
) :
    ViewModel() {
    private val _selectedFiles = MutableStateFlow<List<String>>(emptyList())
    val selectedFiles: StateFlow<List<String>> = _selectedFiles

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    private val _dictionaries = MutableStateFlow<List<Dictionary>>(emptyList())
    val dictionaries: StateFlow<List<Dictionary>> = _dictionaries.asStateFlow()

    init {
        loadDictionaries()
    }

    private fun loadDictionaries() {
        viewModelScope.launch {
            _dictionaries.value = dictionaryService.selectAll()
        }
    }


    fun onSelectFiles() {
        viewModelScope.launch {
            val files = Platform.current.selectFiles()
            _selectedFiles.value = files
            files.forEach { path ->
                addDictionary(path)
            }
        }
    }

    private fun addDictionary(path: String) {
        viewModelScope.launch {
            if (dictionaryService.existWithPath(path)) {
                _message.value = "词典 $path 已存在"
            } else {
                val name =
                    path.substringAfterLast('/').substringAfterLast('\\').dropLast(".mdx".length)
                dictionaryService.insert(path, name)
                _message.value = "词典 $name 已添加"
                loadDictionaries()
            }
        }
    }

    fun deleteDictionary(id: Int) {
        viewModelScope.launch {
            dictionaryService.deleteById(id)
            loadDictionaries()
        }
    }

    fun toggleDictionarySelection(id: Long) {
        viewModelScope.launch {
            dictionaryService.toggleDictionarySelection(id)
            val dictionary = dictionaryService.selectById(id)
            if (dictionary != null) {
                if (dictionary.selected) {
                    dictionaryRepository.initializeDictionary(dictionary)
                } else {
                    dictionaryRepository.deInitializeDictionary(id)
                }
            }
            loadDictionaries()
        }
    }
}