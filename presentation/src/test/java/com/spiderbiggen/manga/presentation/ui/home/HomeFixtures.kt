package com.spiderbiggen.manga.presentation.ui.home

import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.presentation.ui.home.model.BecauseYouReadViewData
import com.spiderbiggen.manga.presentation.ui.home.model.ContinueViewData
import com.spiderbiggen.manga.presentation.ui.home.model.GenreShelfViewData
import com.spiderbiggen.manga.presentation.ui.home.model.HiatusViewData
import com.spiderbiggen.manga.presentation.ui.home.model.HomeBadge
import com.spiderbiggen.manga.presentation.ui.home.model.HomeViewData
import com.spiderbiggen.manga.presentation.ui.home.model.PickReason
import com.spiderbiggen.manga.presentation.ui.home.model.PickViewData
import com.spiderbiggen.manga.presentation.ui.home.model.ShelfSeriesViewData
import kotlinx.collections.immutable.persistentListOf

internal fun pick(id: String, title: String, badge: HomeBadge? = null) =
    PickViewData(
        id = SeriesId(id),
        title = title,
        coverImage = "https://example.com/$id.jpg",
        genres = persistentListOf("Action", "Fantasy"),
        rating = 8.5,
        badge = badge,
        reason = PickReason.SimilarTo("Solo Leveling", persistentListOf("Action")),
    )

internal fun shelfSeries(id: String, title: String) =
    ShelfSeriesViewData(
        id = SeriesId(id),
        title = title,
        coverImage = "https://example.com/$id.jpg",
        rating = 7.9,
    )

/** Home data with every shelf filled, so each shelf and its header is shown. */
internal fun fullShelves() =
    HomeViewData(
        hero = pick("hero", "Tower of God"),
        topPicks = persistentListOf(pick("pick-1", "Pick One", HomeBadge.New)),
        continueReading =
            persistentListOf(
                ContinueViewData(
                    id = SeriesId("reading"),
                    title = "Reading One",
                    coverImage = "https://example.com/reading.jpg",
                    progress = 0.5f,
                    chapter = 7,
                )
            ),
        becauseYouRead =
            BecauseYouReadViewData(
                sourceTitle = "Solo Leveling",
                series = persistentListOf(shelfSeries("because-1", "Because One")),
            ),
        topRatedByGenre =
            persistentListOf(
                GenreShelfViewData(
                    "Action",
                    persistentListOf(shelfSeries("action-1", "Action One")),
                ),
                GenreShelfViewData(
                    "Romance",
                    persistentListOf(shelfSeries("romance-1", "Romance One")),
                ),
            ),
        backFromHiatus =
            persistentListOf(
                HiatusViewData(
                    id = SeriesId("hiatus"),
                    title = "Hiatus One",
                    coverImage = "https://example.com/hiatus.jpg",
                    genres = persistentListOf("Drama"),
                    rating = 8.1,
                    latestChapter = 12.0,
                )
            ),
    )
