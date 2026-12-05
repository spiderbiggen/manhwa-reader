package com.spiderbiggen.manga.data.usecase.auth

import arrow.core.left
import arrow.core.right
import com.spiderbiggen.manga.data.usecase.user.unlessSignedOut
import com.spiderbiggen.manga.domain.model.AppError
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionEndTest {
    private val store = FakeAuthenticationStore()
    private val sessionEnd = SessionEndFlag()

    @Test
    fun `given the refused token is stored when discarding it then the end is told`() =
        runBlocking {
            discardExpiredSession(store, "refresh-token", sessionEnd)

            assertTrue(sessionEnd.isPending.value)
            assertEquals(1, store.clearCount)
        }

    @Test
    fun `given another session took its place when discarding then nothing is told`() =
        runBlocking {
            discardExpiredSession(store, "replaced-token", sessionEnd)

            assertFalse(sessionEnd.isPending.value)
            assertEquals(0, store.clearCount)
        }

    @Test
    fun `given no session is left when synchronizing fails then it is not reported`() =
        runBlocking {
            store.refreshToken = null

            val result = AppError.Auth.Unauthorized().left().unlessSignedOut(store)

            assertEquals(Unit.right(), result)
        }

    @Test
    fun `given a session when synchronizing fails then it is reported`() = runBlocking {
        val error = AppError.Auth.Unauthorized()

        val result = error.left().unlessSignedOut(store)

        assertEquals(error.left(), result)
    }
}
