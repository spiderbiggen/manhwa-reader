package com.spiderbiggen.manga.presentation.ui.home.model

import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/** What the home screen shows. A shelf that is empty is not shown. */
data class HomeViewData(
    val hero: PickViewData? = null,
    val topPicks: ImmutableList<PickViewData> = persistentListOf(),
    val continueReading: ImmutableList<ContinueViewData> = persistentListOf(),
    val becauseYouRead: BecauseYouReadViewData? = null,
    val topRatedByGenre: ImmutableList<GenreShelfViewData> = persistentListOf(),
    val backFromHiatus: ImmutableList<HiatusViewData> = persistentListOf(),
) {
    val isEmpty: Boolean
        get() =
            hero == null &&
                topPicks.isEmpty() &&
                continueReading.isEmpty() &&
                becauseYouRead == null &&
                topRatedByGenre.isEmpty() &&
                backFromHiatus.isEmpty()
}

data class PickViewData(
    val id: SeriesId,
    val title: String,
    val coverImage: String,
    val genres: ImmutableList<String>,
    val rating: Double?,
    val badge: HomeBadge?,
    val reason: PickReason,
)

enum class HomeBadge {
    NewChapter,
    Returned,
    New,
}

sealed interface PickReason {
    /** Shares [genres] with [sourceTitle], which has been read. */
    data class SimilarTo(val sourceTitle: String, val genres: ImmutableList<String>) : PickReason

    data class TopRated(val rating: Double) : PickReason
}

data class ContinueViewData(
    val id: SeriesId,
    val title: String,
    val coverImage: String,
    /** How much of the series has been read from 0 to 1. */
    val progress: Float,
    val chapter: Int?,
)

data class ShelfSeriesViewData(
    val id: SeriesId,
    val title: String,
    val coverImage: String,
    val rating: Double?,
)

data class BecauseYouReadViewData(
    val sourceTitle: String,
    val series: ImmutableList<ShelfSeriesViewData>,
)

data class GenreShelfViewData(val genre: String, val series: ImmutableList<ShelfSeriesViewData>)

data class HiatusViewData(
    val id: SeriesId,
    val title: String,
    val coverImage: String,
    val genres: ImmutableList<String>,
    val rating: Double?,
    val latestChapter: Double?,
)
