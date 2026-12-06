package com.spiderbiggen.manga.data.usecase.series.mapper

import com.spiderbiggen.manga.data.source.local.room.model.series.LocalSeriesForOverviewEntity
import com.spiderbiggen.manga.domain.model.home.HomeCandidate
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlinx.collections.immutable.toImmutableList

class ToHomeCandidate(private val toDomain: ToDomainSeries) {
    operator fun invoke(entity: LocalSeriesForOverviewEntity): HomeCandidate {
        val series = entity.series
        return HomeCandidate(
            series = toDomain(series),
            isFavorite = entity.isFavorite,
            readChapterCount = entity.readChapterCount,
            totalChapterCount = entity.totalChapterCount,
            lastReadAt = entity.lastReadAt,
            lastReadChapter = entity.lastReadChapter,
            genres = series.genres.toImmutableList(),
            rating = series.rating?.toDouble(),
            recommendations = series.recommendations.map(::SeriesId).toImmutableList(),
            latestChapter = latestChapter(series.latestChapterIndex, series.latestChapterSubIndex),
            firstReleaseDate = series.firstReleaseDate,
            latestReleaseDate = series.latestReleaseDate,
            hiatusFrom = series.hiatusFrom,
            returnedAt = series.returnedAt,
        )
    }

    /** Chapter 12 with sub index 5 is shown as 12.5. */
    private fun latestChapter(index: Int?, subIndex: Int?): Double? =
        when {
            index == null -> null
            subIndex == null -> index.toDouble()
            else -> "$index.$subIndex".toDouble()
        }
}
