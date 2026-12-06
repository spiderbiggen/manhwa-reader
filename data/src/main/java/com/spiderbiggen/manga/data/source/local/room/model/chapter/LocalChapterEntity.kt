package com.spiderbiggen.manga.data.source.local.room.model.chapter

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.Index
import com.spiderbiggen.manga.domain.model.id.ChapterId
import kotlin.time.Instant
import kotlinx.datetime.LocalDate

@Entity(
    tableName = "chapter",
    primaryKeys = ["series_id", "index_num", "sub_index"],
    indices = [Index("id")],
)
data class LocalChapterEntity(
    @Embedded val key: ChapterKey,
    /** The chapter of the default source. */
    val id: ChapterId,
    val source: String,
    @ColumnInfo("base_url") val baseUrl: String,
    val images: Int,
    val title: String? = null,
    val date: LocalDate? = null,
    @ColumnInfo("updated_at") val updatedAt: Instant,
    /** The same chapter number in the other sources, best first. */
    val alternatives: List<LocalChapterSource> = emptyList(),
)
