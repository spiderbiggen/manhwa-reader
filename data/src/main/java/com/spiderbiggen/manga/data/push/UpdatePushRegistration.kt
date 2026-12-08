package com.spiderbiggen.manga.data.push

import arrow.core.Either
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.local.repository.SessionStore
import com.spiderbiggen.manga.data.source.remote.PushRegistrationService
import com.spiderbiggen.manga.data.usecase.appError
import com.spiderbiggen.manga.domain.model.AppError

/**
 * Registers this installation for the session. There is nothing to do while signed out, as logging
 * out already drops the registration on the server.
 */
class UpdatePushRegistration(
    private val service: PushRegistrationService,
    private val sessionStore: SessionStore,
    private val installationIdSource: InstallationIdSource,
) {
    suspend operator fun invoke(): Either<AppError, Unit> = either {
        val refreshToken = sessionStore.getRefreshToken().bind()?.token ?: return@either
        appError { service.register(installationIdSource.current(), refreshToken) }
    }
}
