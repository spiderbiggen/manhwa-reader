package com.spiderbiggen.manga.data.source.local.room.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesReadEntity
import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlinx.coroutines.flow.Flow

/**
 * Which chapter numbers are read. Values changed on this device are marked until the server has
 * received them.
 */
@Dao
interface SeriesReadDao {
    @Upsert suspend fun insert(values: List<SeriesReadEntity>)

    @Query("SELECT * FROM series_read") suspend fun getAll(): List<SeriesReadEntity>

    @Query("SELECT * FROM series_read WHERE needs_sync = 1")
    suspend fun getUnsynced(): List<SeriesReadEntity>

    @Query(
        "SELECT * FROM series_read WHERE series_id = :seriesId AND index_num = :index AND sub_index = :subIndex"
    )
    suspend fun find(seriesId: SeriesId, index: Int, subIndex: Int): SeriesReadEntity?

    @Query(
        """
        SELECT r.is_read
        FROM chapter c
            JOIN series_read r ON r.series_id = c.series_id
                AND r.index_num = c.index_num AND r.sub_index = c.sub_index
        WHERE c.id = :id
        LIMIT 1
        """
    )
    fun isReadFlow(id: ChapterId): Flow<Boolean?>

    /** Stores the values of the server that are not older than the ones on this device. */
    @Transaction
    suspend fun applyRemote(values: List<SeriesReadEntity>) {
        insert(
            values.filter { remote ->
                val local = find(remote.key.seriesId, remote.key.index, remote.key.subIndex)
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
    suspend fun acknowledge(sent: List<SeriesReadEntity>, kept: List<SeriesReadEntity>) {
        val replacements = kept.associateBy { it.key }
        insert(
            sent.mapNotNull { value ->
                val local = find(value.key.seriesId, value.key.index, value.key.subIndex)
                if (local?.updatedAt != value.updatedAt) return@mapNotNull null
                (replacements[value.key] ?: value).copy(needsSync = false)
            }
        )
    }
}
