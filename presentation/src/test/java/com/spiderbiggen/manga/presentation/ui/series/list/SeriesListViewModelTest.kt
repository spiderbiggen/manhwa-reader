package com.spiderbiggen.manga.presentation.ui.series.list

import arrow.core.Either
import arrow.core.left
import arrow.core.right
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.series.Series
import com.spiderbiggen.manga.domain.model.series.SeriesFilter
import com.spiderbiggen.manga.domain.model.series.SeriesForOverview
import com.spiderbiggen.manga.domain.usecase.favorite.ToggleFavorite
import com.spiderbiggen.manga.domain.usecase.remote.UpdateStateFromRemote
import com.spiderbiggen.manga.domain.usecase.series.GetOverviewSeries
import com.spiderbiggen.manga.domain.usecase.series.SeriesFilterSettings
import com.spiderbiggen.manga.presentation.ui.series.list.model.SeriesScreenState
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.time.Instant
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SeriesListViewModelTest {
    @Test
    fun `given no chosen filters when state is collected then all series remain in source order`() =
        runBlocking {
            val source = listOf(overview("first"), overview("second", isRead = true))

            val state =
                viewModel(series = source).state.first { it.state is SeriesScreenState.Ready }
            val readyState = state.state as SeriesScreenState.Ready

            assertEquals(listOf("first", "second"), readyState.series.map { it.id.value })
            assertEquals(emptyList<SeriesFilter>(), state.activeFilters.toList())
        }

    @Test
    fun `given unread filter when state is collected then only unread series remain`() =
        runBlocking {
            val source = listOf(overview("unread"), overview("read", isRead = true))
            val filters = FakeFilterSettings(SeriesFilter.Unread)

            val state =
                viewModel(filters, source).state.first {
                    it.state is SeriesScreenState.Ready
                }
            val readyState = state.state as SeriesScreenState.Ready

            assertEquals(listOf("unread"), readyState.series.map { it.id.value })
        }

    @Test
    fun `given favorites filter when state is collected then only favorite series remain`() =
        runBlocking {
            val source = listOf(overview("favorite", isFavorite = true), overview("other"))
            val filters = FakeFilterSettings(SeriesFilter.Favorites)

            val state =
                viewModel(filters, source).state.first {
                    it.state is SeriesScreenState.Ready
                }
            val readyState = state.state as SeriesScreenState.Ready

            assertEquals(listOf("favorite"), readyState.series.map { it.id.value })
        }

    @Test
    fun `given unread and favorites filters when state is collected then predicates use AND semantics`() =
        runBlocking {
            val source =
                listOf(
                    overview("unread-favorite", isFavorite = true),
                    overview("read-favorite", isRead = true, isFavorite = true),
                    overview("unread-not-favorite"),
                )
            val filters = FakeFilterSettings(SeriesFilter.Unread, SeriesFilter.Favorites)

            val state =
                viewModel(filters, source).state.first {
                    it.state is SeriesScreenState.Ready
                }
            val readyState = state.state as SeriesScreenState.Ready

            assertEquals(listOf("unread-favorite"), readyState.series.map { it.id.value })
        }

    @Test
    fun `given a filter when it is enabled then it is remembered`() = runBlocking {
        val filters = FakeFilterSettings()

        viewModel(filters).onAction(SeriesListAction.SetFilter(SeriesFilter.Unread, enabled = true))

        val _ = withTimeout(5_000) { filters.active.first { it == setOf(SeriesFilter.Unread) } }
    }

    @Test
    fun `given active filters when one is disabled then the other stays`() = runBlocking {
        val filters = FakeFilterSettings(SeriesFilter.Unread, SeriesFilter.Favorites)

        viewModel(filters)
            .onAction(SeriesListAction.SetFilter(SeriesFilter.Unread, enabled = false))

        val _ = withTimeout(5_000) { filters.active.first { it == setOf(SeriesFilter.Favorites) } }
    }

    @Test
    fun `given active filters when cleared then none is active`() = runBlocking {
        val filters = FakeFilterSettings(SeriesFilter.Unread, SeriesFilter.Favorites)

        viewModel(filters).onAction(SeriesListAction.ClearFilters)

        val _ = withTimeout(5_000) { filters.active.first { it.isEmpty() } }
    }

    @Test
    fun `given filters that cannot be saved when one is chosen then it is reported`() =
        runBlocking {
            val viewModel = viewModel(FakeFilterSettings(failure = AppError.Remote.NoConnection()))
            val notice =
                async(start = CoroutineStart.UNDISPATCHED) { viewModel.snackbarFlow.first() }

            viewModel.onAction(SeriesListAction.SetFilter(SeriesFilter.Unread, enabled = true))

            assertEquals(
                FormatAppError()(AppError.Remote.NoConnection()),
                withTimeout(5_000) { notice.await() }.message,
            )
        }

    @Test
    fun `when refresh action is dispatched then remote update skips cache`() {
        val completed = CountDownLatch(1)
        var skipCache = false
        val viewModel =
            viewModel(
                onRefresh = { value ->
                    skipCache = value
                    completed.countDown()
                }
            )

        viewModel.onAction(SeriesListAction.Refresh)

        assertTrue(completed.await(5, TimeUnit.SECONDS))
        assertTrue(skipCache)
    }

    @Test
    fun `when favorite action is dispatched then favorite use case receives series id`() {
        val completed = CountDownLatch(1)
        val expectedId = SeriesId("favorite")
        var actualId: SeriesId? = null
        val viewModel =
            viewModel(
                onFavoriteClicked = { id ->
                    actualId = id
                    completed.countDown()
                }
            )

        viewModel.onAction(SeriesListAction.FavoriteClicked(expectedId))

        assertTrue(completed.await(5, TimeUnit.SECONDS))
        assertEquals(expectedId, actualId)
    }

    private fun viewModel(
        filters: SeriesFilterSettings = FakeFilterSettings(),
        series: List<SeriesForOverview> = emptyList(),
        onFavoriteClicked: (SeriesId) -> Unit = {},
        onRefresh: (Boolean) -> Unit = {},
    ) =
        SeriesListViewModel(
            getOverviewSeries = GetOverviewSeries { flowOf(series) },
            mapSeriesListViewData = MapSeriesListViewData(),
            toggleFavorite =
                ToggleFavorite { id ->
                    onFavoriteClicked(id)
                    false.right()
                },
            updateStateFromRemote =
                UpdateStateFromRemote { skipCache ->
                    onRefresh(skipCache)
                    Unit.right()
                },
            formatAppError = FormatAppError(),
            filterSettings = filters,
        )

    private fun overview(
        id: String,
        isRead: Boolean = false,
        isFavorite: Boolean = false,
    ) =
        SeriesForOverview(
            series =
                Series(
                    sources = persistentListOf("test"),
                    id = SeriesId(id),
                    title = id,
                    coverImage = "",
                    dominantColor = null,
                    description = null,
                    status = "Ongoing",
                    updatedAt = Instant.parse("2024-01-01T00:00:00Z"),
                ),
            isFavorite = isFavorite,
            isRead = isRead,
            lastChapterId = ChapterId("chapter-$id"),
            readChapterCount = 0,
            totalChapterCount = 1,
        )
}

private class FakeFilterSettings(
    vararg initial: SeriesFilter,
    private val failure: AppError? = null,
) : SeriesFilterSettings {
    override val active = MutableStateFlow(initial.toSet())

    override suspend fun set(filter: SeriesFilter, enabled: Boolean): Either<AppError, Unit> =
        change(if (enabled) active.value + filter else active.value - filter)

    override suspend fun clear(): Either<AppError, Unit> = change(emptySet())

    private fun change(filters: Set<SeriesFilter>): Either<AppError, Unit> {
        failure?.let {
            return it.left()
        }
        active.value = filters
        return Unit.right()
    }
}
