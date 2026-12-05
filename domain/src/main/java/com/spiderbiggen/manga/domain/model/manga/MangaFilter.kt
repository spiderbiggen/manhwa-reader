package com.spiderbiggen.manga.domain.model.manga

/** What the manga list can be narrowed down to. */
enum class MangaFilter {
    Unread {
        override fun matches(manga: MangaForOverview) = !manga.isRead
    },
    Favorites {
        override fun matches(manga: MangaForOverview) = manga.isFavorite
    };

    abstract fun matches(manga: MangaForOverview): Boolean
}
