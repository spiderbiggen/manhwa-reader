package com.spiderbiggen.manga.domain.model.series

import com.spiderbiggen.manga.domain.model.id.ChapterId

data class SeriesForOverview(
    val series: Series,
    val isFavorite: Boolean,
    val isRead: Boolean,
    val lastChapterId: ChapterId?,
    val readChapterCount: Int,
    val totalChapterCount: Int,
)
