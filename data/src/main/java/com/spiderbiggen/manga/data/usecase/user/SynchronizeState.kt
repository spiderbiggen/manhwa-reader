package com.spiderbiggen.manga.data.usecase.user

import arrow.core.Either
import arrow.core.raise.Raise
import arrow.core.raise.either
import arrow.fx.coroutines.parMapOrAccumulate
import arrow.fx.coroutines.parZip
import com.spiderbiggen.manga.data.source.local.room.dao.SeriesFavoriteDao
import com.spiderbiggen.manga.data.source.local.room.dao.SeriesReadDao
import com.spiderbiggen.manga.data.source.local.room.dao.SeriesSourceDao
import com.spiderbiggen.manga.data.source.local.room.model.chapter.ChapterKey
import com.spiderbiggen.manga.data.source.local.room.model.chapter.NO_SUB_INDEX
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesFavoriteEntity
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesReadEntity
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesSourceEntity
import com.spiderbiggen.manga.data.source.remote.UserService
import com.spiderbiggen.manga.data.source.remote.model.user.FavoriteState
import com.spiderbiggen.manga.data.source.remote.model.user.SeriesReadState
import com.spiderbiggen.manga.data.source.remote.model.user.SourceState
import com.spiderbiggen.manga.data.source.remote.model.withoutHyphens
import com.spiderbiggen.manga.data.usecase.appError
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Instant

private const val CHUNK_SIZE = 100

/** Exchanges the favorites, reads and preferred sources of the signed in user with the server. */
class SynchronizeState(
    private val userService: UserService,
    private val favoriteDao: SeriesFavoriteDao,
    private val readDao: SeriesReadDao,
    private val sourceDao: SeriesSourceDao,
) {
    /** Without a [since] everything is sent and fetched, as the first time for a user. */
    suspend operator fun invoke(since: Instant?): Either<AppError, Unit> = either {
        parZip(
            { syncFavorites(since) },
            { syncReads(since) },
            { syncSources(since) },
        ) { _, _, _ ->
        }
    }

    private suspend fun Raise<AppError>.syncFavorites(since: Instant?) {
        val local = appError {
            if (since == null) favoriteDao.getAll() else favoriteDao.getUnsynced()
        }
        sendInChunks(local) { chunk ->
            val kept =
                userService.updateFavorites(
                    chunk.associate { it.seriesId to FavoriteState(it.isFavorite, it.updatedAt) }
                )
            favoriteDao.acknowledge(chunk, kept.toFavorites())
        }
        appError { favoriteDao.applyRemote(userService.getFavorites(since).toFavorites()) }
    }

    private suspend fun Raise<AppError>.syncReads(since: Instant?) {
        val local = appError { if (since == null) readDao.getAll() else readDao.getUnsynced() }
        sendInChunks(local) { chunk ->
            val kept = userService.updateReads(chunk.map { it.toRemote() })
            readDao.acknowledge(chunk, kept.map { it.toLocal() })
        }
        appError { readDao.applyRemote(userService.getReads(since).map { it.toLocal() }) }
    }

    private suspend fun Raise<AppError>.syncSources(since: Instant?) {
        val local = appError { if (since == null) sourceDao.getAll() else sourceDao.getUnsynced() }
        sendInChunks(local) { chunk ->
            val kept =
                userService.updateSources(
                    chunk.associate { it.seriesId to SourceState(it.source, it.updatedAt) }
                )
            sourceDao.acknowledge(chunk, kept.toSources())
        }
        appError { sourceDao.applyRemote(userService.getSources(since).toSources()) }
    }

    private suspend fun <T> Raise<AppError>.sendInChunks(
        values: List<T>,
        send: suspend (List<T>) -> Unit,
    ) {
        values
            .chunked(CHUNK_SIZE)
            .parMapOrAccumulate { chunk -> appError { send(chunk) } }
            .onLeft { raise(if (it.size == 1) it.first() else AppError.Multi(it)) }
    }
}

private fun Map<SeriesId, FavoriteState>.toFavorites() = map { (id, state) ->
    SeriesFavoriteEntity(id.withoutHyphens(), state.isFavorite, state.updatedAt, needsSync = false)
}

private fun Map<SeriesId, SourceState>.toSources() = map { (id, state) ->
    SeriesSourceEntity(id.withoutHyphens(), state.source, state.updatedAt, needsSync = false)
}

private fun SeriesReadEntity.toRemote() =
    SeriesReadState(
        seriesId = key.seriesId,
        index = key.index.toUInt(),
        subIndex = key.subIndex.takeIf { it != NO_SUB_INDEX }?.toUInt(),
        isRead = isRead,
        updatedAt = updatedAt,
    )

private fun SeriesReadState.toLocal() =
    SeriesReadEntity(
        key =
            ChapterKey(
                seriesId = seriesId.withoutHyphens(),
                index = index.toInt(),
                subIndex = subIndex?.toInt() ?: NO_SUB_INDEX,
            ),
        isRead = isRead,
        updatedAt = updatedAt,
        needsSync = false,
    )
