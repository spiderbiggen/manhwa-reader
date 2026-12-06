package com.spiderbiggen.manga.data.source.local.room.dao

import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.spiderbiggen.manga.data.source.local.room.MangaDatabase
import com.spiderbiggen.manga.data.source.local.room.model.chapter.ChapterKey
import com.spiderbiggen.manga.data.source.local.room.model.chapter.LocalChapterEntity
import com.spiderbiggen.manga.data.source.local.room.model.chapter.NO_SUB_INDEX
import com.spiderbiggen.manga.data.source.local.room.model.series.LocalSeriesEntity
import com.spiderbiggen.manga.data.source.local.room.model.series.SeriesChapterSyncEntity
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesFavoriteEntity
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesReadEntity
import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.domain.model.id.SeriesId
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
class LocalSeriesDaoTest {
    private lateinit var database: MangaDatabase
    private lateinit var seriesDao: LocalSeriesDao

    private val seriesId = SeriesId("series")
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
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun given_series_updated_without_chapter_changes_when_reading_overview_then_series_stays_read() =
        runTest {
            givenReadChapter()
            seriesDao.insert(
                listOf(
                    series(
                        updatedAt = Instant.fromEpochSeconds(500),
                        lastChapterUpdatedAt = chapterUpdatedAt,
                    )
                )
            )

            assertTrue(seriesDao.getAllNotDropped().first().single().isRead)
            assertTrue(seriesDao.getForUpdate().isEmpty())
        }

    @Test
    fun given_newer_chapter_on_remote_when_reading_overview_then_series_stays_read_and_needs_update() =
        runTest {
            givenReadChapter()
            seriesDao.insert(
                listOf(
                    series(
                        updatedAt = Instant.fromEpochSeconds(500),
                        lastChapterUpdatedAt = Instant.fromEpochSeconds(500),
                    )
                )
            )

            assertTrue(seriesDao.getAllNotDropped().first().single().isRead)
            assertEquals(listOf(seriesId), seriesDao.getForUpdate())
        }

    @Test
    fun given_series_without_chapters_upstream_when_asking_for_updates_then_it_is_not_requested() =
        runTest {
            seriesDao.insert(listOf(series(updatedAt = Instant.fromEpochSeconds(500))))

            assertTrue(seriesDao.getForUpdate().isEmpty())
        }

    @Test
    fun given_series_with_different_update_times_when_reading_overview_then_sorted_by_last_chapter_update() =
        runTest {
            seriesDao.insert(
                listOf(
                    series(
                        id = SeriesId("old-chapter"),
                        updatedAt = Instant.fromEpochSeconds(900),
                        lastChapterUpdatedAt = Instant.fromEpochSeconds(100),
                    ),
                    series(
                        id = SeriesId("new-chapter"),
                        updatedAt = Instant.fromEpochSeconds(200),
                        lastChapterUpdatedAt = Instant.fromEpochSeconds(800),
                    ),
                    series(id = SeriesId("no-chapter"), updatedAt = Instant.fromEpochSeconds(500)),
                )
            )

            assertEquals(
                listOf("new-chapter", "no-chapter", "old-chapter"),
                seriesDao.getAllNotDropped().first().map { it.series.id.value },
            )
        }

    @Test
    fun given_chapters_sharing_the_last_update_time_when_reading_overview_then_series_is_listed_once() =
        runTest {
            seriesDao.insert(listOf(series(lastChapterUpdatedAt = chapterUpdatedAt)))
            database
                .localChapterDao()
                .insert(listOf(chapter("second", index = 2), chapter("first", index = 1)))

            val overview = seriesDao.getAllNotDropped().first().single()

            assertEquals(ChapterId("second"), overview.lastChapterId)
        }

    @Test
    fun given_read_chapters_when_reading_overview_then_progress_follows_the_chapter_numbers() =
        runTest {
            givenReadChapter()
            database.localChapterDao().insert(listOf(chapter("second", index = 2)))
            database.seriesFavoriteDao().insert(listOf(SeriesFavoriteEntity(seriesId, true)))

            val overview = seriesDao.getAllNotDropped().first().single()

            assertTrue(overview.isFavorite)
            assertEquals(false, overview.isRead)
            assertEquals(1, overview.readChapterCount)
            assertEquals(2, overview.totalChapterCount)
            assertEquals(ChapterId("second"), overview.lastChapterId)
            assertEquals(listOf("Asura", "Flame"), overview.series.sources)
            assertEquals(true, database.seriesReadDao().isReadFlow(ChapterId("first")).first())
            assertNull(database.seriesReadDao().isReadFlow(ChapterId("second")).first())
        }

    @Test
    fun given_a_change_without_a_newer_chapter_when_fetched_then_it_is_not_asked_again() = runTest {
        val changed = Instant.fromEpochSeconds(500)
        seriesDao.insert(listOf(series(lastChapterUpdatedAt = changed)))
        database.localChapterDao().insert(listOf(chapter("first", index = 1)))
        assertEquals(listOf(seriesId), seriesDao.getForUpdate())

        seriesDao.markChaptersSynced(SeriesChapterSyncEntity(seriesId, changed))

        assertTrue(seriesDao.getForUpdate().isEmpty())
    }

    private suspend fun givenReadChapter() {
        seriesDao.insert(listOf(series()))
        database.localChapterDao().insert(listOf(chapter("first", index = 1)))
        database
            .seriesReadDao()
            .insert(listOf(SeriesReadEntity(ChapterKey(seriesId, 1, NO_SUB_INDEX), true)))
    }

    private fun series(
        id: SeriesId = seriesId,
        updatedAt: Instant = chapterUpdatedAt,
        lastChapterUpdatedAt: Instant? = null,
    ) =
        LocalSeriesEntity(
            id = id,
            title = "Test",
            cover = "",
            dominantColor = null,
            description = "",
            status = "Ongoing",
            sources = listOf("Asura", "Flame"),
            updatedAt = updatedAt,
            lastChapterUpdatedAt = lastChapterUpdatedAt,
        )

    private fun chapter(id: String, index: Int) =
        LocalChapterEntity(
            key = ChapterKey(seriesId, index, NO_SUB_INDEX),
            id = ChapterId(id),
            source = "Asura",
            baseUrl = "https://x",
            images = 1,
            updatedAt = chapterUpdatedAt,
        )
}
