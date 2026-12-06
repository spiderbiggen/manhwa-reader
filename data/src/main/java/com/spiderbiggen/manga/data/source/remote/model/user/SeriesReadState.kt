package com.spiderbiggen.manga.data.source.remote.model.user

import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Whether a chapter number of a series is read, which counts for every source of the series. */
@Serializable
data class SeriesReadState(
    @SerialName("series_id") val seriesId: SeriesId,
    val index: UInt,
    @SerialName("sub_index") val subIndex: UInt? = null,
    @SerialName("is_read") val isRead: Boolean,
    @SerialName("updated_at") val updatedAt: Instant,
)
