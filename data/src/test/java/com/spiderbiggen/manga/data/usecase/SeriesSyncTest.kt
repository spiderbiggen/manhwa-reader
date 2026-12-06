package com.spiderbiggen.manga.data.usecase

import arrow.core.Either
import com.spiderbiggen.manga.data.source.local.room.FakeLegacyStateDao
import com.spiderbiggen.manga.data.source.local.room.FakeSeriesFavoriteDao
import com.spiderbiggen.manga.data.source.local.room.FakeSeriesReadDao
import com.spiderbiggen.manga.data.source.local.room.FakeSeriesSourceDao
import com.spiderbiggen.manga.data.source.local.room.model.chapter.ChapterKey
import com.spiderbiggen.manga.data.source.local.room.model.chapter.NO_SUB_INDEX
import com.spiderbiggen.manga.data.source.local.room.model.legacy.LegacyFavoriteEntity
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesFavoriteEntity
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesReadEntity
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesSourceEntity
import com.spiderbiggen.manga.data.source.remote.impl.SeriesServiceImpl
import com.spiderbiggen.manga.data.source.remote.impl.UserServiceImpl
import com.spiderbiggen.manga.data.source.remote.model.LegacyMangaId
import com.spiderbiggen.manga.data.usecase.remote.MigrateLegacyState
import com.spiderbiggen.manga.data.usecase.user.SynchronizeState
import com.spiderbiggen.manga.domain.model.id.SeriesId
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.plugins.compression.ContentEncoding
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Instant
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private const val SERIES = "0123456789abcdef0123456789abcdef"
private const val HYPHENATED = "01234567-89ab-cdef-0123-456789abcdef"
private val OLD = Instant.parse("2026-01-01T00:00:00Z")
private val NEW = Instant.parse("2026-02-01T00:00:00Z")

/** Runs the series use cases against responses shaped like the server's. */
class SeriesSyncTest {
    private val series = SeriesId(SERIES)
    private val key = ChapterKey(series, 3, NO_SUB_INDEX)
    private val requests = Collections.synchronizedList(mutableListOf<HttpRequestData>())
    private val bodies = ConcurrentHashMap<String, String>()
    private val responses = ConcurrentHashMap<String, String>()
    private var status = HttpStatusCode.OK

