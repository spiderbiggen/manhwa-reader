package com.spiderbiggen.manga.data.usecase.series.mapper

import com.spiderbiggen.manga.data.source.local.room.model.series.LocalSeriesEntity
import com.spiderbiggen.manga.domain.model.series.Series
import kotlinx.collections.immutable.toImmutableList

class ToDomainSeries {
    operator fun invoke(entity: LocalSeriesEntity): Series =
        Series(
            sources = entity.sources.toImmutableList(),
            id = entity.id,
            title = entity.title,
            coverImage = entity.cover,
            dominantColor = entity.dominantColor,
            description = entity.description,
            status = entity.status,
            updatedAt = entity.updatedAt,
        )
}
