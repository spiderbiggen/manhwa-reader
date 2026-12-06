package com.spiderbiggen.manga.data.usecase.manga.mapper

import com.spiderbiggen.manga.data.source.local.room.model.series.LocalSeriesEntity
import com.spiderbiggen.manga.domain.model.manga.Manga
import kotlinx.collections.immutable.toImmutableList

class ToDomainManga {
    operator fun invoke(entity: LocalSeriesEntity): Manga =
        Manga(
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
