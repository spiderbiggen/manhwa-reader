package com.spiderbiggen.manga.data.source.local.room.model.series

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import com.spiderbiggen.manga.domain.model.id.ChapterId
import kotlin.time.Instant

data class LocalSeriesForOverviewEntity(
    @Embedded val series: LocalSeriesEntity,
    @ColumnInfo("is_favorite") val isFavorite: Boolean,
    @ColumnInfo("is_read") val isRead: Boolean,
    @ColumnInfo("chapter_id") val lastChapterId: ChapterId?,
    @ColumnInfo("read_chapter_count") val readChapterCount: Int,
    @ColumnInfo("total_chapter_count") val totalChapterCount: Int,
    @ColumnInfo("last_read_at") val lastReadAt: Instant? = null,
    @ColumnInfo("last_read_chapter") val lastReadChapter: Int? = null,
)
