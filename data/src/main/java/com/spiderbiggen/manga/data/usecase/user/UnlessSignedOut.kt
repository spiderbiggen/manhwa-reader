package com.spiderbiggen.manga.data.usecase.user

import arrow.core.Either
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.local.repository.SessionStore
import com.spiderbiggen.manga.domain.model.AppError

/**
 * Drops a failure once there is no session left, as there is nothing to synchronize anymore and
 * being signed out is reported on its own.
 */
internal suspend fun Either<AppError, Unit>.unlessSignedOut(
    sessionStore: SessionStore
): Either<AppError, Unit> =
    fold(
        { error ->
            either { if (sessionStore.getRefreshToken().bind() != null) raise(error) }
        },
        { Either.Right(Unit) },
    )
