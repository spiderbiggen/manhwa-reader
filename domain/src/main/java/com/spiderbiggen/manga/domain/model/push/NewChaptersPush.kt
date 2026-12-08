package com.spiderbiggen.manga.domain.model.push

import com.spiderbiggen.manga.domain.model.id.SeriesId

/** What the server pushes when favorite series got new chapters. */
data class NewChaptersPush(
    /** How many favorite series have new chapters, which can be more than [seriesIds] lists. */
    val seriesCount: Int,
    /** The title of the most recently updated series. */
    val title: String,
    /** The updated series, most recent first. */
    val seriesIds: List<SeriesId>,
)
