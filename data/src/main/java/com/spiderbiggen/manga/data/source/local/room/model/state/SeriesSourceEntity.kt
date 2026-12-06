package com.spiderbiggen.manga.data.source.local.room.model.state

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Clock
import kotlin.time.Instant

/** The source a user prefers for a series. */
@Entity(tableName = "series_source")
data class SeriesSourceEntity(
    @PrimaryKey @ColumnInfo("series_id") val seriesId: SeriesId,
    val source: String?,
    @ColumnInfo("updated_at") val updatedAt: Instant = Clock.System.now(),
    /** Whether the server has yet to receive this value. */
    @ColumnInfo("needs_sync") val needsSync: Boolean = true,
)
