package com.spiderbiggen.manga.data.usecase.auth

import arrow.core.Either
import arrow.core.left
import arrow.core.right
import com.spiderbiggen.manga.data.source.local.repository.SessionStore
import com.spiderbiggen.manga.data.source.remote.AuthService
import com.spiderbiggen.manga.data.source.remote.model.auth.ChangePasswordBody
import com.spiderbiggen.manga.data.source.remote.model.auth.LoginBody
import com.spiderbiggen.manga.data.source.remote.model.auth.RefreshTokenBody
import com.spiderbiggen.manga.data.source.remote.model.auth.RegisterBody
import com.spiderbiggen.manga.data.source.remote.model.auth.SessionResponse
import com.spiderbiggen.manga.data.source.remote.model.auth.TokenEntity
import com.spiderbiggen.manga.data.source.remote.usecase.BearerTokenResetter
import com.spiderbiggen.manga.data.source.remote.usecase.CurrentUserFetcher
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.auth.User
import com.spiderbiggen.manga.domain.usecase.push.SchedulePushRegistration
import kotlin.time.Instant

private val expiry = Instant.parse("2026-01-01T00:00:00Z")

val testSession =
    SessionResponse(
        accessToken = TokenEntity("access-token", expiry),
        refreshToken = TokenEntity("refresh-token", expiry),
    )

val testUser =
    User(
        id = "id",
        username = "reader",
        avatarUrl = "avatar",
        email = null,
        createdAt = expiry,
        updatedAt = expiry,
    )

class FakeSessionStore(private val saveError: AppError? = null) : SessionStore {
    var clearCount = 0
    var refreshToken: TokenEntity? = TokenEntity("refresh-token", expiry)

    override suspend fun clear(): Either<AppError, Unit> {
        clearCount++
        refreshToken = null
        return Unit.right()
    }

    override suspend fun getAccessToken(): Either<AppError, TokenEntity?> =
        refreshToken?.let { TokenEntity("stored-access", it.expiresAt) }.right()

    override suspend fun getRefreshToken(): Either<AppError, TokenEntity?> = refreshToken.right()

    override suspend fun saveTokens(
        accessToken: TokenEntity,
        refreshToken: TokenEntity,
    ): Either<AppError, Unit> {
        saveError?.let {
            return it.left()
        }
        this.refreshToken = refreshToken
        return Unit.right()
    }
}

class FakeBearerTokenResetter : BearerTokenResetter {
    var resetCount = 0

    override fun invoke() {
        resetCount++
    }
}

class FakePushRegistration : SchedulePushRegistration {
    var scheduledCount = 0

    override fun invoke() {
        scheduledCount++
    }
}

class FakeCurrentUserFetcher(private val result: Either<AppError, User> = testUser.right()) :
    CurrentUserFetcher {
    override suspend fun invoke(): Either<AppError, User> = result
}

class FakeAuthService(
    private val sessionException: Throwable? = null,
    private val logoutException: Throwable? = null,
) : AuthService {
    override suspend fun register(body: RegisterBody): SessionResponse = session()

    override suspend fun login(body: LoginBody): SessionResponse = session()

    override suspend fun refresh(body: RefreshTokenBody): SessionResponse = error("not used")

    override suspend fun logout(body: RefreshTokenBody) {
        logoutException?.let { throw it }
    }

    override suspend fun changePassword(body: ChangePasswordBody, accessToken: String): Unit =
        error("not used")

    private fun session(): SessionResponse {
        sessionException?.let { throw it }
        return testSession
    }
}
