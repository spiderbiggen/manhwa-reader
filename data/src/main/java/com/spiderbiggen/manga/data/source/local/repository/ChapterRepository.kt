package com.spiderbiggen.manga.data.source.local.repository

import arrow.core.Either
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.local.room.dao.LocalChapterDao
import com.spiderbiggen.manga.data.source.local.room.dao.SeriesSourceDao
import com.spiderbiggen.manga.data.source.local.room.model.chapter.ChapterKey
import com.spiderbiggen.manga.data.source.local.room.model.chapter.LocalChapterEntity
import com.spiderbiggen.manga.data.source.local.room.model.chapter.LocalChapterSource
import com.spiderbiggen.manga.data.source.local.room.model.chapter.sourceFor
import com.spiderbiggen.manga.data.usecase.appError
import com.spiderbiggen.manga.data.usecase.chapter.mapper.ToDomainChapter
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.chapter.ChapterForOverview
import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ChapterRepository(
    private val chapterDao: LocalChapterDao,
    private val sourceDao: SeriesSourceDao,
    private val toDomain: ToDomainChapter,
) {
    suspend fun insert(chapters: List<LocalChapterEntity>): Either<AppError, Unit> = either {
        appError { chapterDao.insert(chapters) }
    }

    suspend fun replace(
        seriesId: SeriesId,
        chapters: List<LocalChapterEntity>,
    ): Either<AppError, Unit> = either {
        appError { chapterDao.replace(seriesId, chapters) }
    }

    suspend fun getLastUpdatedAtBySeriesId(seriesId: SeriesId): Either<AppError, Instant?> =
        either {
            appError { chapterDao.getLastUpdatedAtBySeriesId(seriesId) }
        }

    fun getChaptersAsFlow(seriesId: SeriesId): Flow<List<ChapterForOverview>> =
        chapterDao.getFlowForSeriesOverview(seriesId).map { entities ->
            entities.map {
                ChapterForOverview(
                    chapter = toDomain(it.chapter),
                    isRead = it.isRead,
                )
            }
        }

    fun getChapterAsFlow(id: ChapterId): Flow<ChapterForOverview?> =
        chapterDao.getFlowForChapterOverview(id).map { entity ->
            entity?.let {
                ChapterForOverview(
                    chapter = toDomain(it.chapter),
                    isRead = it.isRead,
                )
            }
        }

    suspend fun getKey(id: ChapterId): Either<AppError, ChapterKey> = either {
        appError { checkNotNull(chapterDao.get(id)).key }
    }

    /** The source to read a chapter from, following the preference for its series. */
    suspend fun getPreferredSource(id: ChapterId): Either<AppError, LocalChapterSource> = either {
        appError {
            val chapter = checkNotNull(chapterDao.get(id))
            chapter.sourceFor(sourceDao.find(chapter.key.seriesId)?.source)
        }
    }

    suspend fun getPreviousChapterKeys(id: ChapterId): Either<AppError, Set<ChapterKey>> = either {
        appError { chapterDao.getPreviousChapterKeys(id).toSet() }
    }

    suspend fun getPreviousChapterId(id: ChapterId): Either<AppError, ChapterId?> = either {
        appError { chapterDao.getPrevChapterId(id) }
    }

    suspend fun getNextChapterId(id: ChapterId): Either<AppError, ChapterId?> = either {
        appError { chapterDao.getNextChapterId(id) }
    }
}
