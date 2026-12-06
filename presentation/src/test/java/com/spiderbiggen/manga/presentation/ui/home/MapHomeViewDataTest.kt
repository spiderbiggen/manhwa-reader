package com.spiderbiggen.manga.presentation.ui.home

import com.spiderbiggen.manga.domain.model.home.HomeCandidate
import com.spiderbiggen.manga.domain.model.home.HomeShelves
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.series.Series
import com.spiderbiggen.manga.presentation.ui.home.model.HomeBadge
import com.spiderbiggen.manga.presentation.ui.home.model.PickReason
import kotlin.time.Instant
import kotlinx.collections.immutable.persistentListOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MapHomeViewDataTest {
    private val map = MapHomeViewData()

    @Test
    fun `given empty shelves when mapped then the home screen has nothing to show`() {
        assertTrue(map(HomeShelves.Empty).isEmpty)
    }

    @Test
    fun `given a read series when mapped then it continues with progress and its last chapter`() {
        val shelves =
            HomeShelves.Empty.copy(
                continueReading =
                    persistentListOf(candidate("a", read = 1, total = 4, lastReadChapter = 12))
            )

        val item = map(shelves).continueReading.single()

        assertEquals(0.25f, item.progress, 0f)
        assertEquals(12, item.chapter)
    }

    @Test
    fun `given a series without chapters when mapped then its progress is zero`() {
        val shelves =
            HomeShelves.Empty.copy(
                continueReading = persistentListOf(candidate("a", read = 0, total = 0))
            )

        assertEquals(0f, map(shelves).continueReading.single().progress, 0f)
    }

    @Test
    fun `given a pick when mapped then its badge and reason are kept`() {
        val source = candidate("source")
        val pick =
            HomeShelves.Pick(
                candidate("pick", rating = 8.5),
                HomeShelves.Badge.Returned,
                HomeShelves.Reason.SimilarTo(source, persistentListOf("Action")),
            )

        val result = map(HomeShelves.Empty.copy(hero = pick)).hero

        assertEquals(HomeBadge.Returned, result?.badge)
        assertEquals(8.5, result?.rating)
        assertEquals(PickReason.SimilarTo("source", persistentListOf("Action")), result?.reason)
        assertNull(map(HomeShelves.Empty).hero)
    }

    @Test
    fun `given recommendations when mapped then the shelf is named after the series read`() {
        val shelves =
            HomeShelves.Empty.copy(
                becauseYouRead =
                    HomeShelves.BecauseYouRead(
                        candidate("source"),
                        persistentListOf(candidate("x")),
                    )
            )

        val result = map(shelves).becauseYouRead

        assertEquals("source", result?.sourceTitle)
        assertEquals(listOf("x"), result?.series?.map { it.title })
    }

    private fun candidate(
        id: String,
        read: Int = 0,
        total: Int = 5,
        rating: Double? = null,
        lastReadChapter: Int? = null,
    ) =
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
            readChapterCount = read,
            totalChapterCount = total,
            lastReadAt = null,
            genres = persistentListOf(),
            rating = rating,
            recommendations = persistentListOf(),
            latestChapter = null,
            firstReleaseDate = null,
            latestReleaseDate = null,
            hiatusFrom = null,
            returnedAt = null,
            lastReadChapter = lastReadChapter,
        )
}
