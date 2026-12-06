package com.spiderbiggen.manga.data.source.local.room.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesSourceEntity
import com.spiderbiggen.manga.domain.model.id.SeriesId

/**
 * The preferred source per series. Values changed on this device are marked until the server has
 * received them.
 */
@Dao
interface SeriesSourceDao {
    @Upsert suspend fun insert(values: List<SeriesSourceEntity>)

    @Query("SELECT * FROM series_source") suspend fun getAll(): List<SeriesSourceEntity>

    @Query("SELECT * FROM series_source WHERE needs_sync = 1")
    suspend fun getUnsynced(): List<SeriesSourceEntity>

    @Query("SELECT * FROM series_source WHERE series_id = :seriesId")
    suspend fun find(seriesId: SeriesId): SeriesSourceEntity?

    /** Stores the values of the server that are not older than the ones on this device. */
    @Transaction
    suspend fun applyRemote(values: List<SeriesSourceEntity>) {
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
    suspend fun acknowledge(sent: List<SeriesSourceEntity>, kept: List<SeriesSourceEntity>) {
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
