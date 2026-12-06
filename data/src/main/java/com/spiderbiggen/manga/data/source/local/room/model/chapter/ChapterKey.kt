package com.spiderbiggen.manga.data.source.local.room.model.chapter

import androidx.room3.ColumnInfo
import com.spiderbiggen.manga.domain.model.id.SeriesId

/** Stands for a missing sub index, as `NULL` values never conflict in a primary key. */
const val NO_SUB_INDEX = -1

/** A chapter number of a series, which stays the same whatever source it is read from. */
data class ChapterKey(
    @ColumnInfo("series_id") val seriesId: SeriesId,
    @ColumnInfo("index_num") val index: Int,
    @ColumnInfo("sub_index") val subIndex: Int = NO_SUB_INDEX,
)
