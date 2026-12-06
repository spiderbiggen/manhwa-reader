package com.spiderbiggen.manga.presentation.ui.series.chapter.list.model

import com.spiderbiggen.manga.domain.model.id.ChapterId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NextChapterTest {
    @Test
    fun `given no chapters when finding next chapter then returns null`() {
        assertNull(findNextChapter(emptyList()))
    }

    @Test
    fun `given nothing read when finding next chapter then starts at the oldest chapter`() {
        val result = findNextChapter(listOf(row(3), row(2), row(1)))

        assertEquals(NextChapter(row(1), hasStarted = false), result)
    }

    @Test
    fun `given some chapters read when finding next chapter then returns the unread chapter after the newest read`() {
        val result = findNextChapter(listOf(row(4), row(3), row(2, true), row(1, true)))

        assertEquals(NextChapter(row(3), hasStarted = true), result)
    }

    @Test
    fun `given a skipped chapter below the newest read when finding next chapter then ignores it`() {
        val result = findNextChapter(listOf(row(5), row(4), row(3, true), row(2), row(1, true)))

        assertEquals(NextChapter(row(4), hasStarted = true), result)
    }

    @Test
    fun `given the newest chapter is read when finding next chapter then returns null`() {
        assertNull(findNextChapter(listOf(row(2, true), row(1))))
    }

    private fun row(index: Int, isRead: Boolean = false) =
        ChapterRowData(
            id = ChapterId(index.toString()),
            index = index.toUInt(),
            subIndex = null,
            title = null,
            date = "",
            isRead = isRead,
        )
}
