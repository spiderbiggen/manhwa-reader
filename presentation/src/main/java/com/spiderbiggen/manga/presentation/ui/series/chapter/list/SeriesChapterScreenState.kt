package com.spiderbiggen.manga.presentation.ui.series.chapter.list

import androidx.compose.runtime.Immutable
import com.spiderbiggen.manga.presentation.ui.series.chapter.list.model.ChapterRowData
import com.spiderbiggen.manga.presentation.ui.series.chapter.list.model.NextChapter
import com.spiderbiggen.manga.presentation.ui.series.chapter.list.model.findNextChapter
import kotlinx.collections.immutable.ImmutableList

@Immutable
sealed interface SeriesChapterScreenState {
    @Immutable data object Loading : SeriesChapterScreenState

    @Immutable
    data class Ready(
        val title: String?,
        val isFavorite: Boolean,
        val chapters: ImmutableList<ChapterRowData>,
    ) : SeriesChapterScreenState {
        val nextChapter: NextChapter? by
            lazy(LazyThreadSafetyMode.NONE) { findNextChapter(chapters) }
    }

    @Immutable data class Error(val message: String) : SeriesChapterScreenState
}
