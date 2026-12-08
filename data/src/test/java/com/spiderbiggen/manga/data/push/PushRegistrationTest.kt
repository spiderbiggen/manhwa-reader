package com.spiderbiggen.manga.data.push

import com.spiderbiggen.manga.data.usecase.auth.FakeSessionStore
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PushRegistrationTest {
    @Test
    fun `given a push arrives then it is shown only while signed in`() = runBlocking {
        val store = FakeSessionStore()
        val shouldShow = ShouldShowPushImpl(store)
        assertTrue(shouldShow())

        store.refreshToken = null
        assertFalse(shouldShow())
    }
}
