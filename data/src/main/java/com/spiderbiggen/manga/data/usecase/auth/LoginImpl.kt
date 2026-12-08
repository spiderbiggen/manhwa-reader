package com.spiderbiggen.manga.data.usecase.auth

import arrow.core.Either
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.local.repository.SessionStore
import com.spiderbiggen.manga.data.source.remote.AuthService
import com.spiderbiggen.manga.data.source.remote.model.auth.LoginBody
import com.spiderbiggen.manga.data.source.remote.usecase.BearerTokenResetter
import com.spiderbiggen.manga.data.source.remote.usecase.CurrentUserFetcher
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.auth.User
import com.spiderbiggen.manga.domain.usecase.auth.Login
import com.spiderbiggen.manga.domain.usecase.push.SchedulePushRegistration

class LoginImpl(
    private val authService: AuthService,
    private val sessionRepository: SessionStore,
    private val fetchCurrentUser: CurrentUserFetcher,
    private val resetBearerToken: BearerTokenResetter,
    private val schedulePushRegistration: SchedulePushRegistration,
) : Login {
    override suspend fun invoke(
        usernameOrEmail: String,
        password: String,
        newPassword: String?,
    ): Either<AppError, User> = either {
        updateSession(LoginBody(usernameOrEmail, password, newPassword)).bind()
        val user =
            fetchCurrentUser().onLeft { discardSession(sessionRepository, resetBearerToken) }.bind()
        schedulePushRegistration()
        user
    }

    private suspend fun updateSession(body: LoginBody): Either<AppError, Unit> = either {
        val session = authRequest { authService.login(body) }
        sessionRepository.saveTokens(session.accessToken, session.refreshToken).bind()
        resetBearerToken()
    }
}
