package com.spiderbiggen.manga.data.push

import arrow.core.Either
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.local.repository.SessionStore
import com.spiderbiggen.manga.data.source.remote.PushTokenService
import com.spiderbiggen.manga.data.usecase.appError
import com.spiderbiggen.manga.domain.model.AppError

/**
 * Registers the push token of the session. There is nothing to do while signed out, as logging out
 * already drops the token on the server.
 */
class UpdatePushRegistration(
    private val service: PushTokenService,
    private val sessionStore: SessionStore,
    private val tokenSource: PushTokenSource,
) {
    suspend operator fun invoke(): Either<AppError, Unit> = either {
        val refreshToken = sessionStore.getRefreshToken().bind()?.token ?: return@either
        appError { service.register(tokenSource.current(), refreshToken) }
    }
}
