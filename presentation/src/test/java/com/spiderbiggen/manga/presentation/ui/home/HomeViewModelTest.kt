package com.spiderbiggen.manga.presentation.ui.home

import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.home.HomeCandidate
import com.spiderbiggen.manga.domain.model.home.HomeShelves
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.series.Series
import com.spiderbiggen.manga.domain.usecase.home.GetHomeShelves
import com.spiderbiggen.manga.domain.usecase.remote.RemoteSync
import com.spiderbiggen.manga.domain.usecase.remote.SyncStatus
import com.spiderbiggen.manga.presentation.ui.home.model.HomeScreenState
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import kotlin.time.Instant
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.flow.transformWhile
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeViewModelTest {
    private val shelves = MutableStateFlow(HomeShelves.Empty)
    private val sync = FakeRemoteSync()

    @Test
    fun `given nothing stored when the first sync has not stored the core then it is loading`() =
        runBlocking {
            sync.state.value = SyncStatus.Syncing(coreSynced = false)
            val viewModel = viewModel()
            val states = collectUntil(viewModel) { it == HomeScreenState.Empty }

            // Chapters of the favorites are still coming, but there are no series at all.
            sync.state.value = SyncStatus.Syncing(coreSynced = true)

            assertEquals(listOf(HomeScreenState.Loading, HomeScreenState.Empty), states.await())
        }

    @Test
    fun `given nothing stored when no sync is known yet then it is loading and then empty`() =
        runBlocking {
            val viewModel = viewModel()
            val states = collectUntil(viewModel) { it == HomeScreenState.Empty }

            sync.state.value = SyncStatus.Synced

            assertEquals(listOf(HomeScreenState.Loading, HomeScreenState.Empty), states.await())
        }

    @Test
    fun `given nothing stored when the sync fails then the error is shown`() = runBlocking {
        val error = AppError.Remote.NoConnection()
        val viewModel = viewModel()
        val states = collectUntil(viewModel) { it is HomeScreenState.Error }

        sync.state.value = SyncStatus.Failed("run", error)

        assertEquals(
            HomeScreenState.Error(FormatAppError()(error)),
            states.await().last(),
        )
    }

    @Test
    fun `given stored series when a sync is running then the shelves show at once`() = runBlocking {
        shelves.value = HomeShelves.Empty.copy(continueReading = persistentListOf(candidate("a")))
        sync.state.value = SyncStatus.Syncing(coreSynced = false)

        val state = withTimeout(5_000) { viewModel().state.first { it is HomeScreenState.Content } }

        assertEquals(
            listOf("a"),
            (state as HomeScreenState.Content).shelves.continueReading.map { it.title },
        )
    }

    @Test
    fun `given stored series when the sync fails then the shelves stay`() = runBlocking {
        shelves.value = HomeShelves.Empty.copy(continueReading = persistentListOf(candidate("a")))
        sync.state.value = SyncStatus.Failed("run", AppError.Remote.NoConnection())

        val state =
            withTimeout(5_000) { viewModel().state.first { it !is HomeScreenState.Loading } }

        assertTrue(state is HomeScreenState.Content)
    }

    @Test
    fun `when retried then the sync is refreshed`() {
        viewModel().onRetry()

        assertEquals(1, sync.refreshes)
    }

    private fun viewModel() =
        HomeViewModel(
            getHomeShelves = GetHomeShelves { shelves },
            mapHomeViewData = MapHomeViewData(),
            remoteSync = sync,
            formatAppError = FormatAppError(),
        )

    /** Collects the states from the start until one satisfies [last], which is included. */
    private fun CoroutineScope.collectUntil(
        viewModel: HomeViewModel,
        last: (HomeScreenState) -> Boolean,
    ): Deferred<List<HomeScreenState>> =
        async(start = CoroutineStart.UNDISPATCHED) {
            withTimeout(5_000) {
                viewModel.state
                    .transformWhile { state ->
                        emit(state)
                        !last(state)
                    }
                    .toList()
            }
        }

    private fun candidate(id: String) =
        HomeCandidate(
            series =
                Series(
                    sources = persistentListOf(),
                    id = SeriesId(id),
                    title = id,
                    coverImage = "cover",
                    dominantColor = null,
                    description = null,
                    status = "",
                    updatedAt = Instant.fromEpochSeconds(0),
                ),
            isFavorite = false,
            readChapterCount = 1,
            totalChapterCount = 5,
            lastReadAt = null,
            genres = persistentListOf(),
            rating = null,
            recommendations = persistentListOf(),
            latestChapter = null,
            firstReleaseDate = null,
            latestReleaseDate = null,
            hiatusFrom = null,
            returnedAt = null,
            lastReadChapter = 1,
        )
}

private class FakeRemoteSync : RemoteSync {
    val state = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    var refreshes = 0
        private set

    override val status: Flow<SyncStatus>
        get() = state

    override fun sync() = Unit

    override fun refresh() {
        refreshes++
    }
}
