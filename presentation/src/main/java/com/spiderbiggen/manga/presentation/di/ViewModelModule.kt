package com.spiderbiggen.manga.presentation.di

import com.spiderbiggen.manga.presentation.ui.changelog.ChangelogViewModel
import com.spiderbiggen.manga.presentation.ui.main.SessionEndViewModel
import com.spiderbiggen.manga.presentation.ui.manga.chapter.list.MangaChapterListViewModel
import com.spiderbiggen.manga.presentation.ui.manga.chapter.reader.MangaChapterReaderViewModel
import com.spiderbiggen.manga.presentation.ui.manga.list.MangaListViewModel
import com.spiderbiggen.manga.presentation.ui.profile.ProfileCoversViewModel
import com.spiderbiggen.manga.presentation.ui.profile.ProfileNotices
import com.spiderbiggen.manga.presentation.ui.profile.auth.AuthViewModel
import com.spiderbiggen.manga.presentation.ui.profile.overview.ProfileOverviewViewModel
import com.spiderbiggen.manga.presentation.ui.profile.password.ChangePasswordViewModel
import com.spiderbiggen.manga.presentation.ui.profile.state.ProfileViewModel
import com.spiderbiggen.manga.presentation.ui.update.UpdateNoticeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelModule = module {
    viewModelOf(::MangaListViewModel)
    viewModel { AuthViewModel(get(), get(), get(), get(), get(), get()) }
    viewModelOf(::ProfileOverviewViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::SessionEndViewModel)
    viewModelOf(::ProfileCoversViewModel)
    viewModel { ChangePasswordViewModel(get(), get(), get()) }
    single { ProfileNotices() }

    viewModel { params ->
        MangaChapterListViewModel(
            navKey = params.get(),
            getOverviewChapters = get(),
            getManga = get(),
            toggleFavorite = get(),
            updateChaptersFromRemote = get(),
            mapChapterRowData = get(),
            formatAppError = get(),
        )
    }

    viewModelOf(::UpdateNoticeViewModel)
    viewModelOf(::ChangelogViewModel)

    viewModel { params ->
        MangaChapterReaderViewModel(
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
