package com.spiderbiggen.manga.presentation.ui.profile.overview

import android.net.Uri
import androidx.lifecycle.ViewModel
import com.spiderbiggen.manga.design.components.snackbar.SnackbarData
import com.spiderbiggen.manga.domain.usecase.auth.Logout
import com.spiderbiggen.manga.domain.usecase.push.PushNotificationSettings
import com.spiderbiggen.manga.domain.usecase.user.GetLastSynchronizationTime
import com.spiderbiggen.manga.domain.usecase.user.GetUser
import com.spiderbiggen.manga.domain.usecase.user.SynchronizeWithRemote
import com.spiderbiggen.manga.domain.usecase.user.profile.UpdateAvatar
import com.spiderbiggen.manga.presentation.extensions.defaultScope
import com.spiderbiggen.manga.presentation.extensions.suspended
import com.spiderbiggen.manga.presentation.ui.profile.ProfileNotices
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import java.net.URI
import kotlin.time.Clock
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.TimeZone

class ProfileOverviewViewModel(
    private val getUser: GetUser,
    private val getLastSynchronizationTime: GetLastSynchronizationTime,
    private val logout: Logout,
    private val updateAvatar: UpdateAvatar,
    private val synchronizeWithRemote: SynchronizeWithRemote,
    private val formatAppError: FormatAppError,
    private val notificationSettings: PushNotificationSettings,
    notices: ProfileNotices,
) : ViewModel() {

    private val isChangingAvatar: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val isSynchronizing: MutableStateFlow<Boolean> = MutableStateFlow(false)
    // Buffered, as synchronizing can fail before the profile has started listening.
    private val messages = Channel<SnackbarData>(Channel.BUFFERED)
    val snackbarFlow: Flow<SnackbarData> = merge(messages.receiveAsFlow(), notices.notices)

    val state: StateFlow<ProfileOverviewViewState> =
        screenStateFlow()
            // Also what synchronizes right after signing in, without holding that up.
            .onStart { synchronize(ignoreInterval = false) }
            .stateIn(
                scope = defaultScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = ProfileOverviewViewState.Unknown,
            )

    fun screenStateFlow() =
        combine(
            getUser(),
            isChangingAvatar,
            isSynchronizing,
            getLastSynchronizationTime(),
            notificationSettings.enabled,
        ) { user, isChangingAvatar, isSynchronizing, lastSynchronizationTime, notifications ->
            if (user == null) {
                ProfileOverviewViewState.Unauthenticated
            } else {
                ProfileOverviewViewState.Authenticated(
                    id = user.id,
                    name = user.username,
                    isUpdatingAvatar = isChangingAvatar,
                    avatarUrl = user.avatarUrl,
                    email = user.email,
                    updatedAt = user.updatedAt,
                    isSynchronizing = isSynchronizing,
                    notificationsEnabled = notifications,
                    lastSynchronizationTime =
                        lastSynchronizationTime?.let {
                            formatSyncTime(it, Clock.System.now(), TimeZone.currentSystemDefault())
                        },
                )
            }
        }

    fun handleLogout() = suspended {
        logout().onLeft {
            messages.send(SnackbarData(formatAppError(it)))
        }
    }

    fun handleChangeAvatar(uri: Uri) = suspended {
        isChangingAvatar.emit(true)
        updateAvatar(URI.create(uri.toString())).onLeft {
            messages.send(SnackbarData(formatAppError(it)))
        }
        isChangingAvatar.emit(false)
    }

    fun handleSync() = synchronize(ignoreInterval = true)

    fun handleNotificationsChange(enabled: Boolean) = suspended {
        notificationSettings.setEnabled(enabled).onLeft {
            messages.send(SnackbarData(formatAppError(it)))
        }
    }

    private fun synchronize(ignoreInterval: Boolean) = suspended {
        isSynchronizing.emit(true)
        synchronizeWithRemote(ignoreInterval).onLeft {
            messages.send(SnackbarData(formatAppError(it)))
        }
        isSynchronizing.emit(false)
    }
}
