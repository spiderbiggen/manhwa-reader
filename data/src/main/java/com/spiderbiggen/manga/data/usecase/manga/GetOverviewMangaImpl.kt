package com.spiderbiggen.manga.data.usecase.manga

import com.spiderbiggen.manga.data.source.local.repository.SeriesRepository
import com.spiderbiggen.manga.domain.model.manga.MangaForOverview
import com.spiderbiggen.manga.domain.usecase.manga.GetOverviewManga
import kotlinx.coroutines.flow.Flow

class GetOverviewMangaImpl(private val seriesRepository: SeriesRepository) : GetOverviewManga {
    override fun invoke(): Flow<List<MangaForOverview>> = seriesRepository.getSeriesForOverview()
}
