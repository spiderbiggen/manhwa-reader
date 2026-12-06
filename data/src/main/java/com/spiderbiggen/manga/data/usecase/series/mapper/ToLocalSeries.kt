package com.spiderbiggen.manga.data.usecase.series.mapper

import com.spiderbiggen.manga.data.source.local.room.model.series.LocalSeriesEntity
import com.spiderbiggen.manga.data.source.remote.model.SeriesEntity

class ToLocalSeries {
    operator fun invoke(entity: SeriesEntity) =
        LocalSeriesEntity(
            id = entity.id,
            title = entity.title,
            cover = entity.cover,
            dominantColor = entity.dominantColor,
            description = entity.description,
            status = entity.status,
            sources = entity.sources,
            updatedAt = entity.updatedAt,
            lastChapterUpdatedAt = entity.lastChapterUpdatedAt,
            genres = entity.genres,
            rating = entity.rating,
            recommendations = entity.recommendations.map { it.value },
            latestChapterIndex = entity.latestChapter?.index?.toInt(),
            latestChapterSubIndex = entity.latestChapter?.subIndex?.toInt(),
            firstReleaseDate = entity.firstReleaseDate,
            latestReleaseDate = entity.latestReleaseDate,
            hiatusFrom = entity.hiatusFrom,
            returnedAt = entity.returnedAt,
        )
}
