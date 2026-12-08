package com.spiderbiggen.manga.presentation.ui.main

import androidx.lifecycle.ViewModel
import com.spiderbiggen.manga.domain.model.series.SeriesFilter
import com.spiderbiggen.manga.domain.usecase.push.PushNotificationSettings
import com.spiderbiggen.manga.domain.usecase.series.SeriesFilterSettings
import com.spiderbiggen.manga.domain.usecase.user.GetUser
import com.spiderbiggen.manga.presentation.extensions.defaultScope
import com.spiderbiggen.manga.presentation.extensions.suspended
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class NotificationViewModel(
    getUser: GetUser,
    settings: PushNotificationSettings,
    private val filterSettings: SeriesFilterSettings,
) : ViewModel() {

    /**
     * Whether the user can get notifications and wants them, which is when to ask for the
     * permission. `null` until that is known.
     */
    val isPermissionWanted: StateFlow<Boolean?> =
        combine(getUser(), settings.enabled) { user, enabled -> user != null && enabled }
            .stateIn(defaultScope, SharingStarted.WhileSubscribed(500), initialValue = null)

    fun showFavorites() = suspended {
        // Without the filter the library still shows the favorites, among the others.
        val _ = filterSettings.set(SeriesFilter.Favorites, enabled = true)
    }
}
