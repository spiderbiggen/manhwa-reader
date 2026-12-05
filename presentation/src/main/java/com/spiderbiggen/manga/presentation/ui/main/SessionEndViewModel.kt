package com.spiderbiggen.manga.presentation.ui.main

import androidx.lifecycle.ViewModel
import com.spiderbiggen.manga.domain.usecase.auth.SessionEndNotice
import com.spiderbiggen.manga.presentation.extensions.defaultScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/** Passes on once that the server ended the session, also across configuration changes. */
class SessionEndViewModel(sessionEnd: SessionEndNotice) : ViewModel() {
    private val _ended = Channel<Unit>(Channel.CONFLATED)
    val ended = _ended.receiveAsFlow()

    init {
        val _ = defaultScope.launch {
            sessionEnd.isPending.collect { if (it) _ended.send(Unit) }
        }
    }
}