    private val client =
        HttpClient(
            MockEngine { request ->
                requests += request
                val name = "${request.method.value} ${request.url.encodedPath}"
                if (request.method == HttpMethod.Post) {
                    bodies[name] = request.body.toByteArray().decodeToString()
                }
                val empty = if (request.url.encodedPath.endsWith("reads")) "[]" else "{}"
                respond(
                    responses[name] ?: empty,
                    status,
                    headersOf(HttpHeaders.ContentType, "application/json"),
                )
            }
        ) {
            expectSuccess = true
            defaultRequest {
                url("https://example.com/")
                header(HttpHeaders.ContentType, ContentType.Application.Json)
            }
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        explicitNulls = false
                    }
                )
            }
            install(ContentEncoding) { gzip() }
        }

    private val favorites = FakeSeriesFavoriteDao()
    private val reads = FakeSeriesReadDao()
    private val sources = FakeSeriesSourceDao()
    private val synchronize = SynchronizeState(UserServiceImpl(client), favorites, reads, sources)

    @Test
    fun `given a first synchronization when run then everything is sent and fetched`() =
        runBlocking {
            favorites.insert(listOf(SeriesFavoriteEntity(series, true, OLD, needsSync = false)))
            reads.insert(listOf(SeriesReadEntity(key, true, OLD, needsSync = true)))
            sources.insert(listOf(SeriesSourceEntity(series, null, OLD, needsSync = true)))

            assertEquals(Either.Right(Unit), synchronize(null))

            assertEquals(
                """{"$SERIES":{"is_favorite":true,"updated_at":"$OLD"}}""",
                bodies["POST /api/v2/users/favorites"],
            )
            assertEquals(
                """[{"series_id":"$SERIES","index":3,"is_read":true,"updated_at":"$OLD"}]""",
                bodies["POST /api/v2/users/reads"],
            )
            assertEquals(
                """{"$SERIES":{"updated_at":"$OLD"}}""",
                bodies["POST /api/v2/users/sources"],
            )
            assertTrue(requests.none { it.url.parameters.contains("since") })
            assertTrue(reads.getUnsynced().isEmpty())
            assertTrue(sources.getUnsynced().isEmpty())
        }

    @Test
    fun `given a later synchronization when run then only unsent changes are sent`() = runBlocking {
        favorites.insert(listOf(SeriesFavoriteEntity(series, true, OLD, needsSync = false)))

        assertEquals(Either.Right(Unit), synchronize(NEW))

        assertTrue(requests.all { it.method == HttpMethod.Get })
        assertEquals(
            listOf("$NEW", "$NEW", "$NEW"),
            requests.map { it.url.parameters["since"] },
        )
    }

    @Test
    fun `given the server kept other values when sending then they replace the sent ones`() =
        runBlocking {
            favorites.insert(listOf(SeriesFavoriteEntity(series, true, OLD)))
            reads.insert(listOf(SeriesReadEntity(key, true, OLD)))
            responses["POST /api/v2/users/favorites"] =
                """{"$HYPHENATED":{"is_favorite":false,"updated_at":"$NEW"}}"""
            responses["POST /api/v2/users/reads"] =
                """[{"series_id":"$HYPHENATED","index":3,"is_read":false,"updated_at":"$NEW"}]"""

            assertEquals(Either.Right(Unit), synchronize(OLD))

            assertEquals(
                SeriesFavoriteEntity(series, false, NEW, needsSync = false),
                favorites.rows.getValue(series),
            )
            assertEquals(
                SeriesReadEntity(key, false, NEW, needsSync = false),
                reads.rows.getValue(key),
            )
        }

    @Test
    fun `given remote state when fetched then newer local changes stay`() = runBlocking {
        favorites.insert(listOf(SeriesFavoriteEntity(series, true, NEW, needsSync = false)))
        responses["GET /api/v2/users/favorites"] =
            """{"$HYPHENATED":{"is_favorite":false,"updated_at":"$OLD"}}"""
        responses["GET /api/v2/users/reads"] =
            """[{"series_id":"$HYPHENATED","index":3,"sub_index":0,"is_read":true,"updated_at":"$OLD"}]"""
        responses["GET /api/v2/users/sources"] =
            """{"$HYPHENATED":{"source":"Flame","updated_at":"$OLD"}}"""

        assertEquals(Either.Right(Unit), synchronize(OLD))

        assertTrue(favorites.rows.getValue(series).isFavorite)
        assertTrue(reads.rows.getValue(ChapterKey(series, 3, 0)).isRead)
        assertEquals("Flame", sources.rows.getValue(series).source)
    }

    @Test
    fun `given a value changed while it was sent when acknowledging then it stays unsent`() =
        runBlocking {
            val sent = SeriesFavoriteEntity(series, true, OLD)
            favorites.insert(listOf(SeriesFavoriteEntity(series, false, NEW)))

            favorites.acknowledge(listOf(sent), emptyList())

            assertEquals(SeriesFavoriteEntity(series, false, NEW), favorites.rows[series])
        }

    @Test
    fun `given a failing server when synchronizing then changes stay unsent`() = runBlocking {
        favorites.insert(listOf(SeriesFavoriteEntity(series, true, OLD)))
        status = HttpStatusCode.InternalServerError

        assertTrue(synchronize(OLD).isLeft())

        assertEquals(1, favorites.getUnsynced().size)
    }

    @Test
    fun `given legacy state when migrating then it is placed once the server can be asked`() =
        runBlocking {
            val dao =
                FakeLegacyStateDao(
                    favorites = listOf(LegacyFavoriteEntity(LegacyMangaId("manga"), true, OLD))
                )
            val migrate = MigrateLegacyState(SeriesServiceImpl(client), dao)
            status = HttpStatusCode.InternalServerError
            assertTrue(migrate().isLeft())
            assertEquals(1, dao.legacyFavorites.size)

            status = HttpStatusCode.OK
            responses["GET /api/v2/legacy-ids"] =
                """{"mangas":{"manga":"$SERIES"},"chapters":[["chapter","$SERIES",1,null]]}"""
            assertEquals(Either.Right(Unit), migrate())

            assertTrue(dao.legacyFavorites.isEmpty())
            assertTrue(dao.seriesFavorites.rows.getValue(series).isFavorite)
        }

    @Test
    fun `given nothing to migrate when migrating then the server is not asked`() = runBlocking {
        val migrate = MigrateLegacyState(SeriesServiceImpl(client), FakeLegacyStateDao())

        assertEquals(Either.Right(Unit), migrate())

        assertTrue(requests.isEmpty())
    }
}
