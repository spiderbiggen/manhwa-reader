package com.spiderbiggen.manga.data.usecase.series

import com.spiderbiggen.manga.data.source.local.repository.SeriesRepository
import com.spiderbiggen.manga.domain.model.series.SeriesForOverview
import com.spiderbiggen.manga.domain.usecase.series.GetOverviewSeries
import kotlinx.coroutines.flow.Flow

class GetOverviewSeriesImpl(private val seriesRepository: SeriesRepository) : GetOverviewSeries {
    override fun invoke(): Flow<List<SeriesForOverview>> = seriesRepository.getSeriesForOverview()
}
