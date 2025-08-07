package org.eu.mumulhl.ciyue.next

import org.eu.mumulhl.ciyue.next.db.DatabaseDriverFactory
import org.koin.dsl.module
import org.eu.mumulhl.ciyue.next.services.DictionaryRepository
import org.eu.mumulhl.ciyue.next.services.DictionaryRepositoryImpl
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf

import org.eu.mumulhl.ciyue.next.services.DictionaryService
import org.eu.mumulhl.ciyue.next.viewModels.DictionaryManagementViewModel
import org.koin.core.module.dsl.viewModelOf

val appModule = module {
    single { DatabaseDriverFactory().createDriver() }
    single { Database(get()) }

    singleOf(::DictionaryRepositoryImpl) { bind<DictionaryRepository>() }
    singleOf(::DictionaryService)

    viewModelOf(::DictionaryManagementViewModel)
}