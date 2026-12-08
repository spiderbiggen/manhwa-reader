package com.spiderbiggen.manga.data.push

import androidx.work.ListenableWorker
import arrow.core.left
import arrow.core.right
import com.spiderbiggen.manga.data.usecase.auth.FakeSessionStore
import com.spiderbiggen.manga.domain.model.AppError
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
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

    @Test
    fun `given an attempt ends then only an unusable token is not tried again`() {
        assertEquals(ListenableWorker.Result.success(), Unit.right().toWorkResult())
        assertEquals(
            ListenableWorker.Result.failure(),
            AppError.Remote.BadRequest().left().toWorkResult(),
        )
        listOf(
                AppError.Remote.NoConnection(),
                AppError.Remote.NotFound(),
                AppError.Auth.Unauthorized(),
            )
            .forEach {
                assertEquals(ListenableWorker.Result.retry(), it.left().toWorkResult())
            }
    }
}
