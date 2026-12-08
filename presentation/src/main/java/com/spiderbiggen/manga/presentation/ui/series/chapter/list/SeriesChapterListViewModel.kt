package com.spiderbiggen.manga.presentation.ui.series.chapter.list

import androidx.lifecycle.ViewModel
import com.spiderbiggen.manga.design.components.snackbar.SnackbarData
import com.spiderbiggen.manga.domain.usecase.chapter.GetOverviewChapters
import com.spiderbiggen.manga.domain.usecase.favorite.ToggleFavorite
import com.spiderbiggen.manga.domain.usecase.remote.UpdateChaptersFromRemote
import com.spiderbiggen.manga.domain.usecase.series.GetSeries
import com.spiderbiggen.manga.presentation.extensions.defaultScope
import com.spiderbiggen.manga.presentation.extensions.launchDefault
import com.spiderbiggen.manga.presentation.extensions.suspended
import com.spiderbiggen.manga.presentation.ui.series.chapter.list.SeriesChapterScreenState.Ready
import com.spiderbiggen.manga.presentation.ui.series.chapter.list.navigation.SeriesChapterListRoute
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.yield

class SeriesChapterListViewModel(
    navKey: SeriesChapterListRoute,
    private val getOverviewChapters: GetOverviewChapters,
    private val getSeries: GetSeries,
    private val toggleFavorite: ToggleFavorite,
    private val updateChaptersFromRemote: UpdateChaptersFromRemote,
    private val mapChapterRowData: MapChapterRowData,
    private val formatAppError: FormatAppError,
) : ViewModel() {

    private val seriesId = navKey.id

    private val _isRefreshing: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

    private val _snackbarFlow = MutableSharedFlow<SnackbarData>()
    val snackbarFlow: SharedFlow<SnackbarData>
        get() = _snackbarFlow.asSharedFlow()

    val state: StateFlow<SeriesChapterScreenState> =
        screenStateFlow()
            .onStart { onStart() }
            .stateIn(
                defaultScope,
                started = SharingStarted.WhileSubscribed(500),
                initialValue = SeriesChapterScreenState.Loading,
            )

    private suspend fun onStart() = launchDefault {
        updateChapters(skipCache = false)
    }

    private fun screenStateFlow() =
        combine(
            getSeries(seriesId),
            getOverviewChapters(seriesId),
        ) { series, chapters ->
            Ready(
                title = series?.series?.title,
                isFavorite = series?.isFavorite == true,
                chapters = chapters.map { mapChapterRowData(it) }.toImmutableList(),
            )
        }

    fun onRefresh() = suspended {
        updateChapters(skipCache = true)
    }

    fun onToggleFavorite() = suspended {
        val _ = toggleFavorite(seriesId)
    }

    private suspend fun updateChapters(skipCache: Boolean) {
        _isRefreshing.emit(true)
        updateChaptersFromRemote(seriesId, skipCache = skipCache).onLeft {
            _snackbarFlow.emit(SnackbarData(formatAppError(it)))
        }
        yield()
        _isRefreshing.emit(false)
    }
}
