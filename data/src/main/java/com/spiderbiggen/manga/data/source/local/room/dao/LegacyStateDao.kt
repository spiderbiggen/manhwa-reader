package com.spiderbiggen.manga.data.source.local.room.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import com.spiderbiggen.manga.data.source.local.room.migration.LegacyResolution
import com.spiderbiggen.manga.data.source.local.room.migration.supersedes
import com.spiderbiggen.manga.data.source.local.room.model.legacy.LegacyFavoriteEntity
import com.spiderbiggen.manga.data.source.local.room.model.legacy.LegacyReadEntity
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesFavoriteEntity
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesReadEntity
import com.spiderbiggen.manga.data.source.remote.model.LegacyMangaId
import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.domain.model.id.SeriesId

@Dao
interface LegacyStateDao {
    @Query("SELECT * FROM legacy_favorite") suspend fun getFavorites(): List<LegacyFavoriteEntity>

    @Query("SELECT * FROM legacy_read") suspend fun getReads(): List<LegacyReadEntity>

    @Query("DELETE FROM legacy_favorite WHERE manga_id = :mangaId")
    suspend fun deleteFavorite(mangaId: LegacyMangaId)

    @Query("DELETE FROM legacy_read WHERE chapter_id = :chapterId")
    suspend fun deleteRead(chapterId: ChapterId)

    @Query("SELECT * FROM series_favorite WHERE series_id = :seriesId")
    suspend fun findSeriesFavorite(seriesId: SeriesId): SeriesFavoriteEntity?

    @Query(
        "SELECT * FROM series_read WHERE series_id = :seriesId AND index_num = :index AND sub_index = :subIndex"
    )
    suspend fun findSeriesRead(seriesId: SeriesId, index: Int, subIndex: Int): SeriesReadEntity?

    @Upsert suspend fun insertSeriesFavorite(favorite: SeriesFavoriteEntity)

    @Upsert suspend fun insertSeriesRead(read: SeriesReadEntity)

    /**
     * Moves legacy state to its series. State the series already has stays unless the legacy state
     * supersedes it. Legacy rows that could not be placed are kept for a later attempt.
     */
    @Transaction
    suspend fun apply(resolution: LegacyResolution) {
        resolution.favorites.forEach { favorite ->
            val current = findSeriesFavorite(favorite.seriesId)
            if (current == null || favorite.supersedes(current)) insertSeriesFavorite(favorite)
        }
        resolution.reads.forEach { read ->
            val current = findSeriesRead(read.key.seriesId, read.key.index, read.key.subIndex)
            if (current == null || read.supersedes(current)) insertSeriesRead(read)
        }
        resolution.resolvedMangas.forEach { deleteFavorite(it) }
        resolution.resolvedChapters.forEach { deleteRead(it) }
    }
}
