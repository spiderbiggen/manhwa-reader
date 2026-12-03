package com.spiderbiggen.manga.data.usecase.auth

import arrow.core.Either
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.local.repository.AuthenticationStore
import com.spiderbiggen.manga.data.source.remote.AuthService
import com.spiderbiggen.manga.data.source.remote.model.auth.RegisterBody
import com.spiderbiggen.manga.data.source.remote.model.auth.SessionResponse
import com.spiderbiggen.manga.data.source.remote.usecase.BearerTokenResetter
import com.spiderbiggen.manga.data.source.remote.usecase.CurrentUserFetcher
import com.spiderbiggen.manga.data.usecase.appError
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.auth.User
import com.spiderbiggen.manga.domain.usecase.auth.Register

class RegisterImpl(
    private val authService: AuthService,
    private val authenticationRepository: AuthenticationStore,
    private val fetchCurrentUser: CurrentUserFetcher,
    private val resetBearerToken: BearerTokenResetter,
) : Register {
    override suspend fun invoke(
        username: String,
        email: String?,
        password: String,
    ): Either<AppError, User> = either {
        val session = appError {
            val body =
                RegisterBody(
                    username = username,
                    email = email?.takeUnless { it.isEmpty() },
                    password = password,
                )
            authService.register(body)
        }
        // The account exists from here on, so registering again would only report it as taken.
        signIn(session)
            .onLeft { discardSession(authenticationRepository, resetBearerToken) }
            .mapLeft { AppError.Auth.SignInRequired(it) }
            .bind()
    }

    private suspend fun signIn(session: SessionResponse): Either<AppError, User> = either {
        authenticationRepository.saveTokens(session.accessToken, session.refreshToken).bind()
        resetBearerToken()
        fetchCurrentUser().bind()
    }
}
