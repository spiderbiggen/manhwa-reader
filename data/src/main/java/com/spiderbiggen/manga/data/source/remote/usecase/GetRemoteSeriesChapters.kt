package com.spiderbiggen.manga.data.source.remote.usecase

import arrow.core.Either
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.remote.SeriesService
import com.spiderbiggen.manga.data.source.remote.model.SeriesChapterEntity
import com.spiderbiggen.manga.data.usecase.appError
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Instant

class GetRemoteSeriesChapters(private val seriesService: SeriesService) {
    suspend operator fun invoke(
        id: SeriesId,
        since: Instant? = null,
        skipCache: Boolean = false,
    ): Either<AppError, List<SeriesChapterEntity>> = either {
        appError {
            seriesService.getSeriesChapters(id, since, skipCache)
        }
    }
}
