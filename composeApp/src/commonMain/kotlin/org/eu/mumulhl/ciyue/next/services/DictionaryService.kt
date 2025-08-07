package org.eu.mumulhl.ciyue.next.services

import org.eu.mumulhl.ciyue.next.Database
import org.eu.mumulhl.ciyue.next.db.Dictionary


class DictionaryService(private val database: Database) {
    fun selectAll(): List<Dictionary> {
        return database.dictionaryQueries.selectAll().executeAsList()
    }

    fun insert(path: String, name: String) {
        database.dictionaryQueries.insert(path, name)
    }

    fun deleteById(id: Int) {
        database.dictionaryQueries.deleteById(id.toLong())
    }

    fun existWithPath(path: String): Boolean {
        return try {
            database.dictionaryQueries.existWithPath(path).executeAsOne()
            true
        } catch (_: NullPointerException) {
            false
        }
    }

    fun toggleDictionarySelection(id: Long) {
        database.dictionaryQueries.toggleDictionarySelection(id)
    }

    fun selectById(id: Long): Dictionary? {
        return database.dictionaryQueries.selectById(id).executeAsOneOrNull()
    }
}
