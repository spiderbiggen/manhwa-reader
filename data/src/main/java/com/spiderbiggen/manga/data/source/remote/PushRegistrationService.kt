package com.spiderbiggen.manga.data.source.remote

/** Where the server sends the push messages of a signed in user. */
interface PushRegistrationService {
    /** [refreshToken] names the session, which has one registration. */
    suspend fun register(installationId: String, refreshToken: String)

    suspend fun remove(installationId: String)
}
