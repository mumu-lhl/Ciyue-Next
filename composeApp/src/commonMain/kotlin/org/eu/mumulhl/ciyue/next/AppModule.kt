package org.eu.mumulhl.ciyue.next

import org.eu.mumulhl.ciyue.next.db.DatabaseDriverFactory
import org.koin.dsl.module
import org.eu.mumulhl.ciyue.next.repositories.DictionaryRepository
import org.eu.mumulhl.ciyue.next.services.DictionaryService
import org.koin.core.module.dsl.singleOf
import org.eu.mumulhl.ciyue.next.viewModels.DictionaryManagementViewModel
import org.koin.core.module.dsl.viewModelOf
import org.eu.mumulhl.ciyue.next.viewModels.HomeViewModel
import org.eu.mumulhl.ciyue.next.viewModels.WordDisplayViewModel
import org.koin.core.module.dsl.viewModel

val appModule = module {
    single { DatabaseDriverFactory().createDriver() }
    single { Database(get()) }

    singleOf(::DictionaryService)
    singleOf(::DictionaryRepository)

    viewModelOf(::DictionaryManagementViewModel)
    viewModelOf(::HomeViewModel)
    viewModel { (word: String, dictionaryId: Long) -> WordDisplayViewModel(get(), word, dictionaryId) }
}
