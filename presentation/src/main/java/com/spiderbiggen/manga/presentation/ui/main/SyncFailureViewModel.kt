package com.spiderbiggen.manga.presentation.ui.main

import androidx.lifecycle.ViewModel
import com.spiderbiggen.manga.design.components.snackbar.SnackbarData
import com.spiderbiggen.manga.domain.usecase.remote.RemoteSync
import com.spiderbiggen.manga.domain.usecase.remote.SyncStatus
import com.spiderbiggen.manga.presentation.extensions.defaultScope
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/** Passes on that the synchronization with the server failed, once for each run. */
class SyncFailureViewModel(remoteSync: RemoteSync, formatAppError: FormatAppError) : ViewModel() {
    private val _failures = Channel<SnackbarData>(Channel.BUFFERED)
    val failures = _failures.receiveAsFlow()

    init {
        val _ = defaultScope.launch {
            remoteSync.status
                .filterIsInstance<SyncStatus.Failed>()
                .distinctUntilChangedBy { it.runId }
                .collect { _failures.send(SnackbarData(formatAppError(it.error))) }
        }
    }
}
