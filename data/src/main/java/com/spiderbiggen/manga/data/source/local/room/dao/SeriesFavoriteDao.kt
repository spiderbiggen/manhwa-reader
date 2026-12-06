package com.spiderbiggen.manga.data.source.local.room.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesFavoriteEntity
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlinx.coroutines.flow.Flow

/**
 * Which series are favorites. Values changed on this device are marked until the server has
 * received them.
 */
@Dao
interface SeriesFavoriteDao {
    @Upsert suspend fun insert(values: List<SeriesFavoriteEntity>)

    @Query("SELECT * FROM series_favorite") suspend fun getAll(): List<SeriesFavoriteEntity>

    @Query("SELECT * FROM series_favorite WHERE needs_sync = 1")
    suspend fun getUnsynced(): List<SeriesFavoriteEntity>

    @Query("SELECT * FROM series_favorite WHERE series_id = :seriesId")
    suspend fun find(seriesId: SeriesId): SeriesFavoriteEntity?

    @Query("SELECT is_favorite FROM series_favorite WHERE series_id = :seriesId")
    suspend fun isFavorite(seriesId: SeriesId): Boolean?

    @Query("SELECT is_favorite FROM series_favorite WHERE series_id = :seriesId")
    fun isFavoriteFlow(seriesId: SeriesId): Flow<Boolean?>

    /** Stores the values of the server that are not older than the ones on this device. */
    @Transaction
    suspend fun applyRemote(values: List<SeriesFavoriteEntity>) {
        insert(
            values.filter { remote ->
                val local = find(remote.seriesId)
                local == null || remote.updatedAt >= local.updatedAt
            }
        )
    }

    /**
     * Settles values that were sent to the server, replacing each with the one the server kept
     * instead, if any. A value that changed on this device in the meantime is left to be sent
     * again.
     */
    @Transaction
    suspend fun acknowledge(sent: List<SeriesFavoriteEntity>, kept: List<SeriesFavoriteEntity>) {
        val replacements = kept.associateBy { it.seriesId }
        insert(
            sent.mapNotNull { value ->
                val local = find(value.seriesId)
                if (local?.updatedAt != value.updatedAt) return@mapNotNull null
                (replacements[value.seriesId] ?: value).copy(needsSync = false)
            }
        )
    }
}
