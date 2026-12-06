package com.spiderbiggen.manga.data.source.remote.usecase

import arrow.core.Either
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.remote.SeriesService
import com.spiderbiggen.manga.data.source.remote.model.SeriesEntity
import com.spiderbiggen.manga.data.usecase.appError
import com.spiderbiggen.manga.domain.model.AppError
import kotlin.time.Instant

class GetRemoteSeries(private val seriesService: SeriesService) {
    suspend operator fun invoke(
        since: Instant? = null,
        skipCache: Boolean = false,
    ): Either<AppError, List<SeriesEntity>> = either {
        appError {
            seriesService.getAllSeries(since, skipCache = skipCache)
        }
    }
}
