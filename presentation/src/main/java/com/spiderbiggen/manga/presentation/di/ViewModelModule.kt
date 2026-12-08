package com.spiderbiggen.manga.presentation.di

import com.spiderbiggen.manga.presentation.ui.changelog.ChangelogViewModel
import com.spiderbiggen.manga.presentation.ui.home.HomeViewModel
import com.spiderbiggen.manga.presentation.ui.library.LibraryViewModel
import com.spiderbiggen.manga.presentation.ui.main.NotificationViewModel
import com.spiderbiggen.manga.presentation.ui.main.SessionEndViewModel
import com.spiderbiggen.manga.presentation.ui.main.SyncFailureViewModel
import com.spiderbiggen.manga.presentation.ui.profile.ProfileCoversViewModel
import com.spiderbiggen.manga.presentation.ui.profile.ProfileNotices
import com.spiderbiggen.manga.presentation.ui.profile.auth.AuthViewModel
import com.spiderbiggen.manga.presentation.ui.profile.overview.ProfileOverviewViewModel
import com.spiderbiggen.manga.presentation.ui.profile.password.ChangePasswordViewModel
import com.spiderbiggen.manga.presentation.ui.profile.state.ProfileViewModel
import com.spiderbiggen.manga.presentation.ui.series.chapter.list.SeriesChapterListViewModel
import com.spiderbiggen.manga.presentation.ui.series.chapter.reader.SeriesChapterReaderViewModel
import com.spiderbiggen.manga.presentation.ui.update.UpdateNoticeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelModule = module {
    viewModelOf(::HomeViewModel)
    viewModelOf(::LibraryViewModel)
    viewModel { AuthViewModel(get(), get(), get(), get(), get(), get()) }
    viewModelOf(::ProfileOverviewViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::SessionEndViewModel)
    viewModelOf(::NotificationViewModel)
    viewModelOf(::SyncFailureViewModel)
    viewModelOf(::ProfileCoversViewModel)
    viewModel { ChangePasswordViewModel(get(), get(), get()) }
    single { ProfileNotices() }

    viewModel { params ->
        SeriesChapterListViewModel(
            navKey = params.get(),
            getOverviewChapters = get(),
            getSeries = get(),
            toggleFavorite = get(),
            updateChaptersFromRemote = get(),
            mapChapterRowData = get(),
            formatAppError = get(),
        )
    }

    viewModelOf(::UpdateNoticeViewModel)
    viewModelOf(::ChangelogViewModel)

    viewModel { params ->
        SeriesChapterReaderViewModel(
            navKey = params.get(),
            getChapter = get(),
            getSurroundingChapters = get(),
            getChapterImages = get(),
            isFavorite = get(),
            toggleFavorite = get(),
            setRead = get(),
            setReadUpToChapter = get(),
        )
    }
}
