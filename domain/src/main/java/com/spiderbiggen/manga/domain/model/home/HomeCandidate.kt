package com.spiderbiggen.manga.domain.model.home

import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.series.Series
import kotlin.time.Instant
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate

/** A series together with everything the home screen needs to decide where it belongs. */
data class HomeCandidate(
    val series: Series,
    val isFavorite: Boolean,
    val readChapterCount: Int,
    val totalChapterCount: Int,
    val lastReadAt: Instant?,
    val genres: ImmutableList<String>,
    val rating: Double?,
    /** Ids of series recommended for readers of this series. */
    val recommendations: ImmutableList<SeriesId>,
    val latestChapter: Double?,
    val firstReleaseDate: LocalDate?,
    val latestReleaseDate: LocalDate?,
    val hiatusFrom: LocalDate?,
    val returnedAt: LocalDate?,
    /** The highest chapter number that has been read. */
    val lastReadChapter: Int? = null,
) {
    val isStarted: Boolean
        get() = readChapterCount > 0

    val hasUnreadChapters: Boolean
        get() = totalChapterCount > readChapterCount
}
