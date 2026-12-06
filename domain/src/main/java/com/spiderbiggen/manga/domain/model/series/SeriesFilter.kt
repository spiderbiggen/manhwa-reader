package com.spiderbiggen.manga.domain.model.series

/** What the series list can be narrowed down to. */
enum class SeriesFilter {
    Unread {
        override fun matches(series: SeriesForOverview) = !series.isRead
    },
    Favorites {
        override fun matches(series: SeriesForOverview) = series.isFavorite
    };

    abstract fun matches(series: SeriesForOverview): Boolean
}
