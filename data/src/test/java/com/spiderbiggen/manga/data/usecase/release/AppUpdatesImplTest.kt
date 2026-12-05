package com.spiderbiggen.manga.data.usecase.release

import com.spiderbiggen.manga.data.source.local.preferences.AppUpdateStore
import com.spiderbiggen.manga.data.source.local.preferences.AvailableUpdate
import com.spiderbiggen.manga.data.source.local.preferences.StoredUpdateState
import com.spiderbiggen.manga.data.source.remote.AppReleaseService
import com.spiderbiggen.manga.data.source.remote.model.AppReleaseEntity
import com.spiderbiggen.manga.data.source.remote.model.AppReleasesEntity
import com.spiderbiggen.manga.data.source.remote.model.ReleaseChangeEntity
import com.spiderbiggen.manga.domain.model.release.ChangeKind
import com.spiderbiggen.manga.domain.model.release.UpdateNotice
import java.io.IOException
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdatesImplTest {
    private val now = Instant.parse("2026-12-05T12:00:00Z")

    @Test
    fun `given a newer release when checked then an update is offered`() = runBlocking {
        val updates = updates(FakeService(available("1.35.0")))

        assertTrue(updates.check().isRight())

        assertEquals(
            UpdateNotice.Available("1.35.0", "https://example.com/1.35.0", null),
            updates.notice.first(),
        )
    }

    @Test
    fun `given no newer release when checked then nothing is offered`() = runBlocking {
        val updates = updates(FakeService(upToDate()))

        assertTrue(updates.check().isRight())

        assertNull(updates.notice.first())
    }

    @Test
    fun `given the first launch when checked then it is not shown as an update`() = runBlocking {
        val store = FakeStore()
        val updates = updates(FakeService(upToDate()), store)

        assertTrue(updates.check().isRight())

        assertEquals("1.34.0", store.state.value.lastSeenVersion)
        assertNull(updates.notice.first())
    }

    @Test
    fun `given a recent check when checked again then the server is not asked`() = runBlocking {
        val service = FakeService(available("1.35.0"))
        val store = FakeStore()
        val updates = updates(service, store)

        assertTrue(updates.check().isRight())
        assertTrue(updates.check().isRight())

        assertEquals(1, service.requests)
    }

    @Test
    fun `given an old check when checked then the server is asked again`() = runBlocking {
        val service = FakeService(available("1.35.0"))
        val store =
            FakeStore(
                StoredUpdateState(
                    checkedFor = "1.34.0",
                    checkedAt = now - 7.hours,
                    lastSeenVersion = "1.34.0",
                )
            )

        assertTrue(updates(service, store).check().isRight())

        assertEquals(1, service.requests)
    }

    @Test
    fun `given a check for another version when checked then the server is asked again`() =
        runBlocking {
            val service = FakeService(upToDate())
            val store =
                FakeStore(
                    StoredUpdateState(
                        checkedFor = "1.33.0",
                        checkedAt = now,
                        lastSeenVersion = "1.33.0",
                        available = AvailableUpdate("1.34.0", "https://example.com", null),
                    )
                )
            val updates = updates(service, store)

            assertTrue(updates.check().isRight())

            assertEquals(1, service.requests)
            assertEquals(UpdateNotice.Updated("1.34.0"), updates.notice.first())
        }

    @Test
    fun `given the server fails when checked then the error is returned and nothing is stored`() =
        runBlocking {
            val store = FakeStore(StoredUpdateState(lastSeenVersion = "1.34.0"))
            val updates = updates(FakeService(failure = IOException("offline")), store)

            assertTrue(updates.check().isLeft())

            assertNull(store.state.value.checkedAt)
            assertNull(updates.notice.first())
        }

    @Test
    fun `given a dismissed update when it is the latest then nothing is shown`() = runBlocking {
        val updates = updates(FakeService(available("1.35.0")))
        assertTrue(updates.check().isRight())

        assertTrue(updates.dismiss().isRight())

        assertNull(updates.notice.first())
    }

    @Test
    fun `given a dismissed update when a newer one is released then it is shown again`() =
        runBlocking {
            val store =
                FakeStore(
                    StoredUpdateState(
                        available = AvailableUpdate("1.36.0", "https://example.com/1.36.0", null),
                        checkedFor = "1.34.0",
                        checkedAt = now,
                        dismissedVersion = "1.35.0",
                        lastSeenVersion = "1.34.0",
                    )
                )

            assertEquals(
                UpdateNotice.Available("1.36.0", "https://example.com/1.36.0", null),
                updates(FakeService(upToDate()), store).notice.first(),
            )
        }

    @Test
    fun `given an update since the last look when acknowledged then the notice goes away`() =
        runBlocking {
            val store = FakeStore(StoredUpdateState(lastSeenVersion = "1.33.1"))
            val updates = updates(FakeService(upToDate()), store)
            assertEquals(UpdateNotice.Updated("1.34.0"), updates.notice.first())

            assertTrue(updates.acknowledge().isRight())

            assertNull(updates.notice.first())
        }

    @Test
    fun `given the update was installed when the notice is built then it is no longer offered`() {
        val state =
            StoredUpdateState(
                available = AvailableUpdate("1.34.0", "https://example.com", null),
                checkedFor = "1.34.0",
                lastSeenVersion = "1.34.0",
            )

        assertNull(state.toNotice("1.34.0"))
    }

    @Test
    fun `given a changelog response when mapped then unknown kinds are left out`() {
        val entity =
            AppReleasesEntity(
                updateAvailable = false,
                releases =
                    listOf(
                        AppReleaseEntity(
                            version = "1.34.0",
                            publishedAt = now,
                            url = "https://example.com",
                            changes =
                                listOf(
                                    ReleaseChangeEntity("feature", "Add a thing"),
                                    ReleaseChangeEntity("security", "From the future"),
                                    ReleaseChangeEntity("performance", "Faster"),
                                ),
                        )
                    ),
            )

        val changes = entity.toDomain().releases.single().changes

        assertEquals(
            listOf(ChangeKind.Feature to "Add a thing", ChangeKind.Performance to "Faster"),
            changes.map { it.kind to it.summary },
        )
    }

    private fun updates(service: AppReleaseService, store: FakeStore = FakeStore()) =
        AppUpdatesImpl(service, store, "1.34.0", clock = FixedClock(now))

    private fun available(version: String) =
        AppReleasesEntity(
            latest = AppReleaseEntity(version, now, "https://example.com/$version"),
            updateAvailable = true,
        )

    private fun upToDate() =
        AppReleasesEntity(
            latest = AppReleaseEntity("1.34.0", now, "https://example.com/1.34.0"),
            updateAvailable = false,
        )
}

private class FixedClock(private val now: Instant) : Clock {
    override fun now(): Instant = now
}

private class FakeService(
    private val response: AppReleasesEntity? = null,
    private val failure: Throwable? = null,
) : AppReleaseService {
    var requests = 0

    override suspend fun getReleases(installed: String, from: String?): AppReleasesEntity {
        requests++
        failure?.let { throw it }
        return response ?: error("no response set")
    }
}

private class FakeStore(initial: StoredUpdateState = StoredUpdateState()) : AppUpdateStore {
    override val state = MutableStateFlow(initial)

    override suspend fun saveCheck(
        installed: String,
        checkedAt: Instant,
        available: AvailableUpdate?,
    ) {
        state.value =
            state.value.copy(checkedFor = installed, checkedAt = checkedAt, available = available)
    }

    override suspend fun dismiss(version: String) {
        state.value = state.value.copy(dismissedVersion = version)
    }

    override suspend fun setLastSeen(version: String) {
        state.value = state.value.copy(lastSeenVersion = version)
    }
}
