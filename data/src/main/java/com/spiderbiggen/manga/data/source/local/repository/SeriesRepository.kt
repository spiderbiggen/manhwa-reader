package com.spiderbiggen.manga.data.source.local.repository

import arrow.core.Either
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.local.room.dao.LocalSeriesDao
import com.spiderbiggen.manga.data.source.local.room.model.series.LocalSeriesEntity
import com.spiderbiggen.manga.data.source.local.room.model.series.SeriesChapterSyncEntity
import com.spiderbiggen.manga.data.usecase.appError
import com.spiderbiggen.manga.data.usecase.series.mapper.ToDomainSeries
import com.spiderbiggen.manga.data.usecase.series.mapper.ToHomeCandidate
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.home.HomeCandidate
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.series.SeriesForOverview
import com.spiderbiggen.manga.domain.model.series.SeriesWithFavorite
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SeriesRepository(
    private val seriesDao: LocalSeriesDao,
    private val toDomain: ToDomainSeries,
    private val toHomeCandidate: ToHomeCandidate,
) {

    suspend fun insert(series: List<LocalSeriesEntity>): Either<AppError, Unit> = either {
        appError { seriesDao.insert(series) }
    }

    fun getSeriesForOverview(): Flow<List<SeriesForOverview>> =
        seriesDao.getAllNotDropped().map { entities ->
            entities.map {
                SeriesForOverview(
                    series = toDomain(it.series),
                    isFavorite = it.isFavorite,
                    isRead = it.isRead,
                    lastChapterId = it.lastChapterId,
                    readChapterCount = it.readChapterCount,
                    totalChapterCount = it.totalChapterCount,
                )
            }
        }

    fun getHomeCandidates(): Flow<List<HomeCandidate>> =
        seriesDao.getAllNotDropped().map { entities -> entities.map(toHomeCandidate::invoke) }

    fun getSeriesWithFavoriteStatus(id: SeriesId): Flow<SeriesWithFavorite?> =
        seriesDao.getWithFavorite(id).map { entity ->
            entity?.let {
                SeriesWithFavorite(
                    series = toDomain(it.series),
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
