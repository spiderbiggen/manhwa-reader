package com.spiderbiggen.manga.presentation.ui.library

import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.series.SeriesFilter

sealed interface LibraryAction {
    data object Refresh : LibraryAction

    data class SetFilter(val filter: SeriesFilter, val enabled: Boolean) : LibraryAction

    data object ClearFilters : LibraryAction

    data class FavoriteClicked(val id: SeriesId) : LibraryAction
}
