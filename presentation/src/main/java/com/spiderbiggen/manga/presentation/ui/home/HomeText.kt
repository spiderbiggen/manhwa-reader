package com.spiderbiggen.manga.presentation.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.spiderbiggen.manga.presentation.R
import com.spiderbiggen.manga.presentation.ui.home.model.HomeBadge
import com.spiderbiggen.manga.presentation.ui.home.model.PickReason
import kotlinx.collections.immutable.ImmutableList

@Composable internal fun ratingText(rating: Double) = stringResource(R.string.home_rating, rating)

internal fun chapterText(chapter: Double) =
    if (chapter % 1.0 == 0.0) chapter.toInt().toString() else chapter.toString()

@Composable
internal fun badgeText(badge: HomeBadge) =
    stringResource(
        when (badge) {
            HomeBadge.NewChapter -> R.string.home_badge_new_chapter
            HomeBadge.Returned -> R.string.home_badge_returned
            HomeBadge.New -> R.string.home_badge_new
        }
    )

@Composable
internal fun heroReason(reason: PickReason): String? =
    when (reason) {
        is PickReason.SimilarTo ->
            stringResource(R.string.home_hero_reason_similar, reason.sourceTitle)
        is PickReason.TopRated -> null
    }

/** The colored line below a pick: the shared genres, or its rating when there are none. */
@Composable
internal fun pickReason(
    reason: PickReason,
    genres: ImmutableList<String>,
): String =
    when (reason) {
        is PickReason.SimilarTo ->
            reason.genres.take(2).joinToString(" · ").ifEmpty {
                stringResource(R.string.home_reason_more_like, reason.sourceTitle)
            }
        is PickReason.TopRated -> (genres.take(1) + ratingText(reason.rating)).joinToString(" · ")
    }
