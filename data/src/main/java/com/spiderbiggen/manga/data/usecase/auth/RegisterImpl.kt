package com.spiderbiggen.manga.data.usecase.auth

import arrow.core.Either
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.local.repository.SessionStore
import com.spiderbiggen.manga.data.source.remote.AuthService
import com.spiderbiggen.manga.data.source.remote.model.auth.RegisterBody
import com.spiderbiggen.manga.data.source.remote.model.auth.SessionResponse
import com.spiderbiggen.manga.data.source.remote.usecase.BearerTokenResetter
import com.spiderbiggen.manga.data.source.remote.usecase.CurrentUserFetcher
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.auth.User
import com.spiderbiggen.manga.domain.usecase.auth.Register
import com.spiderbiggen.manga.domain.usecase.push.SchedulePushRegistration

class RegisterImpl(
    private val authService: AuthService,
    private val sessionRepository: SessionStore,
    private val fetchCurrentUser: CurrentUserFetcher,
    private val resetBearerToken: BearerTokenResetter,
    private val schedulePushRegistration: SchedulePushRegistration,
) : Register {
    override suspend fun invoke(
        username: String,
        email: String?,
        password: String,
    ): Either<AppError, User> = either {
        val session = authRequest {
            val body =
                RegisterBody(
                    username = username,
                    email = email?.takeUnless { it.isEmpty() },
                    password = password,
                )
            authService.register(body)
        }
        // The account exists from here on, so registering again would only report it as taken.
        val user =
            signIn(session)
                .onLeft { discardSession(sessionRepository, resetBearerToken) }
                .mapLeft { AppError.Auth.SignInRequired(it) }
                .bind()
        schedulePushRegistration()
        user
    }

    private suspend fun signIn(session: SessionResponse): Either<AppError, User> = either {
        sessionRepository.saveTokens(session.accessToken, session.refreshToken).bind()
        resetBearerToken()
        fetchCurrentUser().bind()
    }
}
