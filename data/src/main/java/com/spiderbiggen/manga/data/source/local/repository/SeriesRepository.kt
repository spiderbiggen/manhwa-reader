package com.spiderbiggen.manga.data.source.local.repository

import arrow.core.Either
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.local.room.dao.LocalSeriesDao
import com.spiderbiggen.manga.data.source.local.room.model.series.LocalSeriesEntity
import com.spiderbiggen.manga.data.source.local.room.model.series.SeriesChapterSyncEntity
import com.spiderbiggen.manga.data.usecase.appError
import com.spiderbiggen.manga.data.usecase.manga.mapper.ToDomainManga
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.manga.MangaForOverview
import com.spiderbiggen.manga.domain.model.manga.MangaWithFavorite
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SeriesRepository(private val seriesDao: LocalSeriesDao, private val toDomain: ToDomainManga) {

    suspend fun insert(series: List<LocalSeriesEntity>): Either<AppError, Unit> = either {
        appError { seriesDao.insert(series) }
    }

    fun getSeriesForOverview(): Flow<List<MangaForOverview>> =
        seriesDao.getAllNotDropped().map { entities ->
            entities.map {
                MangaForOverview(
                    manga = toDomain(it.series),
                    isFavorite = it.isFavorite,
                    isRead = it.isRead,
                    lastChapterId = it.lastChapterId,
                    readChapterCount = it.readChapterCount,
                    totalChapterCount = it.totalChapterCount,
                )
            }
        }

    fun getSeriesWithFavoriteStatus(id: SeriesId): Flow<MangaWithFavorite?> =
        seriesDao.getWithFavorite(id).map { entity ->
            entity?.let {
                MangaWithFavorite(
                    manga = toDomain(it.series),
                    isFavorite = it.isFavorite,
                )
            }
        }

    suspend fun getSeriesForUpdate(): Either<AppError, Set<SeriesId>> = either {
        appError { seriesDao.getForUpdate().toSet() }
    }

    suspend fun getLastUpdatedAt(): Either<AppError, Instant?> = either {
        appError { seriesDao.getLastUpdatedAt() }
    }

    suspend fun getLastChapterUpdatedAt(id: SeriesId): Either<AppError, Instant?> = either {
        appError { seriesDao.getLastChapterUpdatedAt(id) }
    }

    suspend fun markChaptersSynced(
        id: SeriesId,
        lastChapterUpdatedAt: Instant,
    ): Either<AppError, Unit> = either {
        appError { seriesDao.markChaptersSynced(SeriesChapterSyncEntity(id, lastChapterUpdatedAt)) }
    }
}
