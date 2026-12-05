package com.spiderbiggen.manga.domain.usecase.auth

import arrow.core.Either
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.auth.User

fun interface Login {
    /** [newPassword] replaces the password, only for an account that is required to change it. */
    suspend operator fun invoke(
        usernameOrEmail: String,
        password: String,
        newPassword: String?,
    ): Either<AppError, User>
}
