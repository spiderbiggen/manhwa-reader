package com.spiderbiggen.manga.data.source.remote.model

import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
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
    /** MangaUpdates genres, empty for a series that is not linked to MangaUpdates. */
    val genres: List<String> = emptyList(),
    /** The MangaUpdates rating from 0 to 10. */
    val rating: Float? = null,
    /** Ids of series in the catalog that MangaUpdates recommends, strongest first. */
    val recommendations: List<SeriesId> = emptyList(),
    @SerialName("latest_chapter") val latestChapter: ChapterNumberEntity? = null,
    @SerialName("first_release_date") val firstReleaseDate: LocalDate? = null,
    @SerialName("latest_release_date") val latestReleaseDate: LocalDate? = null,
    @SerialName("hiatus_from") val hiatusFrom: LocalDate? = null,
    @SerialName("returned_at") val returnedAt: LocalDate? = null,
)

@Serializable
data class ChapterNumberEntity(
    val index: UInt,
    @SerialName("sub_index") val subIndex: UInt? = null,
)
