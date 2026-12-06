package com.spiderbiggen.manga.data.source.local.room.model.legacy

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.spiderbiggen.manga.data.source.remote.model.LegacyMangaId
import kotlin.time.Instant

/** A favorite from before series, kept until the server has told which series its manga is. */
@Entity(tableName = "legacy_favorite")
data class LegacyFavoriteEntity(
    @PrimaryKey @ColumnInfo("manga_id") val mangaId: LegacyMangaId,
    @ColumnInfo("is_favorite") val isFavorite: Boolean,
    @ColumnInfo("updated_at") val updatedAt: Instant,
)
