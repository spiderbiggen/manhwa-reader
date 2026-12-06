package com.spiderbiggen.manga.domain.usecase.series

import com.spiderbiggen.manga.domain.model.series.SeriesForOverview
import kotlinx.coroutines.flow.Flow

fun interface GetOverviewSeries {
    operator fun invoke(): Flow<List<SeriesForOverview>>
}
