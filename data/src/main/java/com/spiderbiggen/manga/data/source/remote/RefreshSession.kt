package com.spiderbiggen.manga.data.source.remote

import com.spiderbiggen.manga.data.source.local.repository.SessionStore
import com.spiderbiggen.manga.data.source.remote.model.auth.RefreshTokenBody
import com.spiderbiggen.manga.data.source.remote.model.auth.SessionResponse
import com.spiderbiggen.manga.data.usecase.auth.SessionEndFlag
import com.spiderbiggen.manga.data.usecase.auth.discardExpiredSession
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.RefreshTokensParams
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.HttpStatusCode

/** Renews the access token after a request was refused. Signs the user out if that is refused. */
internal suspend fun RefreshTokensParams.refreshSession(
    sessionStore: SessionStore,
    sessionEnd: SessionEndFlag,
): BearerTokens? = oldTokens?.refreshToken?.let { renew(it, sessionStore, sessionEnd) }

private suspend fun RefreshTokensParams.renew(
    refreshToken: String,
    sessionStore: SessionStore,
    sessionEnd: SessionEndFlag,
): BearerTokens? {
    val response =
        try {
            client.post("api/v1/auth/refresh") {
                setBody(RefreshTokenBody(refreshToken))
                markAsRefreshTokenRequest()
            }
        } catch (e: ClientRequestException) {
            if (e.response.status != HttpStatusCode.Unauthorized) throw e
            discardExpiredSession(sessionStore, refreshToken, sessionEnd)
            // Renewed elsewhere in the meantime, which is why this token was refused.
            return sessionStore.bearerTokens()
        }
    return response
        .takeIf { it.status == HttpStatusCode.OK }
        ?.body<SessionResponse>()
        ?.let { session ->
            val _ = sessionStore.saveTokens(session.accessToken, session.refreshToken)
            BearerTokens(session.accessToken.token, session.refreshToken.token)
        }
}

private suspend fun SessionStore.bearerTokens(): BearerTokens? {
    val access = getAccessToken().getOrNull()
    val refresh = getRefreshToken().getOrNull()
    return if (access == null || refresh == null) null
    else BearerTokens(access.token, refresh.token)
}
