package com.spiderbiggen.manga.presentation.ui.manga.list

import com.spiderbiggen.manga.domain.model.manga.MangaForOverview
import com.spiderbiggen.manga.presentation.ui.manga.list.model.MangaViewData
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class MapMangaListViewData {
    operator fun invoke(state: MangaForOverview, timeZone: TimeZone) =
        MangaViewData(
            id = state.manga.id,
            source = state.manga.sources.joinToString(),
            title = state.manga.title,
            status = state.manga.status,
            coverImage = state.manga.coverImage,
            updatedAt = state.manga.updatedAt.toLocalDateTime(timeZone).date.toString(),
            isFavorite = state.isFavorite,
            isRead = state.isRead,
            readChapterCount = state.readChapterCount,
            totalChapterCount = state.totalChapterCount,
            dominantColor = state.manga.dominantColor,
        )
}
