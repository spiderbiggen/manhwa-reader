package com.spiderbiggen.manga.domain.model.push

import com.spiderbiggen.manga.domain.model.id.SeriesId

/** Where tapping a notification leads. */
sealed interface PushDestination {
    data class Series(val id: SeriesId) : PushDestination

    data object Favorites : PushDestination
}

/** The chapter list of the only updated series, or else the favorites. */
val NewChaptersPush.destination: PushDestination
    get() =
        seriesIds.firstOrNull()?.takeIf { seriesCount == 1 }?.let { PushDestination.Series(it) }
            ?: PushDestination.Favorites
