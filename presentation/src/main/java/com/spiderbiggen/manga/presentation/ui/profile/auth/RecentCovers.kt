package com.spiderbiggen.manga.presentation.ui.profile.auth

import com.spiderbiggen.manga.domain.model.series.SeriesForOverview
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

private const val MAX_COVERS = 30

/** The covers of the most recently updated series, newest first. */
internal fun recentCovers(series: List<SeriesForOverview>): ImmutableList<String> =
    series
        .asSequence()
        .map { it.series }
        .filter { it.coverImage.isNotBlank() }
        .sortedByDescending { it.updatedAt }
        .take(MAX_COVERS)
        .map { it.coverImage }
        .toImmutableList()
