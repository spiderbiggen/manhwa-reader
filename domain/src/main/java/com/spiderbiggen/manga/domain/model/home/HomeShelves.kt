package com.spiderbiggen.manga.domain.model.home

import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/** The content of the home screen. Empty shelves are left out by the UI. */
data class HomeShelves(
    val hero: Pick?,
    val topPicks: ImmutableList<Pick>,
    val continueReading: ImmutableList<HomeCandidate>,
    /** Series recommended because of [becauseYouRead], or empty when there is nothing to show. */
    val becauseYouRead: BecauseYouRead?,
    val topRatedByGenre: ImmutableList<GenreShelf>,
    val backFromHiatus: ImmutableList<HomeCandidate>,
) {
    data class Pick(val candidate: HomeCandidate, val badge: Badge?, val reason: Reason)

    data class BecauseYouRead(val source: HomeCandidate, val series: ImmutableList<HomeCandidate>)

    data class GenreShelf(val genre: String, val series: ImmutableList<HomeCandidate>)

    enum class Badge {
        NewChapter,
        Returned,
        New,
    }

    sealed interface Reason {
        /** The pick shares [genres] with series the reader has read, most notably [source]. */
        data class SimilarTo(val source: HomeCandidate, val genres: ImmutableList<String>) : Reason

        /** The pick has no overlap with the reader's history but is rated highly. */
        data class TopRated(val rating: Double) : Reason
    }

    companion object {
        val Empty =
            HomeShelves(
                hero = null,
                topPicks = persistentListOf(),
                continueReading = persistentListOf(),
                becauseYouRead = null,
                topRatedByGenre = persistentListOf(),
                backFromHiatus = persistentListOf(),
            )
    }
}
