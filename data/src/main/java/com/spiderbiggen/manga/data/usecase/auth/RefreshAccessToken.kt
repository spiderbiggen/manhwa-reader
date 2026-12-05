package com.spiderbiggen.manga.data.usecase.auth

import arrow.core.Either
import arrow.core.raise.catch
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.local.repository.AuthenticationStore
import com.spiderbiggen.manga.data.source.remote.AuthService
import com.spiderbiggen.manga.data.source.remote.model.auth.RefreshTokenBody
import com.spiderbiggen.manga.data.source.remote.usecase.BearerTokenResetter
import com.spiderbiggen.manga.data.usecase.toAppError
import com.spiderbiggen.manga.domain.model.AppError

class RefreshAccessToken(
    private val authService: AuthService,
    private val authenticationRepository: AuthenticationStore,
    private val resetBearerToken: BearerTokenResetter,
    private val sessionEnd: SessionEndFlag,
) {
    suspend operator fun invoke(): Either<AppError, String> = either {
        val refreshToken =
            authenticationRepository.getRefreshToken().bind() ?: raise(AppError.Auth.Unauthorized())

        val response =
            catch({ authService.refresh(RefreshTokenBody(refreshToken.token)) }) {
                val error = it.toAppError()
                if (error !is AppError.Auth.Unauthorized) raise(error)
                discardExpiredSession(authenticationRepository, refreshToken.token, sessionEnd)
                resetBearerToken()
                raise(AppError.Auth.SessionExpired(it))
            }
        authenticationRepository.saveTokens(response.accessToken, response.refreshToken).bind()
        // The client may still hold the tokens that were just replaced.
        resetBearerToken()
        response.accessToken.token
    }
}
