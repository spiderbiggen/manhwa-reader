package com.spiderbiggen.manga.domain.usecase.favorite

import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlinx.coroutines.flow.Flow

fun interface IsFavoriteFlow {
    operator fun invoke(id: SeriesId): Flow<Boolean>
}
