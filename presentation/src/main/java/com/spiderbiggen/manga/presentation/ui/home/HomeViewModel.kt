package com.spiderbiggen.manga.presentation.ui.home

import androidx.lifecycle.ViewModel
import com.spiderbiggen.manga.design.components.snackbar.SnackbarData
import com.spiderbiggen.manga.domain.usecase.home.GetHomeShelves
import com.spiderbiggen.manga.domain.usecase.remote.UpdateStateFromRemote
import com.spiderbiggen.manga.presentation.extensions.defaultScope
import com.spiderbiggen.manga.presentation.extensions.launchDefault
import com.spiderbiggen.manga.presentation.ui.home.model.HomeViewData
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

/** Home is where the app opens, so it also fetches what changed on the server. */
class HomeViewModel(
    getHomeShelves: GetHomeShelves,
    private val mapHomeViewData: MapHomeViewData,
    private val updateStateFromRemote: UpdateStateFromRemote,
    private val formatAppError: FormatAppError,
) : ViewModel() {

    private val _snackbarFlow = MutableSharedFlow<SnackbarData>()
    val snackbarFlow: SharedFlow<SnackbarData>
        get() = _snackbarFlow.asSharedFlow()

    val state: StateFlow<HomeViewData> =
        getHomeShelves()
            .map(mapHomeViewData::invoke)
            .onStart { launchDefault { update() } }
            .stateIn(
                defaultScope,
                started = SharingStarted.WhileSubscribed(500),
                initialValue = HomeViewData(),
            )

    private suspend fun update() {
        updateStateFromRemote(skipCache = false).onLeft {
            _snackbarFlow.emit(SnackbarData(formatAppError(it)))
        }
    }
}
