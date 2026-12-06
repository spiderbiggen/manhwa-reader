package com.spiderbiggen.manga.data.source.local.room.migration

import com.spiderbiggen.manga.data.source.local.room.FakeLegacyStateDao
import com.spiderbiggen.manga.data.source.local.room.FakeSeriesFavoriteDao
import com.spiderbiggen.manga.data.source.local.room.FakeSeriesReadDao
import com.spiderbiggen.manga.data.source.local.room.model.chapter.ChapterKey
import com.spiderbiggen.manga.data.source.local.room.model.chapter.NO_SUB_INDEX
import com.spiderbiggen.manga.data.source.local.room.model.legacy.LegacyFavoriteEntity
import com.spiderbiggen.manga.data.source.local.room.model.legacy.LegacyReadEntity
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesFavoriteEntity
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesReadEntity
import com.spiderbiggen.manga.data.source.remote.model.LegacyChapterEntity
import com.spiderbiggen.manga.data.source.remote.model.LegacyIdsEntity
import com.spiderbiggen.manga.data.source.remote.model.LegacyMangaId
import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Instant
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private val SERIES = SeriesId("series")
private val OLD = Instant.fromEpochSeconds(100)
private val NEW = Instant.fromEpochSeconds(200)

class LegacyResolutionTest {
    private val ids =
        LegacyIdsEntity(
            mangas = mapOf(LegacyMangaId("first") to SERIES, LegacyMangaId("second") to SERIES),
            chapters =
                listOf(
                    LegacyChapterEntity(ChapterId("first-1"), SERIES, 1u, null),
                    LegacyChapterEntity(ChapterId("second-1"), SERIES, 1u, null),
                    LegacyChapterEntity(ChapterId("second-1-0"), SERIES, 1u, 0u),
                ),
        )

    @Test
    fun `given entries of one series when resolving favorites then the latest change wins`() {
        val result =
            resolve(
                favorites = listOf(favorite("first", true, OLD), favorite("second", false, NEW))
            )

        assertEquals(listOf(SeriesFavoriteEntity(SERIES, false, NEW)), result.favorites)
        assertEquals(listOf(LegacyMangaId("first"), LegacyMangaId("second")), result.resolvedMangas)
    }

    @Test
    fun `given changes of the same moment when resolving then the set value wins in any order`() {
        val favorites = listOf(favorite("first", false, OLD), favorite("second", true, OLD))
        val reads = listOf(read("first-1", false, OLD), read("second-1", true, OLD))

        for (result in
            listOf(resolve(favorites, reads), resolve(favorites.reversed(), reads.reversed()))) {
            assertTrue(result.favorites.single().isFavorite)
            assertTrue(result.reads.single().isRead)
        }
    }

    @Test
    fun `given reads of one number on several entries when resolving then they become one read`() {
        val result =
            resolve(reads = listOf(read("first-1", true, NEW), read("second-1", false, OLD)))

        assertEquals(listOf(SeriesReadEntity(key(1), true, NEW)), result.reads)
        assertEquals(listOf(ChapterId("first-1"), ChapterId("second-1")), result.resolvedChapters)
    }

    @Test
    fun `given a sub index of zero when resolving then it differs from a missing one`() {
        val result =
            resolve(reads = listOf(read("second-1", true, OLD), read("second-1-0", true, OLD)))

        assertEquals(listOf(key(1), key(1, 0)), result.reads.map { it.key })
    }

    @Test
    fun `given a chapter the server no longer has when resolving then its stored number is used`() {
        val result =
            resolve(
                reads = listOf(read("deleted", true, OLD, manga = "first", index = 7, subIndex = 5))
            )

        assertEquals(listOf(key(7, 5)), result.reads.map { it.key })
    }

    @Test
    fun `given state that cannot be placed when resolving then it is left alone`() {
        val result =
            resolve(
                favorites = listOf(favorite("unknown", true, OLD)),
                reads =
                    listOf(
                        read("never-stored", true, OLD),
                        read("unknown-manga", true, OLD, manga = "unknown", index = 1),
                        read("no-number", true, OLD, manga = "first"),
                    ),
            )

        assertEquals(LegacyResolution(emptyList(), emptyList(), emptyList(), emptyList()), result)
    }

    @Test
    fun `given ids with hyphens when resolving then they still match`() {
        val result =
            resolve(
                favorites = listOf(favorite("fir-st", true, OLD)),
                reads = listOf(read("first--1", true, OLD)),
            )

        assertEquals(SERIES, result.favorites.single().seriesId)
        assertEquals(key(1), result.reads.single().key)
        assertEquals(listOf(LegacyMangaId("fir-st")), result.resolvedMangas)
    }

    @Test
    fun `given newer state of the series when applying then it is kept and legacy rows go`() =
        runBlocking {
            val dao =
                FakeLegacyStateDao(
                    favorites =
                        listOf(favorite("first", true, OLD), favorite("unknown", true, OLD)),
                    reads = listOf(read("first-1", true, OLD)),
                    seriesFavorites =
                        FakeSeriesFavoriteDao(SeriesFavoriteEntity(SERIES, false, NEW, false)),
                    seriesReads = FakeSeriesReadDao(SeriesReadEntity(key(1), false, NEW, false)),
                )

            dao.apply(resolve(dao.getFavorites(), dao.getReads()))

            assertEquals(false, dao.seriesFavorites.rows.getValue(SERIES).isFavorite)
            assertEquals(false, dao.seriesReads.rows.getValue(key(1)).isRead)
            assertEquals(listOf(LegacyMangaId("unknown")), dao.legacyFavorites.map { it.mangaId })
            assertTrue(dao.legacyReads.isEmpty())
        }

    @Test
    fun `given older state of the series when applying then legacy state replaces it unsynced`() =
        runBlocking {
            val dao =
                FakeLegacyStateDao(
                    favorites = listOf(favorite("first", true, NEW)),
                    reads = listOf(read("first-1", true, NEW)),
                    seriesFavorites =
                        FakeSeriesFavoriteDao(SeriesFavoriteEntity(SERIES, false, OLD, false)),
                )

            dao.apply(resolve(dao.getFavorites(), dao.getReads()))

            assertEquals(
                SeriesFavoriteEntity(SERIES, true, NEW, needsSync = true),
                dao.seriesFavorites.rows.getValue(SERIES),
            )
            assertEquals(
                SeriesReadEntity(key(1), true, NEW, needsSync = true),
                dao.seriesReads.rows.getValue(key(1)),
            )
        }

    private fun resolve(
        favorites: List<LegacyFavoriteEntity> = emptyList(),
        reads: List<LegacyReadEntity> = emptyList(),
    ) = resolveLegacyState(favorites, reads, ids)

    private fun key(index: Int, subIndex: Int = NO_SUB_INDEX) = ChapterKey(SERIES, index, subIndex)

    private fun favorite(manga: String, isFavorite: Boolean, updatedAt: Instant) =
        LegacyFavoriteEntity(LegacyMangaId(manga), isFavorite, updatedAt)

    private fun read(
        chapter: String,
        isRead: Boolean,
        updatedAt: Instant,
        manga: String? = null,
        index: Int? = null,
        subIndex: Int? = null,
    ) =
        LegacyReadEntity(
            ChapterId(chapter),
            manga?.let(::LegacyMangaId),
            index,
            subIndex,
            isRead,
            updatedAt,
        )
}
