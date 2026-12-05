package com.spiderbiggen.manga.data.usecase.auth

import android.util.Log
import com.spiderbiggen.manga.data.source.local.repository.AuthenticationStore
import com.spiderbiggen.manga.data.source.remote.usecase.BearerTokenResetter

/** Removes the tokens of a session that never got as far as storing its user. */
internal suspend fun discardSession(
    authenticationStore: AuthenticationStore,
    resetBearerToken: BearerTokenResetter,
) {
    val _ =
        authenticationStore.clear().onLeft {
            Log.w("DiscardSession", "failed to clear the unfinished session", it)
        }
    resetBearerToken()
}

/**
 * Signs the user out after the server refused to renew [rejectedToken], unless another session has
 * taken its place in the meantime.
 */
internal suspend fun discardExpiredSession(
    authenticationStore: AuthenticationStore,
    rejectedToken: String,
    sessionEnd: SessionEndFlag,
) {
    val current = authenticationStore.getRefreshToken().getOrNull()?.token
    if (current != rejectedToken) return
    authenticationStore
        .clear()
        .fold(
            { Log.w("DiscardSession", "failed to clear the expired session", it) },
            { sessionEnd.raise() },
        )
}
