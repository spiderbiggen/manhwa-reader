package com.spiderbiggen.manga.presentation.ui.home

import com.spiderbiggen.manga.domain.model.home.HomeCandidate
import com.spiderbiggen.manga.domain.model.home.HomeShelves
import com.spiderbiggen.manga.presentation.ui.home.model.BecauseYouReadViewData
import com.spiderbiggen.manga.presentation.ui.home.model.ContinueViewData
import com.spiderbiggen.manga.presentation.ui.home.model.GenreShelfViewData
import com.spiderbiggen.manga.presentation.ui.home.model.HiatusViewData
import com.spiderbiggen.manga.presentation.ui.home.model.HomeBadge
import com.spiderbiggen.manga.presentation.ui.home.model.HomeViewData
import com.spiderbiggen.manga.presentation.ui.home.model.PickReason
import com.spiderbiggen.manga.presentation.ui.home.model.PickViewData
import com.spiderbiggen.manga.presentation.ui.home.model.ShelfSeriesViewData
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

class MapHomeViewData {
    operator fun invoke(shelves: HomeShelves): HomeViewData =
        HomeViewData(
            hero = shelves.hero?.let(::pick),
            topPicks = shelves.topPicks.map(::pick).toImmutableList(),
            continueReading = shelves.continueReading.map(::continueReading).toImmutableList(),
            becauseYouRead =
                shelves.becauseYouRead?.let {
                    BecauseYouReadViewData(it.source.series.title, it.series.toShelf())
                },
            topRatedByGenre =
                shelves.topRatedByGenre
                    .map { GenreShelfViewData(it.genre, it.series.toShelf()) }
                    .toImmutableList(),
            backFromHiatus = shelves.backFromHiatus.map(::hiatus).toImmutableList(),
        )

    private fun pick(pick: HomeShelves.Pick) =
        PickViewData(
            id = pick.candidate.series.id,
            title = pick.candidate.series.title,
            coverImage = pick.candidate.series.coverImage,
            genres = pick.candidate.genres,
            rating = pick.candidate.rating,
            badge =
                when (pick.badge) {
                    HomeShelves.Badge.NewChapter -> HomeBadge.NewChapter
                    HomeShelves.Badge.Returned -> HomeBadge.Returned
                    HomeShelves.Badge.New -> HomeBadge.New
                    null -> null
                },
            reason =
                when (val reason = pick.reason) {
                    is HomeShelves.Reason.SimilarTo ->
                        PickReason.SimilarTo(reason.source.series.title, reason.genres)
                    is HomeShelves.Reason.TopRated -> PickReason.TopRated(reason.rating)
                },
        )

    private fun continueReading(candidate: HomeCandidate) =
        ContinueViewData(
            id = candidate.series.id,
            title = candidate.series.title,
            coverImage = candidate.series.coverImage,
            progress =
                if (candidate.totalChapterCount == 0) {
                    0f
                } else {
                    candidate.readChapterCount.toFloat() / candidate.totalChapterCount
                },
            chapter = candidate.lastReadChapter,
        )

    private fun hiatus(candidate: HomeCandidate) =
        HiatusViewData(
            id = candidate.series.id,
            title = candidate.series.title,
            coverImage = candidate.series.coverImage,
            genres = candidate.genres,
            rating = candidate.rating,
            latestChapter = candidate.latestChapter,
        )

    private fun List<HomeCandidate>.toShelf(): ImmutableList<ShelfSeriesViewData> = map {
        ShelfSeriesViewData(
            id = it.series.id,
            title = it.series.title,
            coverImage = it.series.coverImage,
            rating = it.rating,
        )
    }
        .toImmutableList()
}
