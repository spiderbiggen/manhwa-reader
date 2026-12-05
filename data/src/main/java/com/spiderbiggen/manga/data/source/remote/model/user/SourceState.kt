package com.spiderbiggen.manga.data.source.remote.model.user

import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SourceState(
    /** The preferred source of a series, or `null` for no preference. */
    val source: String? = null,
    @SerialName("updated_at") val updatedAt: Instant,
)
