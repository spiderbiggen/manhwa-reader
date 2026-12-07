package com.spiderbiggen.manga.presentation.ui.home

import androidx.lifecycle.ViewModel
import com.spiderbiggen.manga.domain.usecase.home.GetHomeShelves
import com.spiderbiggen.manga.domain.usecase.remote.RemoteSync
import com.spiderbiggen.manga.domain.usecase.remote.SyncStatus
import com.spiderbiggen.manga.presentation.extensions.defaultScope
import com.spiderbiggen.manga.presentation.extensions.throttleLatest
import com.spiderbiggen.manga.presentation.ui.home.model.HomeScreenState
import com.spiderbiggen.manga.presentation.ui.home.model.HomeViewData
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Shows what is stored as soon as there is something, and a loading state until the first
 * synchronization has brought it in, so the shelves do not fill in piece by piece.
 */
class HomeViewModel(
    getHomeShelves: GetHomeShelves,
    mapHomeViewData: MapHomeViewData,
    private val remoteSync: RemoteSync,
    private val formatAppError: FormatAppError,
) : ViewModel() {

    val state: StateFlow<HomeScreenState> =
        combine(
                getHomeShelves().map(mapHomeViewData::invoke).throttleLatest(THROTTLE_MILLIS),
                remoteSync.status,
                ::screenState,
            )
            .stateIn(
                defaultScope,
                started = SharingStarted.WhileSubscribed(500),
                initialValue = HomeScreenState.Loading,
            )

    fun onRetry() = remoteSync.refresh()

    private fun screenState(shelves: HomeViewData, status: SyncStatus): HomeScreenState =
        when {
            !shelves.isEmpty -> HomeScreenState.Content(shelves)
            status is SyncStatus.Failed -> HomeScreenState.Error(formatAppError(status.error))
            // The series are stored before the chapters are fetched, so without any by then
            // there is nothing to wait for.
            status is SyncStatus.Syncing && !status.coreSynced -> HomeScreenState.Loading
            status is SyncStatus.Idle -> HomeScreenState.Loading
            else -> HomeScreenState.Empty
        }

    private companion object {
        const val THROTTLE_MILLIS = 250L
    }
}
