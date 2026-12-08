package com.spiderbiggen.manga.data.push

import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.push.NewChaptersPush
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

private const val NEW_CHAPTERS_TYPE = "new_chapters"

/** Reads the data of a push message, or `null` when it is not a usable "new chapters" message. */
fun parseNewChaptersPush(data: Map<String, String>): NewChaptersPush? {
    if (data["type"] != NEW_CHAPTERS_TYPE) return null
    val seriesCount = data["series_count"]?.toIntOrNull()?.takeIf { it > 0 }
    val title = data["title"]?.takeIf { it.isNotBlank() }
    val seriesIds = data["series_ids"]?.let(::parseSeriesIds)
    return if (seriesCount == null || title == null || seriesIds == null) {
        null
    } else {
        NewChaptersPush(seriesCount, title, seriesIds)
    }
}

private fun parseSeriesIds(json: String): List<SeriesId>? =
    try {
        Json.decodeFromString<List<SeriesId>>(json)
    } catch (_: SerializationException) {
        null
    }
