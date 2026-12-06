package com.spiderbiggen.manga.data.source.local.room.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.spiderbiggen.manga.data.source.local.room.model.series.LocalSeriesEntity
import com.spiderbiggen.manga.data.source.local.room.model.series.LocalSeriesForOverviewEntity
import com.spiderbiggen.manga.data.source.local.room.model.series.LocalSeriesWithFavoriteStatus
import com.spiderbiggen.manga.data.source.local.room.model.series.SeriesChapterSyncEntity
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow

@Dao
interface LocalSeriesDao {
    @Upsert suspend fun insert(series: List<LocalSeriesEntity>)

    @Query(
        """
        SELECT s.*, COALESCE(f.is_favorite, 0) as is_favorite
        FROM series s
            LEFT JOIN series_favorite f on f.series_id = s.id
        WHERE s.id = :id
        """
    )
    fun getWithFavorite(id: SeriesId): Flow<LocalSeriesWithFavoriteStatus?>

    @Query(
        """
        SELECT s.*, COALESCE(f.is_favorite, 0) as is_favorite,
            COALESCE(r.is_read, 0) as is_read,
            (
                SELECT latest.id
                    FROM chapter latest
                    WHERE latest.series_id = s.id
                    ORDER BY latest.index_num DESC, latest.sub_index DESC
                    LIMIT 1
            ) as chapter_id,
            COALESCE(r.read_chapter_count, 0) as read_chapter_count,
            COALESCE(r.total_chapter_count, 0) as total_chapter_count,
            r.last_read_at as last_read_at,
            r.last_read_chapter as last_read_chapter
        FROM series s
            LEFT JOIN series_favorite f on f.series_id = s.id
            LEFT JOIN (
                SELECT c.series_id,
                    MIN(COALESCE(r.is_read, 0)) as is_read,
                    CAST(SUM(CASE WHEN COALESCE(r.is_read, 0) = 1 THEN 1 ELSE 0 END) AS INTEGER) as read_chapter_count,
                    CAST(COUNT(c.id) AS INTEGER) as total_chapter_count,
                    MAX(CASE WHEN r.is_read = 1 THEN r.updated_at END) as last_read_at,
                    MAX(CASE WHEN r.is_read = 1 THEN c.index_num END) as last_read_chapter
                    FROM chapter c
                    LEFT JOIN series_read r ON r.series_id = c.series_id
                        AND r.index_num = c.index_num AND r.sub_index = c.sub_index
                GROUP BY c.series_id
            ) r ON r.series_id = s.id
        WHERE s.status <> 'Dropped'
        ORDER BY COALESCE(s.last_chapter_updated_at, s.updated_at) DESC
        """
    )
    fun getAllNotDropped(): Flow<List<LocalSeriesForOverviewEntity>>

    /** The series with a change to their chapters that has not been fetched. */
    @Query(
        """
        SELECT s.id
        FROM series s
        WHERE s.last_chapter_updated_at IS NOT NULL
            AND NOT EXISTS (
                SELECT 1 FROM chapter c
                WHERE c.series_id = s.id AND c.updated_at >= s.last_chapter_updated_at
            )
            AND NOT EXISTS (
                SELECT 1 FROM series_chapter_sync y
                WHERE y.series_id = s.id AND y.last_chapter_updated_at = s.last_chapter_updated_at
            )
        """
    )
    suspend fun getForUpdate(): List<SeriesId>

    @Query("SELECT updated_at FROM series ORDER BY updated_at DESC LIMIT 1")
    suspend fun getLastUpdatedAt(): Instant?

    @Query("SELECT last_chapter_updated_at FROM series WHERE id = :id")
    suspend fun getLastChapterUpdatedAt(id: SeriesId): Instant?

    @Upsert suspend fun markChaptersSynced(sync: SeriesChapterSyncEntity)
}
