package com.spiderbiggen.manga.data.source.local.room.converter

import androidx.room3.ColumnTypeConverter
import com.spiderbiggen.manga.data.source.local.room.model.chapter.LocalChapterSource
import kotlinx.serialization.json.Json

class StringListConverter {
    @ColumnTypeConverter fun fromString(value: String): List<String> = Json.decodeFromString(value)

    @ColumnTypeConverter fun toString(value: List<String>): String = Json.encodeToString(value)
}

class ChapterSourceListConverter {
    @ColumnTypeConverter
    fun fromString(value: String): List<LocalChapterSource> = Json.decodeFromString(value)

    @ColumnTypeConverter
    fun toString(value: List<LocalChapterSource>): String = Json.encodeToString(value)
}
