package com.spiderbiggen.manga.data.source.local.repository

import arrow.core.Either
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.local.room.dao.SeriesReadDao
import com.spiderbiggen.manga.data.source.local.room.model.chapter.ChapterKey
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesReadEntity
import com.spiderbiggen.manga.data.usecase.appError
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.id.ChapterId
import kotlinx.coroutines.flow.Flow

class ReadRepository(private val readDao: SeriesReadDao) {

    fun getFlow(id: ChapterId): Flow<Boolean?> = readDao.isReadFlow(id)

    suspend fun get(key: ChapterKey): Either<AppError, Boolean> = either {
        appError { readDao.find(key.seriesId, key.index, key.subIndex)?.isRead == true }
    }

    suspend fun set(key: ChapterKey, isRead: Boolean): Either<AppError, Unit> =
        set(setOf(key), isRead)

    suspend fun set(keys: Set<ChapterKey>, isRead: Boolean): Either<AppError, Unit> = either {
        if (keys.isEmpty()) return@either
        appError { readDao.insert(keys.map { SeriesReadEntity(it, isRead) }) }
    }
}
