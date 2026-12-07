package com.spiderbiggen.manga.presentation.ui.home

import androidx.lifecycle.ViewModel
import com.spiderbiggen.manga.domain.usecase.home.GetHomeShelves
import com.spiderbiggen.manga.presentation.extensions.defaultScope
import com.spiderbiggen.manga.presentation.ui.home.model.HomeViewData
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(getHomeShelves: GetHomeShelves, mapHomeViewData: MapHomeViewData) :
    ViewModel() {

    val state: StateFlow<HomeViewData> =
        getHomeShelves()
            .map(mapHomeViewData::invoke)
            .stateIn(
                defaultScope,
                started = SharingStarted.WhileSubscribed(500),
                initialValue = HomeViewData(),
            )
}
