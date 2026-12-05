package com.spiderbiggen.manga.data.usecase.auth

import arrow.core.Either
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.local.repository.AuthenticationStore
import com.spiderbiggen.manga.data.source.remote.AuthService
import com.spiderbiggen.manga.data.source.remote.model.auth.LoginBody
import com.spiderbiggen.manga.data.source.remote.usecase.BearerTokenResetter
import com.spiderbiggen.manga.data.source.remote.usecase.CurrentUserFetcher
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.auth.User
import com.spiderbiggen.manga.domain.usecase.auth.Login

class LoginImpl(
    private val authService: AuthService,
    private val authenticationRepository: AuthenticationStore,
    private val fetchCurrentUser: CurrentUserFetcher,
    private val resetBearerToken: BearerTokenResetter,
) : Login {
    override suspend fun invoke(
        usernameOrEmail: String,
        password: String,
        newPassword: String?,
    ): Either<AppError, User> = either {
        updateSession(LoginBody(usernameOrEmail, password, newPassword)).bind()
        val user =
            fetchCurrentUser()
                .onLeft { discardSession(authenticationRepository, resetBearerToken) }
                .bind()
        user
    }

    private suspend fun updateSession(body: LoginBody): Either<AppError, Unit> = either {
        val session = authRequest { authService.login(body) }
        authenticationRepository.saveTokens(session.accessToken, session.refreshToken).bind()
        resetBearerToken()
    }
}
