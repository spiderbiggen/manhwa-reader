package com.spiderbiggen.manga.data.source.remote.model

import com.spiderbiggen.manga.domain.model.id.ChapterId
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One chapter number of a series. The chapter that is opened by default is described by the top
 * level fields, the same number in other sources by [alternatives].
 */
@Serializable
data class SeriesChapterEntity(
    val id: ChapterId,
    val source: String,
    @SerialName("base_url") val baseUrl: String,
    val images: UInt,
    val index: UInt,
    @SerialName("sub_index") val subIndex: UInt? = null,
    val title: String? = null,
    val date: LocalDate? = null,
    @Contextual @SerialName("updated_at") val updatedAt: Instant,
    val alternatives: List<ChapterSourceEntity> = emptyList(),
)

@Serializable
data class ChapterSourceEntity(
    val id: ChapterId,
    val source: String,
    @SerialName("base_url") val baseUrl: String,
    val images: UInt,
)
