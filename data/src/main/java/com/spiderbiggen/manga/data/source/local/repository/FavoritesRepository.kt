package com.spiderbiggen.manga.data.source.local.repository

import arrow.core.Either
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.local.room.dao.SeriesFavoriteDao
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesFavoriteEntity
import com.spiderbiggen.manga.data.usecase.appError
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.id.MangaId
import kotlinx.coroutines.flow.Flow

class FavoritesRepository(private val favoritesDao: SeriesFavoriteDao) {
    fun getFlow(id: MangaId): Flow<Boolean?> = favoritesDao.isFavoriteFlow(id)

    suspend fun get(id: MangaId): Either<AppError, Boolean> = either {
        appError { favoritesDao.isFavorite(id) == true }
    }

    suspend fun set(id: MangaId, isFavorite: Boolean): Either<AppError, Unit> = either {
        appError { favoritesDao.insert(listOf(SeriesFavoriteEntity(id, isFavorite))) }
    }
}
