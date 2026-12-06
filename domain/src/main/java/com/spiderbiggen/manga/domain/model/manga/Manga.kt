package com.spiderbiggen.manga.domain.model.manga

import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Instant
import kotlinx.collections.immutable.ImmutableList

data class Manga(
    /** The sources the series can be read from. */
    val sources: ImmutableList<String>,
    val id: SeriesId,
    val title: String,
    val coverImage: String,
    val dominantColor: Int?,
    val description: String?,
    val status: String,
    val updatedAt: Instant,
)
