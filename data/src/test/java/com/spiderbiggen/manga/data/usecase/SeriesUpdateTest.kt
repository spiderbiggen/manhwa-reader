package com.spiderbiggen.manga.data.usecase

import arrow.core.Either
import com.spiderbiggen.manga.data.source.local.repository.ChapterRepository
import com.spiderbiggen.manga.data.source.local.repository.FavoritesRepository
import com.spiderbiggen.manga.data.source.local.repository.ReadRepository
import com.spiderbiggen.manga.data.source.local.repository.SeriesRepository
import com.spiderbiggen.manga.data.source.local.room.FakeLegacyStateDao
import com.spiderbiggen.manga.data.source.local.room.FakeLocalChapterDao
import com.spiderbiggen.manga.data.source.local.room.FakeLocalSeriesDao
import com.spiderbiggen.manga.data.source.local.room.FakeSeriesFavoriteDao
import com.spiderbiggen.manga.data.source.local.room.FakeSeriesReadDao
import com.spiderbiggen.manga.data.source.local.room.FakeSeriesSourceDao
import com.spiderbiggen.manga.data.source.local.room.model.chapter.ChapterKey
import com.spiderbiggen.manga.data.source.local.room.model.chapter.NO_SUB_INDEX
import com.spiderbiggen.manga.data.source.local.room.model.legacy.LegacyFavoriteEntity
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesFavoriteEntity
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesSourceEntity
import com.spiderbiggen.manga.data.source.remote.impl.SeriesServiceImpl
import com.spiderbiggen.manga.data.source.remote.model.LegacyMangaId
import com.spiderbiggen.manga.data.source.remote.usecase.GetRemoteSeries
import com.spiderbiggen.manga.data.source.remote.usecase.GetRemoteSeriesChapters
import com.spiderbiggen.manga.data.usecase.chapter.GetChapterImagesImpl
import com.spiderbiggen.manga.data.usecase.chapter.GetChapterImpl
import com.spiderbiggen.manga.data.usecase.chapter.GetOverviewChaptersImpl
import com.spiderbiggen.manga.data.usecase.chapter.GetSurroundingChaptersImpl
import com.spiderbiggen.manga.data.usecase.chapter.UpdateChaptersFromRemoteImpl
import com.spiderbiggen.manga.data.usecase.chapter.mapper.ToDomainChapter
import com.spiderbiggen.manga.data.usecase.chapter.mapper.ToLocalChapter
import com.spiderbiggen.manga.data.usecase.favorite.IsFavoriteFlowImpl
import com.spiderbiggen.manga.data.usecase.favorite.ToggleFavoriteImpl
import com.spiderbiggen.manga.data.usecase.read.IsReadImpl
import com.spiderbiggen.manga.data.usecase.read.SetReadImpl
import com.spiderbiggen.manga.data.usecase.read.SetReadUpToChapterImpl
import com.spiderbiggen.manga.data.usecase.read.ToggleReadImpl
import com.spiderbiggen.manga.data.usecase.remote.MigrateLegacyState
import com.spiderbiggen.manga.data.usecase.remote.UpdateStateFromRemoteImpl
import com.spiderbiggen.manga.data.usecase.series.GetOverviewSeriesImpl
import com.spiderbiggen.manga.data.usecase.series.GetSeriesImpl
import com.spiderbiggen.manga.data.usecase.series.UpdateSeriesFromRemoteImpl
import com.spiderbiggen.manga.data.usecase.series.mapper.ToDomainSeries
import com.spiderbiggen.manga.data.usecase.series.mapper.ToHomeCandidate
import com.spiderbiggen.manga.data.usecase.series.mapper.ToLocalSeries
import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.usecase.user.SynchronizeWithRemote
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import java.util.Collections
import kotlin.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private const val SERIES_LIST =
    """[{"id":"series","title":"Title","description":"","cover":"","status":"Ongoing",""" +
        """"sources":["Asura"],"updated_at":"2026-01-02T00:00:00Z",""" +
        """"last_chapter_updated_at":"2026-01-02T00:00:00Z"}]"""

private fun chapter(id: String, index: Int) =
    """{"id":"$id","source":"Asura","base_url":"https://x/$id","images":2,"index":$index,""" +
        """"updated_at":"2026-01-01T00:00:00Z","alternatives":""" +
        """[{"id":"$id-flame","source":"Flame","base_url":"https://x/$id-flame","images":1}]}"""

