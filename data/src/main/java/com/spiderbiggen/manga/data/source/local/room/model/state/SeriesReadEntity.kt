package com.spiderbiggen.manga.data.source.local.room.model.state

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import androidx.room3.Entity
import com.spiderbiggen.manga.data.source.local.room.model.chapter.ChapterKey
import kotlin.time.Clock
import kotlin.time.Instant

@Entity(
    tableName = "series_read",
    primaryKeys = ["series_id", "index_num", "sub_index"],
)
data class SeriesReadEntity(
    @Embedded val key: ChapterKey,
    @ColumnInfo("is_read") val isRead: Boolean,
    @ColumnInfo("updated_at") val updatedAt: Instant = Clock.System.now(),
    /** Whether the server has yet to receive this value. */
    @ColumnInfo("needs_sync") val needsSync: Boolean = true,
)
