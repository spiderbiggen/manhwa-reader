package com.spiderbiggen.manga.data.source.local.room.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import com.spiderbiggen.manga.data.source.local.room.model.chapter.ChapterKey
import com.spiderbiggen.manga.data.source.local.room.model.chapter.LocalChapterEntity
import com.spiderbiggen.manga.data.source.local.room.model.chapter.LocalChapterForOverview
import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow

@Dao
interface LocalChapterDao {
    @Upsert suspend fun insert(chapters: List<LocalChapterEntity>)

    @Query("DELETE FROM chapter WHERE series_id = :seriesId")
    suspend fun deleteForSeries(seriesId: SeriesId)

    /** Replaces the chapters of a series, which also drops the ones that are gone. */
    @Transaction
    suspend fun replace(seriesId: SeriesId, chapters: List<LocalChapterEntity>) {
        deleteForSeries(seriesId)
        insert(chapters)
    }

    @Query("SELECT * FROM chapter WHERE id = :id LIMIT 1")
    suspend fun get(id: ChapterId): LocalChapterEntity?

    @Query(
        "SELECT updated_at FROM chapter WHERE series_id = :seriesId ORDER BY updated_at DESC LIMIT 1"
    )
    suspend fun getLastUpdatedAtBySeriesId(seriesId: SeriesId): Instant?

    @Query(
        """
        SELECT c.*, COALESCE(r.is_read, 0) as is_read
        FROM chapter c
            LEFT JOIN series_read r ON r.series_id = c.series_id
                AND r.index_num = c.index_num AND r.sub_index = c.sub_index
        WHERE c.series_id = :seriesId
        ORDER BY c.index_num DESC, c.sub_index DESC
        """
    )
    fun getFlowForSeriesOverview(seriesId: SeriesId): Flow<List<LocalChapterForOverview>>

    @Query(
        """
        SELECT c.*, COALESCE(r.is_read, 0) as is_read
        FROM chapter c
            LEFT JOIN series_read r ON r.series_id = c.series_id
                AND r.index_num = c.index_num AND r.sub_index = c.sub_index
        WHERE c.id = :id
        LIMIT 1
        """
    )
    fun getFlowForChapterOverview(id: ChapterId): Flow<LocalChapterForOverview?>

    @Query(
        """
        SELECT c1.series_id, c1.index_num, c1.sub_index
        FROM chapter c1 JOIN chapter c2 ON c1.series_id = c2.series_id
        WHERE c2.id = :id
            AND (
                c1.index_num < c2.index_num
                OR (c1.index_num = c2.index_num AND c1.sub_index < c2.sub_index)
            )
        ORDER BY c1.index_num DESC, c1.sub_index DESC
        """
    )
    suspend fun getPreviousChapterKeys(id: ChapterId): List<ChapterKey>

    @Query(
        """
        SELECT c1.id FROM chapter c1 JOIN chapter c2 ON c1.series_id = c2.series_id
        WHERE c2.id = :id
            AND (
                c1.index_num < c2.index_num
                OR (c1.index_num = c2.index_num AND c1.sub_index < c2.sub_index)
            )
        ORDER BY c1.index_num DESC, c1.sub_index DESC
        LIMIT 1
        """
    )
    suspend fun getPrevChapterId(id: ChapterId): ChapterId?

    @Query(
        """
        SELECT c1.id FROM chapter c1 JOIN chapter c2 ON c1.series_id = c2.series_id
        WHERE c2.id = :id
            AND (
                c1.index_num > c2.index_num
                OR (c1.index_num = c2.index_num AND c1.sub_index > c2.sub_index)
            )
        ORDER BY c1.index_num ASC, c1.sub_index ASC
        LIMIT 1
        """
    )
    suspend fun getNextChapterId(id: ChapterId): ChapterId?
}
