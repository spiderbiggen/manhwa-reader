package com.spiderbiggen.manga.data.source.local.room.model.state

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Clock
import kotlin.time.Instant

@Entity(tableName = "series_favorite")
data class SeriesFavoriteEntity(
    @PrimaryKey @ColumnInfo("series_id") val seriesId: SeriesId,
    @ColumnInfo("is_favorite") val isFavorite: Boolean,
    @ColumnInfo("updated_at") val updatedAt: Instant = Clock.System.now(),
    /** Whether the server has yet to receive this value. */
    @ColumnInfo("needs_sync") val needsSync: Boolean = true,
)
