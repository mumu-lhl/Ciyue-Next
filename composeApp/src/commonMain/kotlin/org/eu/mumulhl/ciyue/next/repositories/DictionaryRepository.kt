package org.eu.mumulhl.ciyue.next.repositories

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.eu.mumulhl.ciyue.next.MDictReader
import org.eu.mumulhl.ciyue.next.db.Dictionary
import org.eu.mumulhl.ciyue.next.services.DictionaryService

class DictionaryRepository(private val dictionaryService: DictionaryService) {
    private val _initializedDictionaries = MutableStateFlow<Map<Long, MDictReader>>(emptyMap())
    val initializedDictionaries = _initializedDictionaries.asStateFlow()

    private val serviceScope = CoroutineScope(Dispatchers.Default + Job())

    fun initializeAllSelected() {
        serviceScope.launch {
            val selectedDictionaries = dictionaryService.selectAll().filter { it.selected }
            val readers = mutableMapOf<Long, MDictReader>()
            selectedDictionaries.forEach { dictionary ->
                try {
                    val reader = MDictReader(dictionary.path)
                    reader.initDict()
                    readers[dictionary.id] = reader
                } catch (e: Exception) {
                    // TODO: Handle exceptions, e.g. by logging or notifying the user
                }
            }
            _initializedDictionaries.value = readers
        }
    }

    fun initializeDictionary(dictionary: Dictionary) {
        if (_initializedDictionaries.value.containsKey(dictionary.id)) return
        serviceScope.launch {
            try {
                val reader = MDictReader(dictionary.path)
                _initializedDictionaries.value = _initializedDictionaries.value + (dictionary.id to reader)
            } catch (e: Exception) {
                // TODO: Handle exceptions
            }
        }
    }

    fun deInitializeDictionary(id: Long) {
        if (!_initializedDictionaries.value.containsKey(id)) return
        _initializedDictionaries.value = _initializedDictionaries.value - id
    }

    fun search(query: String): List<Pair<String, Long>> {
        val results = mutableListOf<Pair<String, Long>>()
        _initializedDictionaries.value.forEach { (id, reader) ->
            val searchResults = reader.search(query, limit = 30)
            if (searchResults.isNotEmpty()) {
                results.addAll(searchResults.map { it to id })
            }
        }
        return results
    }

    suspend fun getDefinition(word: String, dictionaryId: Long): String? {
        val reader = _initializedDictionaries.value[dictionaryId]
        if (reader != null) {
            val recordOffsetInfo = reader.locate(word)
            if (recordOffsetInfo != null) {
                return reader.readOneMdx(recordOffsetInfo)
            }
        }
        return null
    }
}