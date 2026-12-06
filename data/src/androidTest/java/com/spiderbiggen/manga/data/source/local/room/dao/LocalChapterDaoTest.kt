package com.spiderbiggen.manga.data.source.local.room.dao

import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.spiderbiggen.manga.data.source.local.room.MangaDatabase
import com.spiderbiggen.manga.data.source.local.room.model.chapter.ChapterKey
import com.spiderbiggen.manga.data.source.local.room.model.chapter.LocalChapterEntity
import com.spiderbiggen.manga.data.source.local.room.model.chapter.LocalChapterSource
import com.spiderbiggen.manga.data.source.local.room.model.chapter.NO_SUB_INDEX
import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocalChapterDaoTest {
    private lateinit var database: MangaDatabase
    private lateinit var chapterDao: LocalChapterDao

    private val seriesId = SeriesId("series")
    private val otherSeriesId = SeriesId("other-series")

    @Before
    fun setUp() {
        database =
            Room.inMemoryDatabaseBuilder(
                    ApplicationProvider.getApplicationContext(),
                    MangaDatabase::class.java,
                )
                .build()
        chapterDao = database.localChapterDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun given_chapters_across_series_when_getting_previous_keys_then_only_requested_ordering_is_returned() =
        runTest {
            chapterDao.insert(
                listOf(
                    chapter("target", index = 3, subIndex = 2),
                    chapter("previous", index = 2),
                    chapter("unrelated-ordering", index = 4),
                    chapter("unrelated-ordering-reference", index = 4, subIndex = 1),
                    chapter("other-series", index = 5, series = otherSeriesId),
                    chapter(
                        "other-series-reference",
                        index = 5,
                        subIndex = 1,
                        series = otherSeriesId,
                    ),
                )
            )

            assertEquals(
                listOf(ChapterKey(seriesId, 2, NO_SUB_INDEX)),
                chapterDao.getPreviousChapterKeys(ChapterId("target")),
            )
        }

    @Test
    fun given_sub_chapters_when_asking_neighbours_then_they_are_ordered_within_the_series() =
        runTest {
            chapterDao.insert(
                listOf(
                    chapter("two", index = 2),
                    chapter("three", index = 3),
                    chapter("three-five", index = 3, subIndex = 5),
                    chapter("four", index = 4),
                    chapter("other", index = 1, series = otherSeriesId),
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
    fun given_another_default_source_when_inserting_then_the_chapter_number_is_replaced() =
        runTest {
            val alternative = LocalChapterSource(ChapterId("old"), "Asura", "https://x", 3)
            chapterDao.insert(listOf(chapter("old", index = 1)))

            chapterDao.insert(
                listOf(chapter("new", index = 1).copy(alternatives = listOf(alternative)))
            )

            assertNull(chapterDao.get(ChapterId("old")))
            assertEquals(listOf(alternative), chapterDao.get(ChapterId("new"))?.alternatives)
        }

    @Test
    fun given_a_series_when_replacing_its_chapters_then_gone_ones_are_dropped() = runTest {
        chapterDao.insert(
            listOf(chapter("one", index = 1), chapter("other", index = 1, series = otherSeriesId))
        )

        chapterDao.replace(seriesId, listOf(chapter("two", index = 2)))

        assertNull(chapterDao.get(ChapterId("one")))
        assertEquals(otherSeriesId, chapterDao.get(ChapterId("other"))?.key?.seriesId)
        assertEquals(ChapterId("two"), chapterDao.get(ChapterId("two"))?.id)
    }

    private fun chapter(
        id: String,
        index: Int,
        subIndex: Int = NO_SUB_INDEX,
        series: SeriesId = seriesId,
    ) =
        LocalChapterEntity(
            key = ChapterKey(series, index, subIndex),
            id = ChapterId(id),
            source = "Asura",
            baseUrl = "https://x",
            images = 1,
            updatedAt = Instant.fromEpochSeconds(0),
        )
}
