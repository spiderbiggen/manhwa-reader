package com.spiderbiggen.manga.presentation.ui.profile

import androidx.lifecycle.ViewModel
import com.spiderbiggen.manga.domain.usecase.series.GetOverviewSeries
import com.spiderbiggen.manga.presentation.extensions.defaultScope
import com.spiderbiggen.manga.presentation.ui.profile.auth.recentCovers
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** The covers behind the profile screens. */
class ProfileCoversViewModel(getOverviewSeries: GetOverviewSeries) : ViewModel() {
    val covers: StateFlow<ImmutableList<String>> =
        getOverviewSeries()
            .map { recentCovers(it) }
            .distinctUntilChanged()
            .stateIn(
                scope = defaultScope,
                started = SharingStarted.WhileSubscribed(500),
                initialValue = persistentListOf(),
            )
}
