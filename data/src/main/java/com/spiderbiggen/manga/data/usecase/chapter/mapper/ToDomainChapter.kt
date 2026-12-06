package com.spiderbiggen.manga.data.usecase.chapter.mapper

import com.spiderbiggen.manga.data.source.local.room.model.chapter.LocalChapterEntity
import com.spiderbiggen.manga.data.source.local.room.model.chapter.NO_SUB_INDEX
import com.spiderbiggen.manga.domain.model.chapter.Chapter

class ToDomainChapter {
    operator fun invoke(entity: LocalChapterEntity): Chapter =
        Chapter(
            id = entity.id,
            index = entity.key.index.toUInt(),
            subIndex = entity.key.subIndex.takeIf { it != NO_SUB_INDEX }?.toUInt(),
            title = entity.title,
            date = entity.date,
            updatedAt = entity.updatedAt,
        )
}
