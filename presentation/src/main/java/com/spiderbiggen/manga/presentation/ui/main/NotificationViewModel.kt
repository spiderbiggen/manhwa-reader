package com.spiderbiggen.manga.presentation.ui.main

import androidx.lifecycle.ViewModel
import com.spiderbiggen.manga.domain.model.series.SeriesFilter
import com.spiderbiggen.manga.domain.usecase.push.PushNotificationSettings
import com.spiderbiggen.manga.domain.usecase.push.SchedulePushRegistration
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
    private val settings: PushNotificationSettings,
    private val schedulePushRegistration: SchedulePushRegistration,
    private val filterSettings: SeriesFilterSettings,
) : ViewModel() {

    /**
     * Whether the user can get notifications and wants them, which is when to ask for the
     * permission. `null` until that is known.
     */
    val isPermissionWanted: StateFlow<Boolean?> =
        combine(getUser(), settings.enabled) { user, enabled -> user != null && enabled }
            .stateIn(defaultScope, SharingStarted.WhileSubscribed(500), initialValue = null)

    val wasPermissionRefused: StateFlow<Boolean> =
        settings.permissionRefused.stateIn(
            defaultScope,
            SharingStarted.WhileSubscribed(500),
            initialValue = false,
        )

    /** Registering has to wait for the permission, so it is done again once that is there. */
    fun onPermissionGranted() = schedulePushRegistration()

    fun onPermissionDeclined() = suspended {
        // Shown as turned off on the profile, where it can be turned back on.
        val _ = settings.setEnabled(false)
    }

    /** Android's request ended without the permission. */
    fun onPermissionRefused() = suspended {
        val _ = settings.setPermissionRefused()
        val _ = settings.setEnabled(false)
    }

    fun showFavorites() = suspended {
        // Without the filter the library still shows the favorites, among the others.
        val _ = filterSettings.set(SeriesFilter.Favorites, enabled = true)
    }
}
