package com.spiderbiggen.manga.presentation.ui.profile

import com.spiderbiggen.manga.presentation.components.snackbar.SnackbarData
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

/** Messages for the profile about something that finished on a screen that has since closed. */
class ProfileNotices {
    private val channel = Channel<SnackbarData>(Channel.BUFFERED)
    val notices: Flow<SnackbarData> = channel.receiveAsFlow()

    fun post(notice: SnackbarData) {
        val _ = channel.trySend(notice)
    }
}
