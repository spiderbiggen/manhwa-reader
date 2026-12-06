package com.spiderbiggen.manga.data.source.local.room.model.legacy

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.spiderbiggen.manga.data.source.remote.model.LegacyMangaId
import com.spiderbiggen.manga.domain.model.id.ChapterId
import kotlin.time.Instant

/**
 * A read from before series, kept until the server has told which chapter number it is. The manga
 * and number are only known when the chapter was stored on this device, and place the reads of
 * chapters that the server has deleted since.
 */
@Entity(tableName = "legacy_read")
data class LegacyReadEntity(
    @PrimaryKey @ColumnInfo("chapter_id") val chapterId: ChapterId,
    @ColumnInfo("manga_id") val mangaId: LegacyMangaId?,
    @ColumnInfo("index_num") val index: Int?,
    @ColumnInfo("sub_index") val subIndex: Int?,
    @ColumnInfo("is_read") val isRead: Boolean,
    @ColumnInfo("updated_at") val updatedAt: Instant,
)
