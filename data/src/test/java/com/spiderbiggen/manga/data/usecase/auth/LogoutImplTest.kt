package com.spiderbiggen.manga.data.usecase.auth

import com.spiderbiggen.manga.data.source.local.repository.AuthenticationStore
import com.spiderbiggen.manga.data.source.remote.usecase.BearerTokenResetter
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LogoutImplTest {
    @Test
    fun `given logout succeeds when invoked then bearer token and authentication are cleared`() =
        runBlocking {
            val authenticationStore = FakeAuthenticationStore()
            val bearerTokenResetter = FakeBearerTokenResetter()
            val result = logout(authenticationStore, bearerTokenResetter).invoke()

            assertTrue(result.isRight())
            assertEquals(1, bearerTokenResetter.resetCount)
            assertEquals(1, authenticationStore.clearCount)
        }

    @Test
    fun `given logout fails when invoked then bearer token and authentication are cleared`() =
        runBlocking {
            val authenticationStore = FakeAuthenticationStore()
            val bearerTokenResetter = FakeBearerTokenResetter()
            val result =
                logout(
                        authenticationStore,
                        bearerTokenResetter,
                        IOException("network unavailable"),
                    )
                    .invoke()

            assertTrue(result.isRight())
            assertEquals(1, bearerTokenResetter.resetCount)
            assertEquals(1, authenticationStore.clearCount)
        }

    @Test
    fun `given logout is cancelled when invoked then cancellation is rethrown and bearer token is cleared`() =
        runBlocking {
            val authenticationStore = FakeAuthenticationStore()
            val bearerTokenResetter = FakeBearerTokenResetter()

            try {
                logout(
                        authenticationStore,
                        bearerTokenResetter,
                        CancellationException("cancelled"),
                    )
                    .invoke()
                throw AssertionError("Expected cancellation")
            } catch (_: CancellationException) {
                assertEquals(1, bearerTokenResetter.resetCount)
                assertEquals(0, authenticationStore.clearCount)
            }
        }

    private fun logout(
        authenticationStore: AuthenticationStore,
        bearerTokenResetter: BearerTokenResetter,
        logoutException: Throwable? = null,
    ) =
        LogoutImpl(
            authService = FakeAuthService(logoutException = logoutException),
            authenticationRepository = authenticationStore,
            resetBearerToken = bearerTokenResetter,
        )
}
