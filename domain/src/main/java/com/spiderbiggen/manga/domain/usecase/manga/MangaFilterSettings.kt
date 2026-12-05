package com.spiderbiggen.manga.domain.usecase.manga

import arrow.core.Either
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.manga.MangaFilter
import kotlinx.coroutines.flow.Flow

/** The filters chosen for the manga list, remembered on this device. */
interface MangaFilterSettings {
    val active: Flow<Set<MangaFilter>>

    suspend fun set(filter: MangaFilter, enabled: Boolean): Either<AppError, Unit>

    suspend fun clear(): Either<AppError, Unit>
}
