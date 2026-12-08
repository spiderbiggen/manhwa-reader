package com.spiderbiggen.manga.data.usecase.auth

import android.util.Log
import com.spiderbiggen.manga.data.source.local.repository.SessionStore
import com.spiderbiggen.manga.data.source.remote.usecase.BearerTokenResetter

/** Removes the tokens of a session that never got as far as storing its user. */
internal suspend fun discardSession(
    sessionStore: SessionStore,
    resetBearerToken: BearerTokenResetter,
) {
    val _ =
        sessionStore.clear().onLeft {
            Log.w("DiscardSession", "failed to clear the unfinished session", it)
        }
    resetBearerToken()
}

/**
 * Signs the user out after the server refused to renew [rejectedToken], unless another session has
 * taken its place in the meantime.
 */
internal suspend fun discardExpiredSession(
    sessionStore: SessionStore,
    rejectedToken: String,
    sessionEnd: SessionEndFlag,
) {
    val current = sessionStore.getRefreshToken().getOrNull()?.token
    if (current != rejectedToken) return
    sessionStore
        .clear()
        .fold<Unit>(
            { Log.w("DiscardSession", "failed to clear the expired session", it) },
            { sessionEnd.raise() },
        )
}
