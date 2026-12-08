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

class RegisterImplTest {
    private val resetter = FakeBearerTokenResetter()
    private val pushRegistration = FakePushRegistration()

    @Test
    fun `given everything succeeds when registering then the user is signed in`() = runBlocking {
        val store = emptyStore()

        val result = register(store).invoke("reader", null, "password")

        assertEquals(testUser.right(), result)
        assertEquals(testSession.refreshToken, store.refreshToken)
        assertEquals(1, pushRegistration.scheduledCount)
    }

    @Test
    fun `given the account is refused when registering then the cause is returned`() = runBlocking {
        val store = emptyStore()
        val authService = FakeAuthService(sessionException = IOException("refused"))

        val result = register(store, authService = authService).invoke("reader", "", "password")

        assertTrue(result.leftOrNull() is AppError.Remote.Io)
        assertNull(store.refreshToken)
    }

    @Test
    fun `given the user cannot be fetched when registering then signing in is asked for`() =
        runBlocking {
            val store = emptyStore()
            val error = AppError.Remote.NoConnection()

            val result =
                register(store, fetcher = FakeCurrentUserFetcher(error.left()))
                    .invoke("reader", null, "password")

            assertEquals(AppError.Auth.SignInRequired(error).left(), result)
            assertNull(store.refreshToken)
            assertEquals(1, store.clearCount)
            assertEquals(0, pushRegistration.scheduledCount)
        }

    @Test
    fun `given the session cannot be saved when registering then signing in is asked for`() =
        runBlocking {
            val error = AppError.Database.Io(IOException("disk full"))
            val store = FakeSessionStore(saveError = error).apply { refreshToken = null }

            val result = register(store).invoke("reader", null, "password")

            assertEquals(AppError.Auth.SignInRequired(error).left(), result)
        }

    private fun emptyStore() = FakeSessionStore().apply { refreshToken = null }

    private fun register(
        store: FakeSessionStore,
        authService: FakeAuthService = FakeAuthService(),
        fetcher: FakeCurrentUserFetcher = FakeCurrentUserFetcher(),
    ) =
        RegisterImpl(
            authService = authService,
            sessionRepository = store,
            fetchCurrentUser = fetcher,
            resetBearerToken = resetter,
            schedulePushRegistration = pushRegistration,
        )
}
