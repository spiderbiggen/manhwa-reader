package com.spiderbiggen.manga.data.source.remote

/** Where the server sends the push messages of a signed in user. */
interface PushTokenService {
    /** [refreshToken] names the session, which has one push token. */
    suspend fun register(token: String, refreshToken: String)

    suspend fun remove(token: String)
}
