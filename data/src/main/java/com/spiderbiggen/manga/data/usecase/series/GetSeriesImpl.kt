package com.spiderbiggen.manga.data.usecase.series

import com.spiderbiggen.manga.data.source.local.repository.SeriesRepository
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.series.SeriesWithFavorite
import com.spiderbiggen.manga.domain.usecase.series.GetSeries
import kotlinx.coroutines.flow.Flow

class GetSeriesImpl(private val seriesRepository: SeriesRepository) : GetSeries {
    override fun invoke(id: SeriesId): Flow<SeriesWithFavorite?> =
        seriesRepository.getSeriesWithFavoriteStatus(id)
}
