package com.spiderbiggen.manga.data.push

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.work.ListenableWorker
import arrow.core.left
import arrow.core.right
import com.spiderbiggen.manga.data.source.local.preferences.PushPreferences
import com.spiderbiggen.manga.data.usecase.auth.FakePushRegistration
import com.spiderbiggen.manga.data.usecase.auth.FakeSessionStore
import com.spiderbiggen.manga.domain.model.AppError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeDataStore : DataStore<Preferences> {
    override val data = MutableStateFlow(emptyPreferences())

    override suspend fun updateData(
        transform: suspend (t: Preferences) -> Preferences
    ): Preferences = transform(data.value).also { data.value = it }
}

class PushRegistrationTest {
    private val registration = FakePushRegistration()
    private val preferences = PushPreferences(FakeDataStore(), registration)

    @Test
    fun `given no choice yet then notifications are on`() = runBlocking {
        assertTrue(preferences.enabled.first())
    }

    @Test
    fun `given notifications are turned off or on then it is remembered and registration updates`() =
        runBlocking {
            val _ = preferences.setEnabled(false)
            assertFalse(preferences.enabled.first())
            assertEquals(1, registration.scheduledCount)

            val _ = preferences.setEnabled(true)
            assertTrue(preferences.enabled.first())
            assertEquals(2, registration.scheduledCount)
        }

    @Test
    fun `given the permission is refused then it is remembered`() = runBlocking {
        assertFalse(preferences.permissionRefused.first())

        val _ = preferences.setPermissionRefused()

        assertTrue(preferences.permissionRefused.first())
        assertTrue(preferences.enabled.first())
    }

    @Test
    fun `given a push arrives then it is shown only while signed in and turned on`() = runBlocking {
        val store = FakeSessionStore()
        val shouldShow = ShouldShowPushImpl(store, preferences)
        assertTrue(shouldShow())

        val _ = preferences.setEnabled(false)
        assertFalse(shouldShow())

        val _ = preferences.setEnabled(true)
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
