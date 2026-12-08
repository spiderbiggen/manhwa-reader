package com.spiderbiggen.manga.presentation.ui.library

import androidx.lifecycle.ViewModel
import com.spiderbiggen.manga.design.components.snackbar.SnackbarData
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.series.SeriesFilter
import com.spiderbiggen.manga.domain.usecase.favorite.ToggleFavorite
import com.spiderbiggen.manga.domain.usecase.remote.RemoteSync
import com.spiderbiggen.manga.domain.usecase.remote.SyncStatus
import com.spiderbiggen.manga.domain.usecase.series.GetOverviewSeries
import com.spiderbiggen.manga.domain.usecase.series.SeriesFilterSettings
import com.spiderbiggen.manga.presentation.extensions.defaultScope
import com.spiderbiggen.manga.presentation.extensions.suspended
import com.spiderbiggen.manga.presentation.ui.library.model.SeriesScreenData
import com.spiderbiggen.manga.presentation.ui.library.model.SeriesScreenState
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toPersistentSet
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.TimeZone

class LibraryViewModel(
    private val getOverviewSeries: GetOverviewSeries,
    private val mapLibraryViewData: MapLibraryViewData,
    private val toggleFavorite: ToggleFavorite,
    private val remoteSync: RemoteSync,
    private val formatAppError: FormatAppError,
    private val filterSettings: SeriesFilterSettings,
) : ViewModel() {

    /** Whether a synchronization with the server is running, however it was started. */
    val isRefreshing: StateFlow<Boolean> =
        remoteSync.status
            .map { it is SyncStatus.Syncing }
            .stateIn(defaultScope, SharingStarted.WhileSubscribed(500), initialValue = false)

    private val _snackbarFlow = MutableSharedFlow<SnackbarData>()
    val snackbarFlow: SharedFlow<SnackbarData>
        get() = _snackbarFlow.asSharedFlow()

    val state: StateFlow<SeriesScreenData> =
        screenStateFlow()
            .stateIn(
                defaultScope,
                started = SharingStarted.WhileSubscribed(500),
                initialValue = SeriesScreenData(),
            )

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
                    .map { mapLibraryViewData(it, timeZone) }
                    .toImmutableList()

            SeriesScreenData(
                activeFilters = activeFilters,
                state = SeriesScreenState.Ready(viewData),
            )
        }

    fun onAction(action: LibraryAction) {
        when (action) {
            LibraryAction.Refresh -> onRefresh()
            is LibraryAction.SetFilter -> setFilter(action.filter, action.enabled)
            LibraryAction.ClearFilters -> clearFilters()
            is LibraryAction.FavoriteClicked -> onFavoriteClick(action.id)
        }
    }

    private fun setFilter(filter: SeriesFilter, enabled: Boolean) = suspended {
        filterSettings.set(filter, enabled).onLeft { report(it) }
    }

    private fun clearFilters() = suspended {
        filterSettings.clear().onLeft { report(it) }
    }

    private fun onRefresh() = remoteSync.refresh()

    private fun onFavoriteClick(seriesId: SeriesId) = suspended {
        val _ = toggleFavorite(seriesId)
    }

    private suspend fun report(error: AppError) {
        _snackbarFlow.emit(SnackbarData(formatAppError(error)))
    }
}
