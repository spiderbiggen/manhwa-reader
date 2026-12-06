package com.spiderbiggen.manga.data.source.local.room.model.series

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Instant
import kotlinx.datetime.LocalDate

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
    @ColumnInfo(defaultValue = "'[]'") val genres: List<String> = emptyList(),
    @ColumnInfo(defaultValue = "NULL") val rating: Float? = null,
    @ColumnInfo(defaultValue = "'[]'") val recommendations: List<String> = emptyList(),
    @ColumnInfo("latest_chapter_index", defaultValue = "NULL") val latestChapterIndex: Int? = null,
    @ColumnInfo("latest_chapter_sub_index", defaultValue = "NULL")
    val latestChapterSubIndex: Int? = null,
    @ColumnInfo("first_release_date", defaultValue = "NULL")
    val firstReleaseDate: LocalDate? = null,
    @ColumnInfo("latest_release_date", defaultValue = "NULL")
    val latestReleaseDate: LocalDate? = null,
    @ColumnInfo("hiatus_from", defaultValue = "NULL") val hiatusFrom: LocalDate? = null,
    @ColumnInfo("returned_at", defaultValue = "NULL") val returnedAt: LocalDate? = null,
)
