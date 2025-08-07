package org.eu.mumulhl.ciyue.next.services

import org.eu.mumulhl.ciyue.next.Database
import org.eu.mumulhl.ciyue.next.db.Dictionary

interface DictionaryRepository {
    fun selectAll(): List<Dictionary>

    fun insert(path: String, name: String)

    fun deleteById(id: Int)

    fun existWithPath(path: String): Boolean

    fun toggleDictionarySelection(id: Long)

    fun selectById(id: Long): Dictionary?
}

class DictionaryRepositoryImpl(private val database: Database) : DictionaryRepository {
    override fun selectAll(): List<Dictionary> {
        return database.dictionaryQueries.selectAll().executeAsList()
    }

    override fun insert(path: String, name: String) {
        database.dictionaryQueries.insert(path, name)
    }

    override fun deleteById(id: Int) {
        database.dictionaryQueries.deleteById(id.toLong())
    }

    override fun existWithPath(path: String): Boolean {
        try {
            database.dictionaryQueries.existWithPath(path).executeAsOne()
            return true
        } catch (e: NullPointerException) {
            return false
        }
    }

    override fun toggleDictionarySelection(id: Long) {
        database.dictionaryQueries.toggleDictionarySelection(id)
    }

    override fun selectById(id: Long): Dictionary? {
        return database.dictionaryQueries.selectById(id).executeAsOneOrNull()
    }
}
