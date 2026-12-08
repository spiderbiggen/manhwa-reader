package com.spiderbiggen.manga.data.usecase.auth

import com.spiderbiggen.manga.data.source.local.repository.SessionStore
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
            val sessionStore = FakeSessionStore()
            val bearerTokenResetter = FakeBearerTokenResetter()
            val result = logout(sessionStore, bearerTokenResetter).invoke()

            assertTrue(result.isRight())
            assertEquals(1, bearerTokenResetter.resetCount)
            assertEquals(1, sessionStore.clearCount)
        }

    @Test
    fun `given logout fails when invoked then bearer token and authentication are cleared`() =
        runBlocking {
            val sessionStore = FakeSessionStore()
            val bearerTokenResetter = FakeBearerTokenResetter()
            val result =
                logout(
                        sessionStore,
                        bearerTokenResetter,
                        IOException("network unavailable"),
                    )
                    .invoke()

            assertTrue(result.isRight())
            assertEquals(1, bearerTokenResetter.resetCount)
            assertEquals(1, sessionStore.clearCount)
        }

    @Test
    fun `given logout is cancelled when invoked then cancellation is rethrown and bearer token is cleared`() =
        runBlocking {
            val sessionStore = FakeSessionStore()
            val bearerTokenResetter = FakeBearerTokenResetter()

            try {
                val _ =
                    logout(
                            sessionStore,
                            bearerTokenResetter,
                            CancellationException("cancelled"),
                        )
                        .invoke()
                throw AssertionError("Expected cancellation")
            } catch (_: CancellationException) {
                assertEquals(1, bearerTokenResetter.resetCount)
                assertEquals(0, sessionStore.clearCount)
            }
        }

    private fun logout(
        sessionStore: SessionStore,
        bearerTokenResetter: BearerTokenResetter,
        logoutException: Throwable? = null,
    ) =
        LogoutImpl(
            authService = FakeAuthService(logoutException = logoutException),
            sessionRepository = sessionStore,
            resetBearerToken = bearerTokenResetter,
        )
}
