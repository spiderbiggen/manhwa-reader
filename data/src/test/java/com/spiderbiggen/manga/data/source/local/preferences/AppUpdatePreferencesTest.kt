package com.spiderbiggen.manga.data.source.local.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import java.io.IOException
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

private class MemoryPreferences : DataStore<Preferences> {
    private val state = MutableStateFlow(emptyPreferences())

    override val data: Flow<Preferences> = state

    override suspend fun updateData(
        transform: suspend (t: Preferences) -> Preferences
    ): Preferences = transform(state.value).also { state.value = it }
}

private object UnreadablePreferences : DataStore<Preferences> {
    override val data: Flow<Preferences> = flow { throw IOException("unreadable") }

    override suspend fun updateData(
        transform: suspend (t: Preferences) -> Preferences
    ): Preferences = throw IOException("unwritable")
}

class AppUpdatePreferencesTest {
    private val checkedAt = Instant.parse("2026-12-05T12:00:00Z")
    private val preferences = AppUpdatePreferences(MemoryPreferences())

    @Test
    fun `given nothing stored when read then the state is empty`() = runBlocking {
        assertEquals(StoredUpdateState(), preferences.state.first())
    }

    @Test
    fun `given a check when saved then it is read back`() = runBlocking {
        val update =
            AvailableUpdate("1.35.0", "https://example.com/release", "https://example.com/a")

        preferences.saveCheck("1.34.0", checkedAt, update)

        assertEquals(
            StoredUpdateState(available = update, checkedFor = "1.34.0", checkedAt = checkedAt),
            preferences.state.first(),
        )
    }

    @Test
    fun `given a stored update when a check finds none then the update is forgotten`() =
        runBlocking {
            preferences.saveCheck("1.34.0", checkedAt, AvailableUpdate("1.35.0", "u", "a"))

            preferences.saveCheck("1.34.0", checkedAt, null)

            assertEquals(null, preferences.state.first().available)
        }

    @Test
    fun `given an apk url when a later check has none then it is forgotten`() = runBlocking {
        preferences.saveCheck("1.34.0", checkedAt, AvailableUpdate("1.35.0", "u", "a"))

        preferences.saveCheck("1.34.0", checkedAt, AvailableUpdate("1.36.0", "u2", null))

        assertEquals(AvailableUpdate("1.36.0", "u2", null), preferences.state.first().available)
    }

    @Test
    fun `given a dismissal and a last seen version when saved then both are kept`() = runBlocking {
        preferences.dismiss("1.35.0")
        preferences.setLastSeen("1.34.0")

        val state = preferences.state.first()

        assertEquals("1.35.0", state.dismissedVersion)
        assertEquals("1.34.0", state.lastSeenVersion)
    }

    @Test
    fun `given unreadable storage when read then the state is empty`() = runBlocking {
        assertEquals(StoredUpdateState(), AppUpdatePreferences(UnreadablePreferences).state.first())
    }
}
