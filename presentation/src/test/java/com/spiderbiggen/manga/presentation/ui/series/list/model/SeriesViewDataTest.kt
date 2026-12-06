package com.spiderbiggen.manga.presentation.ui.series.list.model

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
