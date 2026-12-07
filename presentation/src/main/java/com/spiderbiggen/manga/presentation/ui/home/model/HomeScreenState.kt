package com.spiderbiggen.manga.presentation.ui.home.model

/** What the home screen is showing. */
sealed interface HomeScreenState {
    /** Nothing is stored yet and the first synchronization is still bringing it in. */
    data object Loading : HomeScreenState

    /** The synchronization is done, and there is nothing to show. */
    data object Empty : HomeScreenState

    /** Nothing is stored and the synchronization failed. */
    data class Error(val message: String) : HomeScreenState

    data class Content(val shelves: HomeViewData) : HomeScreenState
}
