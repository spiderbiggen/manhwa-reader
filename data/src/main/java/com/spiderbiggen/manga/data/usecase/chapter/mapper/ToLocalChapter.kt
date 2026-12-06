package com.spiderbiggen.manga.data.usecase.chapter.mapper

import com.spiderbiggen.manga.data.source.local.room.model.chapter.ChapterKey
import com.spiderbiggen.manga.data.source.local.room.model.chapter.LocalChapterEntity
import com.spiderbiggen.manga.data.source.local.room.model.chapter.LocalChapterSource
import com.spiderbiggen.manga.data.source.local.room.model.chapter.NO_SUB_INDEX
import com.spiderbiggen.manga.data.source.remote.model.SeriesChapterEntity
import com.spiderbiggen.manga.domain.model.id.SeriesId

class ToLocalChapter {
    operator fun invoke(seriesId: SeriesId, entity: SeriesChapterEntity) =
        LocalChapterEntity(
            key =
                ChapterKey(
                    seriesId = seriesId,
                    index = entity.index.toInt(),
                    subIndex = entity.subIndex?.toInt() ?: NO_SUB_INDEX,
                ),
            id = entity.id,
            source = entity.source,
            baseUrl = entity.baseUrl,
            images = entity.images.toInt(),
            title = entity.title,
            date = entity.date,
            updatedAt = entity.updatedAt,
            alternatives =
                entity.alternatives.map {
                    LocalChapterSource(it.id, it.source, it.baseUrl, it.images.toInt())
                },
        )

    operator fun invoke(
        seriesId: SeriesId,
        entities: List<SeriesChapterEntity>,
    ): List<LocalChapterEntity> = entities.map { invoke(seriesId, it) }
}
