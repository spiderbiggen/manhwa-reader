package com.spiderbiggen.manga.presentation.ui.library.model

import com.spiderbiggen.manga.domain.model.id.SeriesId
import org.junit.Assert.assertEquals
import org.junit.Test

class SeriesViewDataTest {
    @Test
    fun `read progress is zero when series has no chapters`() {
        assertEquals(0f, viewData(readChapterCount = 0, totalChapterCount = 0).readProgress)
    }

    @Test
    fun `read progress is calculated from read and total chapters`() {
        assertEquals(0.4f, viewData(readChapterCount = 2, totalChapterCount = 5).readProgress)
    }

    @Test
    fun `read progress is clamped when read count exceeds total chapters`() {
        assertEquals(1f, viewData(readChapterCount = 8, totalChapterCount = 5).readProgress)
    }

    @Test
    fun `given no unread chapters when reading badge then there is none`() {
        assertEquals(null, viewData(readChapterCount = 5, totalChapterCount = 5).unreadBadge)
    }

    @Test
    fun `given one unread chapter when reading badge then the dot is enough`() {
        assertEquals(null, viewData(readChapterCount = 4, totalChapterCount = 5).unreadBadge)
    }

    @Test
    fun `given two unread chapters when reading badge then it shows the count`() {
        assertEquals("+2", viewData(readChapterCount = 3, totalChapterCount = 5).unreadBadge)
    }

    @Test
    fun `given 99 unread chapters when reading badge then it shows the exact count`() {
        assertEquals("+99", viewData(readChapterCount = 0, totalChapterCount = 99).unreadBadge)
    }

    @Test
    fun `given more than 99 unread chapters when reading badge then it is capped`() {
        assertEquals("99+", viewData(readChapterCount = 0, totalChapterCount = 100).unreadBadge)
    }

    @Test
    fun `given read count above total when reading unread count then it is zero`() {
        assertEquals(0, viewData(readChapterCount = 8, totalChapterCount = 5).unreadChapterCount)
    }

    private fun viewData(readChapterCount: Int, totalChapterCount: Int) =
        SeriesViewData(
            id = SeriesId("test"),
            source = "test",
            title = "Test",
            status = "Ongoing",
            coverImage = "",
            updatedAt = null,
            isFavorite = false,
            isRead = false,
            readChapterCount = readChapterCount,
            totalChapterCount = totalChapterCount,
            dominantColor = null,
        )
}
