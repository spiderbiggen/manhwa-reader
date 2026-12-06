package com.spiderbiggen.manga.data.usecase.chapter

import com.spiderbiggen.manga.data.source.local.repository.ChapterRepository
import com.spiderbiggen.manga.domain.model.chapter.ChapterForOverview
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.usecase.chapter.GetOverviewChapters
import kotlinx.coroutines.flow.Flow

class GetOverviewChaptersImpl(private val chapterRepository: ChapterRepository) :
    GetOverviewChapters {
    override fun invoke(id: SeriesId): Flow<List<ChapterForOverview>> =
        chapterRepository.getChaptersAsFlow(id)
}
