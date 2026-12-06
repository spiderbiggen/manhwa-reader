package com.spiderbiggen.manga.presentation.ui.series.list

import androidx.lifecycle.ViewModel
import com.spiderbiggen.manga.design.components.snackbar.SnackbarData
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.series.SeriesFilter
import com.spiderbiggen.manga.domain.usecase.favorite.ToggleFavorite
import com.spiderbiggen.manga.domain.usecase.remote.UpdateStateFromRemote
import com.spiderbiggen.manga.domain.usecase.series.GetOverviewSeries
import com.spiderbiggen.manga.domain.usecase.series.SeriesFilterSettings
import com.spiderbiggen.manga.presentation.extensions.defaultScope
import com.spiderbiggen.manga.presentation.extensions.launchDefault
import com.spiderbiggen.manga.presentation.extensions.suspended
import com.spiderbiggen.manga.presentation.ui.series.list.model.SeriesScreenData
import com.spiderbiggen.manga.presentation.ui.series.list.model.SeriesScreenState
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toPersistentSet
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.yield
import kotlinx.datetime.TimeZone

class SeriesListViewModel(
    private val getOverviewSeries: GetOverviewSeries,
    private val mapSeriesListViewData: MapSeriesListViewData,
    private val toggleFavorite: ToggleFavorite,
    private val updateStateFromRemote: UpdateStateFromRemote,
    private val formatAppError: FormatAppError,
    private val filterSettings: SeriesFilterSettings,
) : ViewModel() {

    private val _isRefreshing: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

    private val _snackbarFlow = MutableSharedFlow<SnackbarData>()
    val snackbarFlow: SharedFlow<SnackbarData>
        get() = _snackbarFlow.asSharedFlow()

    val state: StateFlow<SeriesScreenData> =
        screenStateFlow()
            .onStart { onStart() }
            .stateIn(
                defaultScope,
                started = SharingStarted.WhileSubscribed(500),
                initialValue = SeriesScreenData(),
            )

    private suspend fun onStart() = launchDefault {
        updateSeries(skipCache = false)
    }

    private fun screenStateFlow() =
        combine(
            getOverviewSeries(),
            filterSettings.active.map { it.toPersistentSet() },
        ) { series, activeFilters ->
            val timeZone = TimeZone.currentSystemDefault()
            val viewData =
                series
                    .asSequence()
                    .filter { series -> activeFilters.all { it.matches(series) } }
                    .map { mapSeriesListViewData(it, timeZone) }
                    .toImmutableList()

            SeriesScreenData(
                activeFilters = activeFilters,
                state = SeriesScreenState.Ready(viewData),
            )
        }

    fun onAction(action: SeriesListAction) {
        when (action) {
            SeriesListAction.Refresh -> onRefresh()
            is SeriesListAction.SetFilter -> setFilter(action.filter, action.enabled)
            SeriesListAction.ClearFilters -> clearFilters()
            is SeriesListAction.FavoriteClicked -> onFavoriteClick(action.id)
        }
    }

    private fun setFilter(filter: SeriesFilter, enabled: Boolean) = suspended {
        filterSettings.set(filter, enabled).onLeft { report(it) }
    }

    private fun clearFilters() = suspended {
        filterSettings.clear().onLeft { report(it) }
    }

    private fun onRefresh() = suspended {
        updateSeries(skipCache = true)
    }

    private fun onFavoriteClick(seriesId: SeriesId) = suspended {
        toggleFavorite(seriesId)
    }

    private suspend fun updateSeries(skipCache: Boolean) {
        _isRefreshing.emit(true)
        updateStateFromRemote(skipCache).onLeft { report(it) }
        yield()
        _isRefreshing.emit(false)
    }

    private suspend fun report(error: AppError) {
        _snackbarFlow.emit(SnackbarData(formatAppError(error)))
    }
}
