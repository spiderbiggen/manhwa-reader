package com.spiderbiggen.manga.presentation.ui.series.list

import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.series.SeriesFilter

sealed interface SeriesListAction {
    data object Refresh : SeriesListAction

    data class SetFilter(val filter: SeriesFilter, val enabled: Boolean) : SeriesListAction

    data object ClearFilters : SeriesListAction

    data class FavoriteClicked(val id: SeriesId) : SeriesListAction
}
