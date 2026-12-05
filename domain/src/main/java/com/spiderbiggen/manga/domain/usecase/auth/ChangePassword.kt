package com.spiderbiggen.manga.domain.usecase.auth

import arrow.core.Either
import com.spiderbiggen.manga.domain.model.AppError

/** Changes the password of the signed in user, which signs them out on their other devices. */
fun interface ChangePassword {
    suspend operator fun invoke(
        currentPassword: String,
        newPassword: String,
    ): Either<AppError, Unit>
}