/** Fetches series and their chapters and reads them back through the use cases. */
class SeriesUpdateTest {
    private val series = SeriesId("series")
    private val requests = Collections.synchronizedList(mutableListOf<HttpRequestData>())
    private var chapters = "[${chapter("two", 2)},${chapter("one", 1)}]"
    private var legacyStatus = HttpStatusCode.OK

    private val client =
        HttpClient(
            MockEngine { request ->
                requests += request
                val path = request.url.encodedPath
                val (status, body) =
                    when {
                        path.endsWith("/chapters") -> HttpStatusCode.OK to chapters
                        path.endsWith("/legacy-ids") ->
                            legacyStatus to """{"mangas":{},"chapters":[]}"""
                        else -> HttpStatusCode.OK to SERIES_LIST
                    }
                respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))
            }
        ) {
            expectSuccess = true
            defaultRequest { url("https://example.com/") }
            install(HttpTimeout)
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        explicitNulls = false
                    }
                )
            }
        }

    private val service = SeriesServiceImpl(client)
    private val chapterDao = FakeLocalChapterDao()
    private val seriesDao = FakeLocalSeriesDao()
    private val favoriteDao = FakeSeriesFavoriteDao()
    private val readDao = FakeSeriesReadDao()
    private val sourceDao = FakeSeriesSourceDao()
    private var synchronizations = 0
    private val synchronize = SynchronizeWithRemote {
        synchronizations++
        Either.Right(Unit)
    }

    private val seriesRepository =
        SeriesRepository(seriesDao, ToDomainSeries(), ToHomeCandidate(ToDomainSeries()))
    private val chapterRepository = ChapterRepository(chapterDao, sourceDao, ToDomainChapter())
    private val favoritesRepository = FavoritesRepository(favoriteDao)
    private val readRepository = ReadRepository(readDao)

    private val updateSeries =
        UpdateSeriesFromRemoteImpl(GetRemoteSeries(service), seriesRepository, ToLocalSeries())
    private val updateChapters =
        UpdateChaptersFromRemoteImpl(
            GetRemoteSeriesChapters(service),
            seriesRepository,
            chapterRepository,
            ToLocalChapter(),
        )

    @Test
    fun `given stored series when updating then only newer ones are asked for`() = runBlocking {
        assertEquals(Either.Right(Unit), updateSeries(skipCache = false))
        assertEquals(Either.Right(Unit), updateSeries(skipCache = true))

        assertEquals("/api/v2/series", requests.last().url.encodedPath)
        assertEquals("2026-01-02T00:00:00Z", requests.last().url.parameters["since"])
        assertEquals("max-age=0", requests.last().headers[HttpHeaders.CacheControl])
        val overview = GetOverviewSeriesImpl(seriesRepository)().first().single()
        assertEquals(series, overview.series.id)
        assertEquals(series, GetSeriesImpl(seriesRepository)(series).first()?.series?.id)
    }

    @Test
    fun `given stored chapters when updating then newer ones are added`() = runBlocking {
        assertEquals(Either.Right(Unit), updateChapters(series, skipCache = false))
        chapters = "[${chapter("three", 3)}]"

        assertEquals(Either.Right(Unit), updateChapters(series, skipCache = false))

        assertEquals("2026-01-01T00:00:00Z", requests.last().url.parameters["since"])
        assertEquals(3, GetOverviewChaptersImpl(chapterRepository)(series).first().size)
        assertTrue(seriesDao.synced.isEmpty())
    }

    @Test
    fun `given the cache is skipped when updating chapters then all of them are replaced`() =
        runBlocking {
            val _ = updateSeries(skipCache = false)
            val _ = updateChapters(series, skipCache = false)
            chapters = "[${chapter("three", 3)}]"

            assertEquals(Either.Right(Unit), updateChapters(series, skipCache = true))

            assertEquals(null, requests.last().url.parameters["since"])
            assertEquals(listOf(ChapterId("three")), chapterDao.rows.values.map { it.id })
            assertEquals(Instant.parse("2026-01-02T00:00:00Z"), seriesDao.synced[series])
        }

    @Test
    fun `given a preferred source when opening a chapter then its images are used`() = runBlocking {
        val _ = updateChapters(series, skipCache = false)
        val images = GetChapterImagesImpl(chapterRepository)

        assertEquals(
            listOf("https://x/one/images/0", "https://x/one/images/1"),
            images(ChapterId("one")).getOrNull(),
        )
        sourceDao.insert(listOf(SeriesSourceEntity(series, "Flame")))
        assertEquals(listOf("https://x/one-flame/images/0"), images(ChapterId("one")).getOrNull())
        assertTrue(images(ChapterId("unknown")).isLeft())
    }

    @Test
    fun `given chapters when marking them read then the chapter number is stored`() = runBlocking {
        val _ = updateChapters(series, skipCache = false)
        val key = ChapterKey(series, 1, NO_SUB_INDEX)
        val toggle = ToggleReadImpl(chapterRepository, readRepository, synchronize)

        assertEquals(Either.Right(true), toggle(ChapterId("one")))
        assertEquals(Either.Right(false), toggle(ChapterId("one")))
        val set = SetReadImpl(chapterRepository, readRepository, synchronize)
        assertEquals(Either.Right(Unit), set(ChapterId("one"), true))

        assertEquals(true, readDao.rows.getValue(key).isRead)
        assertEquals(true, readDao.rows.getValue(key).needsSync)
        assertEquals(false, IsReadImpl(readRepository)(ChapterId("one")).first())
        val upTo = SetReadUpToChapterImpl(chapterRepository, readRepository, synchronize)
        assertEquals(Either.Right(Unit), upTo(ChapterId("two")))
        assertEquals(4, synchronizations)
        val surrounding = GetSurroundingChaptersImpl(chapterRepository)(ChapterId("one"))
        assertEquals(ChapterId("two"), surrounding.getOrNull()?.next)
        val opened = GetChapterImpl(chapterRepository)(ChapterId("one")).first()
        assertEquals(ChapterId("one"), opened?.chapter?.id)
    }

    @Test
    fun `given a series when toggling its favorite then it is stored to be sent`() = runBlocking {
        val toggle = ToggleFavoriteImpl(favoritesRepository, synchronize)

        assertEquals(Either.Right(true), toggle(series))

        assertEquals(true, favoriteDao.rows.getValue(series).needsSync)
        assertEquals(true, IsFavoriteFlowImpl(favoritesRepository)(series).first())
    }

    @Test
    fun `given an out of date favorite when updating the state then its chapters are fetched`() =
        runBlocking {
            favoriteDao.insert(listOf(SeriesFavoriteEntity(series, true)))
            seriesDao.outOfDate = listOf(series, SeriesId("other"))

            assertEquals(
                Either.Right(Unit),
                updateState(FakeLegacyStateDao())(skipCache = false, onCoreSynced = {}),
            )

            assertEquals(
                listOf("/api/v2/series", "/api/v2/series/series/chapters"),
                requests.map { it.url.encodedPath },
            )
            assertEquals(2, chapterDao.rows.size)
        }

    @Test
    fun `given an out of date favorite when updating the state then the core is reported before its chapters`() =
        runBlocking {
            favoriteDao.insert(listOf(SeriesFavoriteEntity(series, true)))
            seriesDao.outOfDate = listOf(series)
            var requestsAtCore: List<String>? = null

            val result =
                updateState(FakeLegacyStateDao())(
                    skipCache = false,
                    onCoreSynced = { requestsAtCore = requests.map { it.url.encodedPath } },
                )

            assertEquals(Either.Right(Unit), result)
            assertEquals(listOf("/api/v2/series"), requestsAtCore)
        }

    @Test
    fun `given legacy state that can't be moved when updating then the rest is still updated`() =
        runBlocking {
            legacyStatus = HttpStatusCode.InternalServerError
            val legacy =
                FakeLegacyStateDao(
                    favorites =
                        listOf(
                            LegacyFavoriteEntity(
                                LegacyMangaId(series.value),
                                true,
                                Instant.fromEpochSeconds(0),
                            )
                        )
                )

            assertTrue(updateState(legacy)(skipCache = false, onCoreSynced = {}).isLeft())

            assertEquals(1, synchronizations)
            assertEquals(1, seriesDao.rows.size)
        }

    private fun updateState(legacy: FakeLegacyStateDao) =
        UpdateStateFromRemoteImpl(
            favoritesRepository,
            seriesRepository,
            MigrateLegacyState(service, legacy),
            updateSeries,
            updateChapters,
            synchronize,
        )
}
