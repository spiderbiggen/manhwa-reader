package com.spiderbiggen.manga.data.source.local.room.dao

import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.spiderbiggen.manga.data.source.local.room.MangaDatabase
import com.spiderbiggen.manga.data.source.local.room.model.chapter.ChapterKey
import com.spiderbiggen.manga.data.source.local.room.model.chapter.LocalChapterEntity
import com.spiderbiggen.manga.data.source.local.room.model.chapter.LocalChapterSource
import com.spiderbiggen.manga.data.source.local.room.model.chapter.NO_SUB_INDEX
import com.spiderbiggen.manga.data.source.local.room.model.series.LocalSeriesEntity
import com.spiderbiggen.manga.data.source.local.room.model.series.SeriesChapterSyncEntity
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesFavoriteEntity
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesReadEntity
import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.domain.model.id.MangaId
import kotlin.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SeriesDaoTest {
    private lateinit var database: MangaDatabase
    private lateinit var seriesDao: LocalSeriesDao
    private lateinit var chapterDao: LocalChapterDao

    private val seriesId = MangaId("series")
    private val chapterUpdatedAt = Instant.fromEpochSeconds(100)

    @Before
    fun setUp() {
        database =
            Room.inMemoryDatabaseBuilder(
                    ApplicationProvider.getApplicationContext(),
                    MangaDatabase::class.java,
                )
                .build()
        seriesDao = database.localSeriesDao()
        chapterDao = database.localChapterDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun given_read_chapters_when_reading_overview_then_progress_follows_the_chapter_numbers() =
        runTest {
            seriesDao.insert(listOf(series()))
            chapterDao.insert(listOf(chapter("one", 1), chapter("two", 2)))
            database
                .seriesReadDao()
                .insert(listOf(SeriesReadEntity(ChapterKey(seriesId, 1, NO_SUB_INDEX), true)))
            database.seriesFavoriteDao().insert(listOf(SeriesFavoriteEntity(seriesId, true)))

            val overview = seriesDao.getAllNotDropped().first().single()

            assertTrue(overview.isFavorite)
            assertEquals(false, overview.isRead)
            assertEquals(1, overview.readChapterCount)
            assertEquals(2, overview.totalChapterCount)
            assertEquals(ChapterId("two"), overview.lastChapterId)
            assertEquals(listOf("Asura", "Flame"), overview.series.sources)
            assertEquals(true, database.seriesReadDao().isReadFlow(ChapterId("one")).first())
            assertNull(database.seriesReadDao().isReadFlow(ChapterId("two")).first())
        }

    @Test
    fun given_another_default_source_when_inserting_then_the_chapter_number_is_replaced() =
        runTest {
            val alternative = LocalChapterSource(ChapterId("old"), "Asura", "https://x", 3)
            chapterDao.insert(listOf(chapter("old", 1)))

            chapterDao.insert(listOf(chapter("new", 1).copy(alternatives = listOf(alternative))))

            assertNull(chapterDao.get(ChapterId("old")))
            assertEquals(listOf(alternative), chapterDao.get(ChapterId("new"))?.alternatives)
        }

    @Test
    fun given_chapters_across_series_when_asking_neighbours_then_only_its_series_is_used() =
        runTest {
            chapterDao.insert(
                listOf(
                    chapter("two", 2),
                    chapter("three", 3),
                    chapter("three-five", 3, 5),
                    chapter("four", 4),
                    chapter("other", 1, series = MangaId("other")),
                )
            )
            val target = ChapterId("three-five")

            assertEquals(ChapterId("three"), chapterDao.getPrevChapterId(target))
            assertEquals(ChapterId("four"), chapterDao.getNextChapterId(target))
            assertEquals(
                listOf(
                    ChapterKey(seriesId, 3, NO_SUB_INDEX),
                    ChapterKey(seriesId, 2, NO_SUB_INDEX),
                ),
                chapterDao.getPreviousChapterKeys(target),
            )
        }

    @Test
    fun given_a_change_without_a_newer_chapter_when_fetched_then_it_is_not_asked_again() = runTest {
        val changed = Instant.fromEpochSeconds(500)
        seriesDao.insert(listOf(series(lastChapterUpdatedAt = changed)))
        chapterDao.insert(listOf(chapter("one", 1)))
        assertEquals(listOf(seriesId), seriesDao.getForUpdate())

        seriesDao.markChaptersSynced(SeriesChapterSyncEntity(seriesId, changed))

        assertTrue(seriesDao.getForUpdate().isEmpty())
    }

    @Test
    fun given_a_series_when_replacing_its_chapters_then_gone_ones_are_dropped() = runTest {
        chapterDao.insert(listOf(chapter("one", 1), chapter("other", 1, series = MangaId("other"))))

        chapterDao.replace(seriesId, listOf(chapter("two", 2)))

        assertNull(chapterDao.get(ChapterId("one")))
        assertEquals(MangaId("other"), chapterDao.get(ChapterId("other"))?.key?.seriesId)
        assertEquals(ChapterId("two"), chapterDao.get(ChapterId("two"))?.id)
    }

    private fun series(lastChapterUpdatedAt: Instant? = chapterUpdatedAt) =
        LocalSeriesEntity(
            id = seriesId,
            title = "Test",
            cover = "",
            dominantColor = null,
            description = "",
            status = "Ongoing",
            sources = listOf("Asura", "Flame"),
            updatedAt = chapterUpdatedAt,
            lastChapterUpdatedAt = lastChapterUpdatedAt,
        )

    private fun chapter(
        id: String,
        index: Int,
        subIndex: Int = NO_SUB_INDEX,
        series: MangaId = seriesId,
    ) =
        LocalChapterEntity(
            key = ChapterKey(series, index, subIndex),
            id = ChapterId(id),
            source = "Asura",
            baseUrl = "https://x",
            images = 1,
            updatedAt = chapterUpdatedAt,
        )
}
