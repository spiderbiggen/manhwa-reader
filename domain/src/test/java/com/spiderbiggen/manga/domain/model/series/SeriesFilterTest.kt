package com.spiderbiggen.manga.domain.model.series

import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Instant
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SeriesFilterTest {
    @Test
    fun `given a read series when unread filter matches then result is false`() {
        assertFalse(SeriesFilter.Unread.matches(overview(isRead = true)))
    }

    @Test
    fun `given an unread series when unread filter matches then result is true`() {
        assertTrue(SeriesFilter.Unread.matches(overview(isRead = false)))
    }

    @Test
    fun `given a favorite series when favorites filter matches then result is true`() {
        assertTrue(SeriesFilter.Favorites.matches(overview(isFavorite = true)))
    }

    @Test
    fun `given a non favorite series when favorites filter matches then result is false`() {
        assertFalse(SeriesFilter.Favorites.matches(overview(isFavorite = false)))
    }

    @Test
    fun `given multiple active filters when all predicates match then series is included`() {
        val filters = persistentSetOf(SeriesFilter.Unread, SeriesFilter.Favorites)

        assertTrue(filters.all { it.matches(overview(isRead = false, isFavorite = true)) })
    }

    @Test
    fun `given multiple active filters when one predicate does not match then series is excluded`() {
        val filters = persistentSetOf(SeriesFilter.Unread, SeriesFilter.Favorites)

        assertFalse(filters.all { it.matches(overview(isRead = true, isFavorite = true)) })
    }

    private fun overview(
        isRead: Boolean = false,
        isFavorite: Boolean = false,
    ) =
        SeriesForOverview(
            series =
                Series(
                    sources = persistentListOf("test"),
                    id = SeriesId("test"),
                    title = "Test",
                    coverImage = "",
                    dominantColor = null,
                    description = null,
                    status = "Ongoing",
                    updatedAt = Instant.parse("2024-01-01T00:00:00Z"),
                ),
            isFavorite = isFavorite,
            isRead = isRead,
            lastChapterId = ChapterId("chapter"),
            readChapterCount = 0,
            totalChapterCount = 1,
        )
}
