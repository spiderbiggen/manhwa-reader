package com.spiderbiggen.manga.data.usecase.auth

import arrow.core.Either
import arrow.core.raise.catch
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.local.repository.AuthenticationStore
import com.spiderbiggen.manga.data.source.remote.AuthService
import com.spiderbiggen.manga.data.source.remote.model.auth.ChangePasswordBody
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.usecase.auth.ChangePassword

class ChangePasswordImpl(
    private val authService: AuthService,
    private val authenticationRepository: AuthenticationStore,
    private val refreshAccessToken: RefreshAccessToken,
) : ChangePassword {
    override suspend fun invoke(
        currentPassword: String,
        newPassword: String,
    ): Either<AppError, Unit> = either {
        // With a token that was only just issued, being refused is about the current password.
        val accessToken =
            refreshAccessToken()
                .mapLeft {
                    if (it is AppError.Auth.Unauthorized) AppError.Auth.SessionExpired(it) else it
                }
                .bind()
        val refreshToken =
            authenticationRepository.getRefreshToken().bind()
                ?: raise(AppError.Auth.SessionExpired())

        val body = ChangePasswordBody(currentPassword, newPassword, refreshToken.token)
        catch({ authService.changePassword(body, accessToken) }) {
            val error = it.toAuthError()
            raise(
                if (error is AppError.Auth.Unauthorized) AppError.Auth.WrongPassword(it) else error
            )
        }
    }
}
