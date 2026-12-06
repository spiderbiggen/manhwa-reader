package com.spiderbiggen.manga.presentation.ui.library

import com.spiderbiggen.manga.domain.model.series.SeriesForOverview
import com.spiderbiggen.manga.presentation.ui.library.model.SeriesViewData
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class MapLibraryViewData {
    operator fun invoke(state: SeriesForOverview, timeZone: TimeZone) =
        SeriesViewData(
            id = state.series.id,
            source = state.series.sources.joinToString(),
            title = state.series.title,
            status = state.series.status,
            coverImage = state.series.coverImage,
            updatedAt = state.series.updatedAt.toLocalDateTime(timeZone).date.toString(),
            isFavorite = state.isFavorite,
            isRead = state.isRead,
            readChapterCount = state.readChapterCount,
            totalChapterCount = state.totalChapterCount,
            dominantColor = state.series.dominantColor,
        )
}
