package com.spiderbiggen.manga.data.source.local.room.model.series

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Instant

@Entity(
    tableName = "series",
    indices = [Index("updated_at")],
)
data class LocalSeriesEntity(
    @PrimaryKey val id: SeriesId,
    val title: String,
    val cover: String,
    @ColumnInfo("dominant_color", defaultValue = "NULL") val dominantColor: Int?,
    val description: String,
    val status: String,
    val sources: List<String>,
    @ColumnInfo("updated_at") val updatedAt: Instant,
    @ColumnInfo("last_chapter_updated_at", defaultValue = "NULL")
    val lastChapterUpdatedAt: Instant? = null,
)
