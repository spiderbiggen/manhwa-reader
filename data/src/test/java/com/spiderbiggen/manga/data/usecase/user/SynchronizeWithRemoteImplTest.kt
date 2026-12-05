package com.spiderbiggen.manga.data.usecase.user

import arrow.core.Either
import arrow.core.right
import com.spiderbiggen.manga.data.source.local.preferences.AuthenticationPreferences
import com.spiderbiggen.manga.data.source.local.preferences.SERIES_API_VERSION
import com.spiderbiggen.manga.data.source.local.repository.AuthenticationStore
import com.spiderbiggen.manga.data.source.local.repository.SynchronizationStore
import com.spiderbiggen.manga.data.source.local.room.FakeSeriesFavoriteDao
import com.spiderbiggen.manga.data.source.local.room.FakeSeriesReadDao
import com.spiderbiggen.manga.data.source.local.room.FakeSeriesSourceDao
import com.spiderbiggen.manga.data.source.remote.UserService
import com.spiderbiggen.manga.data.source.remote.model.auth.TokenEntity
import com.spiderbiggen.manga.data.source.remote.model.user.FavoriteState
import com.spiderbiggen.manga.data.source.remote.model.user.SeriesReadState
import com.spiderbiggen.manga.data.source.remote.model.user.SourceState
import com.spiderbiggen.manga.data.source.remote.model.user.UserEntity
import com.spiderbiggen.manga.data.usecase.auth.FakeAuthenticationStore
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.id.MangaId
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

private val TOKEN = TokenEntity("token", Instant.fromEpochSeconds(0))

class SynchronizeWithRemoteImplTest {
    private val fetchedSince = mutableListOf<Instant?>()

    @Test
    fun `given a session from before series when synchronizing then everything is fetched`() =
        runBlocking {
            val store = store(lastSynchronization = Clock.System.now(), version = 1)

            assertEquals(Either.Right(Unit), synchronize(store)(ignoreInterval = false))

            assertEquals(listOf<Instant?>(null), fetchedSince)
            assertEquals(1, store.saved.size)
        }

    @Test
    fun `given a recent synchronization when synchronizing then it waits unless asked to`() =
        runBlocking {
            val last = Clock.System.now()
            val store = store(last, SERIES_API_VERSION)
            val synchronize = synchronize(store)

            assertEquals(Either.Right(Unit), synchronize(ignoreInterval = false))
            assertEquals(emptyList<Instant?>(), fetchedSince)
            assertEquals(Either.Right(Unit), synchronize(ignoreInterval = true))
            assertEquals(listOf<Instant?>(last), fetchedSince)
        }

    @Test
    fun `given no session when synchronizing then nothing happens`() = runBlocking {
        val store = FakeSynchronizationStore(null)

        assertEquals(Either.Right(Unit), synchronize(store)(ignoreInterval = true))

        assertNull(fetchedSince.firstOrNull())
        assertEquals(emptyList<Instant>(), store.saved)
    }

    private fun store(lastSynchronization: Instant, version: Int) =
        FakeSynchronizationStore(
            AuthenticationPreferences.Authenticated(
                TOKEN,
                TOKEN,
                lastSynchronizationTime = lastSynchronization,
                synchronizedApiVersion = version,
            )
        )

    private fun synchronize(store: SynchronizationStore) =
        SynchronizeWithRemoteImpl(
            store,
            SynchronizeState(
                service,
                FakeSeriesFavoriteDao(),
                FakeSeriesReadDao(),
                FakeSeriesSourceDao(),
            ),
        )

    private val service =
        object : UserService {
            override suspend fun getSelf(): UserEntity = error("not used")

            override suspend fun updateImage(avatar: ByteArray) = error("not used")

            override suspend fun getFavorites(since: Instant?): Map<MangaId, FavoriteState> {
                fetchedSince += since
                return emptyMap()
            }

            override suspend fun updateFavorites(updates: Map<MangaId, FavoriteState>) =
                error("nothing to send")

            override suspend fun getReads(since: Instant?) = emptyList<SeriesReadState>()

            override suspend fun updateReads(updates: List<SeriesReadState>) =
                error("nothing to send")

            override suspend fun getSources(since: Instant?) = emptyMap<MangaId, SourceState>()

            override suspend fun updateSources(updates: Map<MangaId, SourceState>) =
                error("nothing to send")
        }
}

private class FakeSynchronizationStore(
    private val state: AuthenticationPreferences.Authenticated?
) : SynchronizationStore, AuthenticationStore by FakeAuthenticationStore() {
    val saved = mutableListOf<Instant>()

    override suspend fun getAuthenticatedState():
        Either<AppError, AuthenticationPreferences.Authenticated?> = state.right()

    override suspend fun saveLastSynchronizationTime(time: Instant): Either<AppError, Unit> {
        saved += time
        return Unit.right()
    }
}
