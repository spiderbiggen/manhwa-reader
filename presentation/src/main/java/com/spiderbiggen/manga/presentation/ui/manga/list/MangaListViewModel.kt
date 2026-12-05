package com.spiderbiggen.manga.presentation.ui.manga.list

import androidx.lifecycle.ViewModel
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.id.MangaId
import com.spiderbiggen.manga.domain.model.manga.MangaFilter
import com.spiderbiggen.manga.domain.usecase.favorite.ToggleFavorite
import com.spiderbiggen.manga.domain.usecase.manga.GetOverviewManga
import com.spiderbiggen.manga.domain.usecase.manga.MangaFilterSettings
import com.spiderbiggen.manga.domain.usecase.remote.UpdateStateFromRemote
import com.spiderbiggen.manga.presentation.components.snackbar.SnackbarData
import com.spiderbiggen.manga.presentation.extensions.defaultScope
import com.spiderbiggen.manga.presentation.extensions.launchDefault
import com.spiderbiggen.manga.presentation.extensions.suspended
import com.spiderbiggen.manga.presentation.ui.manga.list.model.MangaScreenData
import com.spiderbiggen.manga.presentation.ui.manga.list.model.MangaScreenState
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

class MangaListViewModel(
    private val getOverviewManga: GetOverviewManga,
    private val mapMangaListViewData: MapMangaListViewData,
    private val toggleFavorite: ToggleFavorite,
    private val updateStateFromRemote: UpdateStateFromRemote,
    private val formatAppError: FormatAppError,
    private val filterSettings: MangaFilterSettings,
) : ViewModel() {

    private val _isRefreshing: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

    private val _snackbarFlow = MutableSharedFlow<SnackbarData>()
    val snackbarFlow: SharedFlow<SnackbarData>
        get() = _snackbarFlow.asSharedFlow()

    val state: StateFlow<MangaScreenData> =
        screenStateFlow()
            .onStart { onStart() }
            .stateIn(
                defaultScope,
                started = SharingStarted.WhileSubscribed(500),
                initialValue = MangaScreenData(),
            )

    private suspend fun onStart() = launchDefault {
        updateMangas(skipCache = false)
    }

    private fun screenStateFlow() =
        combine(
            getOverviewManga(),
            filterSettings.active.map { it.toPersistentSet() },
        ) { mangas, activeFilters ->
            val timeZone = TimeZone.currentSystemDefault()
            val viewData =
                mangas
                    .asSequence()
                    .filter { manga -> activeFilters.all { it.matches(manga) } }
                    .map { mapMangaListViewData(it, timeZone) }
                    .toImmutableList()

            MangaScreenData(
                activeFilters = activeFilters,
                state = MangaScreenState.Ready(viewData),
            )
        }

    fun onAction(action: MangaListAction) {
        when (action) {
            MangaListAction.Refresh -> onRefresh()
            is MangaListAction.SetFilter -> setFilter(action.filter, action.enabled)
            MangaListAction.ClearFilters -> clearFilters()
            is MangaListAction.FavoriteClicked -> onFavoriteClick(action.id)
        }
    }

    private fun setFilter(filter: MangaFilter, enabled: Boolean) = suspended {
        filterSettings.set(filter, enabled).onLeft { report(it) }
    }

    private fun clearFilters() = suspended {
        filterSettings.clear().onLeft { report(it) }
    }

    private fun onRefresh() = suspended {
        updateMangas(skipCache = true)
    }

    private fun onFavoriteClick(mangaId: MangaId) = suspended {
        toggleFavorite(mangaId)
    }

    private suspend fun updateMangas(skipCache: Boolean) {
        _isRefreshing.emit(true)
        updateStateFromRemote(skipCache).onLeft { report(it) }
        yield()
        _isRefreshing.emit(false)
    }

    private suspend fun report(error: AppError) {
        _snackbarFlow.emit(SnackbarData(formatAppError(error)))
    }
}
