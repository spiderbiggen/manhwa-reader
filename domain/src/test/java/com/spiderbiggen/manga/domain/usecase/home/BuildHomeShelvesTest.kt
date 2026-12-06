package com.spiderbiggen.manga.domain.usecase.home

import com.spiderbiggen.manga.domain.model.home.HomeCandidate
import com.spiderbiggen.manga.domain.model.home.HomeShelves.Badge
import com.spiderbiggen.manga.domain.model.home.HomeShelves.Reason
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.series.Series
import kotlin.time.Instant
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BuildHomeShelvesTest {
    private val today = LocalDate(2026, 12, 6)
    private val build = BuildHomeShelvesImpl()

    @Test
    fun `given no series when building then every shelf is empty`() {
        assertEquals(
            com.spiderbiggen.manga.domain.model.home.HomeShelves.Empty,
            build(emptyList(), today),
        )
    }

    @Test
    fun `given started series with unread chapters when building then they continue by recent read`() {
        val old = candidate("a", read = 1, total = 5, lastReadAt = Instant.fromEpochSeconds(10))
        val recent = candidate("b", read = 1, total = 5, lastReadAt = Instant.fromEpochSeconds(20))
        val done = candidate("c", read = 5, total = 5, lastReadAt = Instant.fromEpochSeconds(30))

        val shelves = build(listOf(old, recent, done), today)

        assertEquals(listOf("b", "a"), shelves.continueReading.map { it.series.id.value })
    }

    @Test
    fun `given an unread series sharing genres when building then it is the hero with a similar reason`() {
        val read = candidate("read", read = 3, total = 9, genres = listOf("action", "fantasy"))
        val match = candidate("match", genres = listOf("fantasy", "romance"), rating = 8.0)
        val other = candidate("other", genres = listOf("sports"), rating = 9.0)

        val hero = build(listOf(read, match, other), today).hero

        assertEquals("match", hero?.candidate?.series?.id?.value)
        assertEquals(Reason.SimilarTo(read, persistentListOf("fantasy")), hero?.reason)
    }

    @Test
    fun `given no reading history when building then picks fall back to rating and unrated series are skipped`() {
        val rated = candidate("rated", rating = 8.5)
        val unrated = candidate("unrated")

        val shelves = build(listOf(unrated, rated), today)

        assertEquals(Reason.TopRated(8.5), shelves.hero?.reason)
        assertTrue(shelves.topPicks.isEmpty())
    }

    @Test
    fun `given recent dates when building then picks get the matching badge`() {
        val returned = candidate("r", rating = 9.0, returnedAt = today)
        val new = candidate("n", rating = 8.0, firstReleaseDate = LocalDate(2026, 12, 1))
        val chapter = candidate("c", rating = 7.0, latestReleaseDate = LocalDate(2026, 12, 4))
        val none = candidate("x", rating = 6.0, latestReleaseDate = LocalDate(2026, 10, 1))

        val picks =
            build(listOf(returned, new, chapter, none), today).let {
                listOfNotNull(it.hero) + it.topPicks
            }

        assertEquals(
            listOf(Badge.Returned, Badge.New, Badge.NewChapter, null),
            picks.map { it.badge },
        )
    }

    @Test
    fun `given a series that is already being read when building then it is not a pick`() {
        val read = candidate("read", read = 1, total = 5, genres = listOf("action"), rating = 9.0)

        val shelves = build(listOf(read), today)

        assertNull(shelves.hero)
    }

    @Test
    fun `given recommendations of the latest read series when building then unread ones form the shelf`() {
        val old =
            candidate(
                "old",
                read = 1,
                total = 5,
                lastReadAt = Instant.fromEpochSeconds(1),
                recommendations = listOf("x"),
            )
        val latest =
            candidate(
                "latest",
                read = 1,
                total = 5,
                lastReadAt = Instant.fromEpochSeconds(2),
                recommendations = listOf("y", "missing"),
            )
        val x = candidate("x")
        val y = candidate("y")

        val shelf = build(listOf(old, latest, x, y), today).becauseYouRead

        assertEquals(latest, shelf?.source)
        assertEquals(listOf("y"), shelf?.series?.map { it.series.id.value })
    }

    @Test
    fun `given a series on the hero when building then it is not repeated on because you read`() {
        val read =
            candidate(
                "read",
                read = 1,
                total = 5,
                genres = listOf("a"),
                recommendations = listOf("pick"),
            )
        val pick = candidate("pick", genres = listOf("a"))

        val shelves = build(listOf(read, pick), today)

        assertEquals("pick", shelves.hero?.candidate?.series?.id?.value)
        assertNull(shelves.becauseYouRead)
    }

    @Test
    fun `given recently returned series when building then they appear on back from hiatus once`() {
        val returned = candidate("r", returnedAt = LocalDate(2026, 12, 1), read = 1, total = 5)
        val stale = candidate("s", returnedAt = LocalDate(2026, 6, 1))
        val upcoming = candidate("u", returnedAt = LocalDate(2027, 1, 1))

        val shelves = build(listOf(returned, stale, upcoming), today)

        // The returned series is already on continue reading, so it does not repeat.
        assertEquals(listOf("r"), shelves.continueReading.map { it.series.id.value })
        assertTrue(shelves.backFromHiatus.isEmpty())
    }

    @Test
    fun `given a returned unstarted series with no pick reason when building then it is back from hiatus`() {
        val returned = candidate("r", returnedAt = LocalDate(2026, 12, 1))

        assertEquals(
            listOf("r"),
            build(listOf(returned), today).backFromHiatus.map { it.series.id.value },
        )
    }

    @Test
    fun `given read genres when building then top rated by genre lists best rated unread series per genre`() {
        val read = candidate("read", read = 2, total = 9, genres = listOf("action"))
        val low = candidate("low", genres = listOf("action"), rating = 6.0)
        val high = candidate("high", genres = listOf("action"), rating = 9.0)
        val unrated = candidate("unrated", genres = listOf("action"))

        val shelves = build(listOf(read, low, high, unrated), today)

        assertEquals(listOf("action"), shelves.topRatedByGenre.map { it.genre })
        assertEquals(
            listOf("high", "low"),
            shelves.topRatedByGenre.single().series.map { it.series.id.value },
        )
    }

    @Test
    fun `given no reading history when building then top rated by genre uses catalog genres`() {
        val a = candidate("a", genres = listOf("action"), rating = 7.0)

        assertEquals(listOf("action"), build(listOf(a), today).topRatedByGenre.map { it.genre })
    }

    private fun candidate(
        id: String,
        read: Int = 0,
        total: Int = 5,
        lastReadAt: Instant? = null,
        genres: List<String> = emptyList(),
        rating: Double? = null,
        recommendations: List<String> = emptyList(),
        firstReleaseDate: LocalDate? = null,
        latestReleaseDate: LocalDate? = null,
        returnedAt: LocalDate? = null,
    ) =
        HomeCandidate(
            series =
                Series(
                    sources = persistentListOf(),
                    id = SeriesId(id),
                    title = id,
                    coverImage = "",
                    dominantColor = null,
                    description = null,
                    status = "",
                    updatedAt = Instant.fromEpochSeconds(0),
                ),
            isFavorite = false,
            readChapterCount = read,
            totalChapterCount = total,
            lastReadAt = lastReadAt,
            genres = genres.toImmutableList(),
            rating = rating,
            recommendations = recommendations.map(::SeriesId).toImmutableList(),
            latestChapter = null,
            firstReleaseDate = firstReleaseDate,
            latestReleaseDate = latestReleaseDate,
            hiatusFrom = null,
            returnedAt = returnedAt,
        )
}
