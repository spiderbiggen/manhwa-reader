package com.spiderbiggen.manga.domain.usecase.favorite

import arrow.core.Either
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.id.SeriesId

fun interface ToggleFavorite {
    suspend operator fun invoke(id: SeriesId): Either<AppError, Boolean>
}
