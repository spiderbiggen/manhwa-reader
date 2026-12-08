package com.spiderbiggen.manga.data.usecase.auth

import arrow.core.left
import arrow.core.right
import com.spiderbiggen.manga.domain.model.AppError
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginImplTest {
    private val store = FakeSessionStore().apply { refreshToken = null }
    private val resetter = FakeBearerTokenResetter()
    private val pushRegistration = FakePushRegistration()

    @Test
    fun `given everything succeeds when signing in then the user is returned`() = runBlocking {
        val result = login().invoke("reader", "password", null)

        assertEquals(testUser.right(), result)
        assertEquals(testSession.refreshToken, store.refreshToken)
        assertEquals(1, pushRegistration.scheduledCount)
    }

    @Test
    fun `given rejected credentials when signing in then nothing is stored`() = runBlocking {
        val authService = FakeAuthService(sessionException = IOException("rejected"))

        val result = login(authService = authService).invoke("reader", "password", null)

        assertTrue(result.isLeft())
        assertNull(store.refreshToken)
        assertEquals(0, pushRegistration.scheduledCount)
    }

    @Test
    fun `given the user cannot be fetched when signing in then the session is discarded`() =
        runBlocking {
            val error = AppError.Remote.NoConnection()
            val fetcher = FakeCurrentUserFetcher(error.left())

            val result = login(fetcher = fetcher).invoke("reader", "password", null)

            assertEquals(error.left(), result)
            assertNull(store.refreshToken)
            assertEquals(1, store.clearCount)
            assertEquals(2, resetter.resetCount)
            assertEquals(0, pushRegistration.scheduledCount)
        }

    private fun login(
        authService: FakeAuthService = FakeAuthService(),
        fetcher: FakeCurrentUserFetcher = FakeCurrentUserFetcher(),
    ) =
        LoginImpl(
            authService = authService,
            sessionRepository = store,
            fetchCurrentUser = fetcher,
            resetBearerToken = resetter,
            schedulePushRegistration = pushRegistration,
        )
}
