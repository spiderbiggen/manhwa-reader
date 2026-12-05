package com.spiderbiggen.manga.data.source.local.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.spiderbiggen.manga.domain.model.manga.MangaFilter
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Real DataStore files cannot be replaced atomically on Windows JVMs. */
private class InMemoryPreferences : DataStore<Preferences> {
    private val state = MutableStateFlow(emptyPreferences())
    private val mutex = Mutex()

    override val data: Flow<Preferences> = state

    override suspend fun updateData(
        transform: suspend (t: Preferences) -> Preferences
    ): Preferences = mutex.withLock {
        transform(state.value).also { state.value = it }
    }
}

private object BrokenPreferences : DataStore<Preferences> {
    override val data: Flow<Preferences> = flow { throw IOException("unreadable") }

    override suspend fun updateData(
        transform: suspend (t: Preferences) -> Preferences
    ): Preferences = throw IOException("unwritable")
}

class MangaFilterPreferencesTest {
    private val store = InMemoryPreferences()
    private val settings = MangaFilterPreferences(store)

    @Test
    fun `given nothing stored when read then no filter is active`() = runBlocking {
        assertEquals(emptySet<MangaFilter>(), settings.active.first())
    }

    @Test
    fun `given chosen filters when read again later then they are remembered`() = runBlocking {
        assertTrue(settings.set(MangaFilter.Unread, enabled = true).isRight())
        assertTrue(settings.set(MangaFilter.Favorites, enabled = true).isRight())

        val later = MangaFilterPreferences(store)

        assertEquals(setOf(MangaFilter.Unread, MangaFilter.Favorites), later.active.first())
    }

    @Test
    fun `given two filters when one is disabled then the other stays`() = runBlocking {
        val _ = settings.set(MangaFilter.Unread, enabled = true)
        val _ = settings.set(MangaFilter.Favorites, enabled = true)

        val _ = settings.set(MangaFilter.Unread, enabled = false)

        assertEquals(setOf(MangaFilter.Favorites), settings.active.first())
    }

    @Test
    fun `given active filters when cleared then none is active`() = runBlocking {
        val _ = settings.set(MangaFilter.Unread, enabled = true)

        assertTrue(settings.clear().isRight())

        assertEquals(emptySet<MangaFilter>(), settings.active.first())
    }

    @Test
    fun `given an unknown stored filter when read then it is ignored`() = runBlocking {
        val _ = store.edit {
            it[stringSetPreferencesKey("active_filters")] = setOf("future", "unread")
        }

        assertEquals(setOf(MangaFilter.Unread), settings.active.first())
    }

    @Test
    fun `given an unreadable store when used then no filter is active and writing fails`() =
        runBlocking {
            val broken = MangaFilterPreferences(BrokenPreferences)

            assertEquals(emptySet<MangaFilter>(), broken.active.first())
            assertTrue(broken.set(MangaFilter.Unread, enabled = true).isLeft())
        }
}
