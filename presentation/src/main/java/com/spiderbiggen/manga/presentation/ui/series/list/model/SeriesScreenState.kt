package com.spiderbiggen.manga.presentation.ui.series.list.model

import androidx.compose.runtime.Immutable
import com.spiderbiggen.manga.domain.model.series.SeriesFilter
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentSetOf

@Immutable
data class SeriesScreenData(
    val activeFilters: ImmutableSet<SeriesFilter> = persistentSetOf(),
    val state: SeriesScreenState = SeriesScreenState.Loading,
)

@Immutable
sealed interface SeriesScreenState {
    @Immutable data object Loading : SeriesScreenState

    @Immutable data class Ready(val series: ImmutableList<SeriesViewData>) : SeriesScreenState

    @Immutable data class Error(val message: String) : SeriesScreenState
}
