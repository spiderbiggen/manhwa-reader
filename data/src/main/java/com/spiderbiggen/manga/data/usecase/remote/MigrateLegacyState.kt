package com.spiderbiggen.manga.data.usecase.remote

import arrow.core.Either
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.local.room.dao.LegacyStateDao
import com.spiderbiggen.manga.data.source.local.room.migration.resolveLegacyState
import com.spiderbiggen.manga.data.source.remote.SeriesService
import com.spiderbiggen.manga.data.usecase.appError
import com.spiderbiggen.manga.domain.model.AppError
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Moves the favorites and reads that were set aside by the move to series onto their series. This
 * needs the server, and what it can't place stays for the next time the app starts.
 */
class MigrateLegacyState(
    private val seriesService: SeriesService,
    private val legacyStateDao: LegacyStateDao,
) {
    private val mutex = Mutex()
    private var isDone = false

    suspend operator fun invoke(): Either<AppError, Unit> = either {
        mutex.withLock {
            if (isDone) return@withLock
            appError {
                val favorites = legacyStateDao.getFavorites()
                val reads = legacyStateDao.getReads()
                if (favorites.isNotEmpty() || reads.isNotEmpty()) {
                    val ids = seriesService.getLegacyIds()
                    legacyStateDao.apply(resolveLegacyState(favorites, reads, ids))
                }
            }
            isDone = true
        }
    }
}
