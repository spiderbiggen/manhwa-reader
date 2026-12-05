package com.spiderbiggen.manga.presentation.ui.changelog

import androidx.lifecycle.ViewModel
import com.spiderbiggen.manga.domain.usecase.release.AppUpdates
import com.spiderbiggen.manga.domain.usecase.release.GetChangelog
import com.spiderbiggen.manga.presentation.extensions.suspended
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Loads the changelog and records that the user has seen it. */
class ChangelogViewModel(
    private val getChangelog: GetChangelog,
    private val appUpdates: AppUpdates,
    private val formatAppError: FormatAppError,
) : ViewModel() {
    private val _state = MutableStateFlow<ChangelogViewState>(ChangelogViewState.Loading)
    val state: StateFlow<ChangelogViewState> = _state.asStateFlow()

    init {
        load()
    }

    /** Loads the changelog again, for instance after a failure. */
    fun load() {
        _state.value = ChangelogViewState.Loading
        suspended {
            getChangelog()
                .fold(
                    ifLeft = { _state.value = ChangelogViewState.Failed(formatAppError(it)) },
                    ifRight = {
                        _state.value = it.toViewState()
                        val _ = appUpdates.acknowledge()
                    },
                )
        }
    }
}
