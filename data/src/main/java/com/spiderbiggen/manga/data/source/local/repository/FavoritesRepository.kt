package com.spiderbiggen.manga.data.source.local.repository

import arrow.core.Either
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.local.room.dao.SeriesFavoriteDao
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesFavoriteEntity
import com.spiderbiggen.manga.data.usecase.appError
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlinx.coroutines.flow.Flow

class FavoritesRepository(private val favoritesDao: SeriesFavoriteDao) {
    fun getFlow(id: SeriesId): Flow<Boolean?> = favoritesDao.isFavoriteFlow(id)

    suspend fun get(id: SeriesId): Either<AppError, Boolean> = either {
        appError { favoritesDao.isFavorite(id) == true }
    }

    suspend fun set(id: SeriesId, isFavorite: Boolean): Either<AppError, Unit> = either {
        appError { favoritesDao.insert(listOf(SeriesFavoriteEntity(id, isFavorite))) }
    }
}
