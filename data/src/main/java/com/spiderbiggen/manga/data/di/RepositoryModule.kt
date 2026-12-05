package com.spiderbiggen.manga.data.di

import com.spiderbiggen.manga.data.source.local.preferences.AppUpdatePreferences
import com.spiderbiggen.manga.data.source.local.preferences.AppUpdateStore
import com.spiderbiggen.manga.data.source.local.preferences.MangaFilterPreferences
import com.spiderbiggen.manga.data.source.local.preferences.appUpdateDataStore
import com.spiderbiggen.manga.data.source.local.preferences.mangaListDataStore
import com.spiderbiggen.manga.data.source.local.repository.AuthenticationRepository
import com.spiderbiggen.manga.data.source.local.repository.AuthenticationStore
import com.spiderbiggen.manga.data.source.local.repository.ChapterRepository
import com.spiderbiggen.manga.data.source.local.repository.FavoritesRepository
import com.spiderbiggen.manga.data.source.local.repository.ReadRepository
import com.spiderbiggen.manga.data.source.local.repository.SeriesRepository
import com.spiderbiggen.manga.data.source.local.repository.SynchronizationStore
import com.spiderbiggen.manga.data.usecase.auth.SessionEndFlag
import com.spiderbiggen.manga.domain.usecase.auth.SessionEndNotice
import com.spiderbiggen.manga.domain.usecase.manga.MangaFilterSettings
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.binds
import org.koin.dsl.module

val repositoryModule = module {
    singleOf(::AuthenticationRepository) binds
        arrayOf(AuthenticationStore::class, SynchronizationStore::class)
    singleOf(::SessionEndFlag) bind SessionEndNotice::class
    single<AppUpdateStore> { AppUpdatePreferences(androidContext().appUpdateDataStore) }
    single<MangaFilterSettings> { MangaFilterPreferences(androidContext().mangaListDataStore) }
    singleOf(::FavoritesRepository)
    singleOf(::ReadRepository)
    singleOf(::SeriesRepository)
    singleOf(::ChapterRepository)
}
