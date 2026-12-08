package com.spiderbiggen.manga.data.usecase

import com.spiderbiggen.manga.data.source.local.preferences.AuthenticationPreferences
import com.spiderbiggen.manga.data.source.local.preferences.SERIES_API_VERSION
import com.spiderbiggen.manga.data.source.local.room.converter.ChapterSourceListConverter
import com.spiderbiggen.manga.data.source.local.room.converter.StringListConverter
import com.spiderbiggen.manga.data.source.local.room.model.chapter.NO_SUB_INDEX
import com.spiderbiggen.manga.data.source.local.room.model.chapter.sourceFor
import com.spiderbiggen.manga.data.source.remote.model.LegacyChapterEntity
import com.spiderbiggen.manga.data.source.remote.model.LegacyIdsEntity
import com.spiderbiggen.manga.data.source.remote.model.LegacyMangaId
import com.spiderbiggen.manga.data.source.remote.model.SeriesChapterEntity
import com.spiderbiggen.manga.data.source.remote.model.SeriesEntity
import com.spiderbiggen.manga.data.source.remote.model.auth.TokenEntity
import com.spiderbiggen.manga.data.usecase.chapter.mapper.ToDomainChapter
import com.spiderbiggen.manga.data.usecase.chapter.mapper.ToLocalChapter
import com.spiderbiggen.manga.data.usecase.series.mapper.ToDomainSeries
import com.spiderbiggen.manga.data.usecase.series.mapper.ToLocalSeries
import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

private const val SERIES_JSON =
    """{"id":"series","title":"Title","description":"Description","cover":"https://x/image",""" +
        """"status":"Ongoing","sources":["Asura","Flame"],"updated_at":"2026-01-02T00:00:00Z"}"""

private const val CHAPTER_JSON =
    """{"id":"asura","source":"Asura","base_url":"https://x/asura","images":7,"index":1,""" +
        """"date":"2026-01-02","updated_at":"2026-01-02T00:00:00Z","alternatives":""" +
        """[{"id":"flame","source":"Flame","base_url":"https://x/flame","images":5}]}"""

class SeriesMappingTest {
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }
    private val toLocalChapter = ToLocalChapter()
    private val toDomainChapter = ToDomainChapter()

    @Test
    fun `given a remote series when mapped then the domain series has all its sources`() {
        val remote = json.decodeFromString<SeriesEntity>(SERIES_JSON)

        val result = ToDomainSeries()(ToLocalSeries()(remote))

        assertEquals(SeriesId("series"), result.id)
        assertEquals(listOf("Asura", "Flame"), result.sources)
        assertEquals(Instant.parse("2026-01-02T00:00:00Z"), result.updatedAt)
        assertNull(result.dominantColor)
    }

    @Test
    fun `given a remote series with home signals when mapped then the local series keeps them`() {
        val remote =
            json.decodeFromString<SeriesEntity>(
                SERIES_JSON.dropLast(1) +
                    ""","genres":["Action"],"rating":8.5,"recommendations":["other"],""" +
                    """"latest_chapter":{"index":12,"sub_index":5},"first_release_date":"2026-01-01",""" +
                    """"returned_at":"2026-12-01"}"""
            )

        val local = ToLocalSeries()(remote)

        assertEquals(listOf("Action"), local.genres)
        assertEquals(8.5f, local.rating)
        assertEquals(listOf("other"), local.recommendations)
        assertEquals(12, local.latestChapterIndex)
        assertEquals(5, local.latestChapterSubIndex)
        assertEquals(LocalDate(2026, 1, 1), local.firstReleaseDate)
        assertNull(local.latestReleaseDate)
        assertEquals(LocalDate(2026, 12, 1), local.returnedAt)
    }

    @Test
    fun `given a remote series without home signals when mapped then they are empty`() {
        val local = ToLocalSeries()(json.decodeFromString<SeriesEntity>(SERIES_JSON))

        assertEquals(emptyList<String>(), local.genres)
        assertNull(local.rating)
        assertEquals(emptyList<String>(), local.recommendations)
        assertNull(local.latestChapterIndex)
    }

    @Test
    fun `given a remote chapter without sub index when mapped then it stays without one`() {
        val remote = json.decodeFromString<SeriesChapterEntity>(CHAPTER_JSON)

        val local = toLocalChapter(SeriesId("series"), listOf(remote)).single()

        assertEquals(NO_SUB_INDEX, local.key.subIndex)
        assertNull(toDomainChapter(local).subIndex)
        assertEquals(ChapterId("asura"), toDomainChapter(local).id)
    }

    @Test
    fun `given a sub index of zero when mapped then it is kept`() {
        val remote = json.decodeFromString<SeriesChapterEntity>(CHAPTER_JSON).copy(subIndex = 0u)

        val local = toLocalChapter(SeriesId("series"), remote)

        assertEquals(0u, toDomainChapter(local).subIndex)
    }

    @Test
    fun `given a preferred source when choosing then it is used if the chapter has it`() {
        val local =
            toLocalChapter(
                SeriesId("series"),
                json.decodeFromString<SeriesChapterEntity>(CHAPTER_JSON),
            )

        assertEquals(ChapterId("asura"), local.sourceFor(null).id)
        assertEquals(ChapterId("flame"), local.sourceFor("flame").id)
        assertEquals(5, local.sourceFor("Flame").images)
        assertEquals(ChapterId("asura"), local.sourceFor("Other").id)
    }

    @Test
    fun `given lists when converted to a column and back then nothing is lost`() {
        val alternatives =
            toLocalChapter(
                    SeriesId("series"),
                    json.decodeFromString<SeriesChapterEntity>(CHAPTER_JSON),
                )
                .alternatives
        val sources = ChapterSourceListConverter()
        val strings = StringListConverter()

        assertEquals(alternatives, sources.fromString(sources.toString(alternatives)))
        assertEquals(listOf("A, B", "C"), strings.fromString(strings.toString(listOf("A, B", "C"))))
    }

    @Test
    fun `given legacy ids when decoded then chapters are read from their tuples`() {
        val ids =
            json.decodeFromString<LegacyIdsEntity>(
                """{"mangas":{"m":"s"},"chapters":[["a","s",4,null],["b","s",4,5]]}"""
            )

        assertEquals(mapOf(LegacyMangaId("m") to SeriesId("s")), ids.mangas)
        assertEquals(
            listOf(
                LegacyChapterEntity(ChapterId("a"), SeriesId("s"), 4u, null),
                LegacyChapterEntity(ChapterId("b"), SeriesId("s"), 4u, 5u),
            ),
            ids.chapters,
        )
        assertEquals(ids, json.decodeFromString<LegacyIdsEntity>(json.encodeToString(ids)))
    }

    @Test
    fun `given a chapter tuple of another shape when decoded then it is refused`() {
        assertThrows(SerializationException::class.java) {
            val _ =
                json.decodeFromString<LegacyIdsEntity>("""{"mangas":{},"chapters":[["a","s",4]]}""")
        }
    }

    @Test
    fun `given a session synchronized before series when reading the cursor then there is none`() {
        val token = TokenEntity("token", Instant.fromEpochSeconds(0))
        val before =
            AuthenticationPreferences.Authenticated(
                token,
                token,
                lastSynchronizationTime = Instant.fromEpochSeconds(10),
            )

        assertNull(before.synchronizationCursor)
        assertEquals(
            Instant.fromEpochSeconds(10),
            before.copy(synchronizedApiVersion = SERIES_API_VERSION).synchronizationCursor,
        )
    }
}
