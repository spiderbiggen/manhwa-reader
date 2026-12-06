package com.spiderbiggen.manga.presentation.ui.series.chapter.list.model

import androidx.compose.runtime.Immutable

/** The chapter the reader should continue with, and whether they have started the series. */
@Immutable data class NextChapter(val chapter: ChapterRowData, val hasStarted: Boolean)

/**
 * Finds the chapter to continue with in a list ordered newest first.
 *
 * This is the closest unread chapter that is newer than the newest read chapter. A series without
 * any read chapter starts at its oldest chapter. Returns `null` when there is nothing left to read.
 */
fun findNextChapter(chapters: List<ChapterRowData>): NextChapter? {
    val newestReadIndex = chapters.indexOfFirst { it.isRead }
    return when {
        chapters.isEmpty() -> null
        newestReadIndex == -1 -> NextChapter(chapters.last(), hasStarted = false)
        else ->
            chapters
                .subList(0, newestReadIndex)
                .lastOrNull { !it.isRead }
                ?.let { NextChapter(it, hasStarted = true) }
    }
}
