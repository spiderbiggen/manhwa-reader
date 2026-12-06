package com.spiderbiggen.manga.domain.usecase.remote

import arrow.core.Either
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.id.SeriesId

fun interface UpdateChaptersFromRemote {
    suspend operator fun invoke(seriesId: SeriesId, skipCache: Boolean): Either<AppError, Unit>
}
