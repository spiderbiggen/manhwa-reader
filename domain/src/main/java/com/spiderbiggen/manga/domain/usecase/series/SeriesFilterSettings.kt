package com.spiderbiggen.manga.domain.usecase.series

import arrow.core.Either
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.series.SeriesFilter
import kotlinx.coroutines.flow.Flow

/** The filters chosen for the series list, remembered on this device. */
interface SeriesFilterSettings {
    val active: Flow<Set<SeriesFilter>>

    suspend fun set(filter: SeriesFilter, enabled: Boolean): Either<AppError, Unit>

    suspend fun clear(): Either<AppError, Unit>
}
