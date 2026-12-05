package com.spiderbiggen.manga.domain.usecase.auth

import kotlinx.coroutines.flow.StateFlow

/** Tells that the server ended the session, as opposed to the user signing out. */
interface SessionEndNotice {
    /** True from when the session is ended until the reason has been shown on signing in. */
    val isPending: StateFlow<Boolean>

    fun dismiss()
}
