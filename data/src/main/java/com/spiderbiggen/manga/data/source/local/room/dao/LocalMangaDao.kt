package com.spiderbiggen.manga.data.source.local.room.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.spiderbiggen.manga.data.source.local.room.model.manga.LocalMangaEntity
import com.spiderbiggen.manga.data.source.local.room.model.manga.LocalMangaForOverviewEntity
import com.spiderbiggen.manga.data.source.local.room.model.manga.LocalMangaWithFavoriteStatus
import com.spiderbiggen.manga.domain.model.id.MangaId
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow

@Dao
interface LocalMangaDao {
    @Upsert suspend fun insert(chapter: List<LocalMangaEntity>)

    @Query(
        """
        SELECT m.*, COALESCE(f.is_favorite, 0) as is_favorite
        FROM manga m
            LEFT JOIN manga_favorite_status f on f.id = m.id
        WHERE m.id = :id
        """
    )
    fun getWithFavorite(id: MangaId): Flow<LocalMangaWithFavoriteStatus?>

    @Query(
        """
        SELECT m.*, COALESCE(f.is_favorite, 0) as is_favorite,
            COALESCE(r.is_read, 0) as is_read, c.id as chapter_id,
            COALESCE(r.read_chapter_count, 0) as read_chapter_count,
            COALESCE(r.total_chapter_count, 0) as total_chapter_count
        FROM manga m 
            LEFT JOIN manga_favorite_status f on f.id = m.id
            LEFT JOIN chapter c on c.id = (
                SELECT latest.id
                    FROM chapter latest
                    WHERE latest.manga_id = m.id AND latest.updated_at = m.last_chapter_updated_at
                    ORDER BY latest.index_num DESC, COALESCE(latest.sub_index, 0) DESC
                    LIMIT 1
            )
            LEFT JOIN (
                SELECT c.manga_id,
                    MIN(COALESCE(r.is_read, 0)) as is_read,
                    CAST(SUM(CASE WHEN COALESCE(r.is_read, 0) = 1 THEN 1 ELSE 0 END) AS INTEGER) as read_chapter_count,
                    CAST(COUNT(c.id) AS INTEGER) as total_chapter_count
                    FROM chapter c
                    LEFT JOIN chapter_read_status r ON c.id = r.id
                GROUP BY c.manga_id
            ) r ON r.manga_id = m.id
        WHERE m.status <> 'Dropped'
        ORDER BY COALESCE(m.last_chapter_updated_at, m.updated_at) DESC
        """
    )
    fun getAllNotDropped(): Flow<List<LocalMangaForOverviewEntity>>

    @Query(
        """
        SELECT m.id
        FROM manga m
        WHERE m.last_chapter_updated_at IS NOT NULL
            AND NOT EXISTS (
                SELECT 1 FROM chapter c
                WHERE c.manga_id = m.id AND c.updated_at >= m.last_chapter_updated_at
            )
        """
    )
    suspend fun getForUpdate(): List<MangaId>

    @Query("SELECT updated_at FROM manga ORDER BY updated_at DESC LIMIT 1")
    suspend fun getLastUpdatedAt(): Instant?
}
