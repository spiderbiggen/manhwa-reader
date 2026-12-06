package com.spiderbiggen.manga.data.source.local.room.model.series

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Instant

/**
 * The change of a series for which all its chapters were fetched. The newest change may belong to
 * an alternative source, which the stored chapters don't show by themselves.
 */
@Entity(tableName = "series_chapter_sync")
data class SeriesChapterSyncEntity(
    @PrimaryKey @ColumnInfo("series_id") val seriesId: SeriesId,
    @ColumnInfo("last_chapter_updated_at") val lastChapterUpdatedAt: Instant,
)
