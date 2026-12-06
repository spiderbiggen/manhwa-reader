package com.spiderbiggen.manga.domain.usecase.chapter

import com.spiderbiggen.manga.domain.model.chapter.ChapterForOverview
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlinx.coroutines.flow.Flow

fun interface GetOverviewChapters {
    operator fun invoke(id: SeriesId): Flow<List<ChapterForOverview>>
}
