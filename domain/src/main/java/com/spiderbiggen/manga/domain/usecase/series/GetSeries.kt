package com.spiderbiggen.manga.domain.usecase.series

import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.series.SeriesWithFavorite
import kotlinx.coroutines.flow.Flow

fun interface GetSeries {
    operator fun invoke(id: SeriesId): Flow<SeriesWithFavorite?>
}
