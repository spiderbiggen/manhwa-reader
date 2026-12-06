package com.spiderbiggen.manga.presentation.ui.series.chapter.list.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.presentation.ui.series.chapter.list.ChapterListScreen
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Serializable data class SeriesChapterListRoute(val id: SeriesId) : NavKey

fun NavBackStack<NavKey>.navigateToSeriesChapterList(id: SeriesId) {
    add(SeriesChapterListRoute(id))
}

fun EntryProviderScope<NavKey>.seriesChapterListDestination(
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    onChapterClick: (SeriesId, ChapterId) -> Unit,
) {
    entry<SeriesChapterListRoute> { key ->
        ChapterListScreen(
            viewModel = koinViewModel(parameters = { parametersOf(key) }),
            snackbarHostState = snackbarHostState,
            onBackClick = onBackClick,
            onChapterClick = { onChapterClick(key.id, it) },
        )
    }
}
