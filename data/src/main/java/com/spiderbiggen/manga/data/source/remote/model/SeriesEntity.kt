package com.spiderbiggen.manga.data.source.remote.model

import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Instant
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SeriesEntity(
    val id: SeriesId,
    val title: String,
    val description: String,
    val cover: String,
    @SerialName("dominant_color") val dominantColor: Int? = null,
    val status: String,
    /** The sources that have a published entry of the series. */
    val sources: List<String>,
    @Contextual @SerialName("updated_at") val updatedAt: Instant,
    @Contextual @SerialName("last_chapter_updated_at") val lastChapterUpdatedAt: Instant? = null,
)
