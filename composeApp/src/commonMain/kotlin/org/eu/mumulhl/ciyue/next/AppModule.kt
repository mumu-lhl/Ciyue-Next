package org.eu.mumulhl.ciyue.next

import org.eu.mumulhl.ciyue.next.db.DatabaseDriverFactory
import org.koin.dsl.module
import org.eu.mumulhl.ciyue.next.services.DictionaryRepository
import org.eu.mumulhl.ciyue.next.services.DictionaryRepositoryImpl
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf

val appModule = module {
    single { DatabaseDriverFactory().createDriver() }
    single { Database(get()) }

    singleOf(::DictionaryRepositoryImpl) { bind<DictionaryRepository>() }
}