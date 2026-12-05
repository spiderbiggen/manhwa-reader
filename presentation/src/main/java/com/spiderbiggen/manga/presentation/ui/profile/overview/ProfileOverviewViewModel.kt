package com.spiderbiggen.manga.presentation.ui.profile.overview

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spiderbiggen.manga.domain.usecase.auth.Logout
import com.spiderbiggen.manga.domain.usecase.user.GetLastSynchronizationTime
import com.spiderbiggen.manga.domain.usecase.user.GetUser
import com.spiderbiggen.manga.domain.usecase.user.SynchronizeWithRemote
import com.spiderbiggen.manga.domain.usecase.user.profile.UpdateAvatar
import com.spiderbiggen.manga.presentation.components.snackbar.SnackbarData
import com.spiderbiggen.manga.presentation.extensions.suspended
import com.spiderbiggen.manga.presentation.ui.profile.ProfileNotices
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import java.net.URI
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.TimeZone

class ProfileOverviewViewModel(
    private val getUser: GetUser,
    private val getLastSynchronizationTime: GetLastSynchronizationTime,
    private val logout: Logout,
    private val updateAvatar: UpdateAvatar,
    private val synchronizeWithRemote: SynchronizeWithRemote,
    private val formatAppError: FormatAppError,
    notices: ProfileNotices,
) : ViewModel() {

    private val isChangingAvatar: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val isSynchronizing: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val _snackbarFlow = MutableSharedFlow<SnackbarData>()
    val snackbarFlow: Flow<SnackbarData> = merge(_snackbarFlow, notices.notices)

    val state: StateFlow<ProfileOverviewViewState> =
        screenStateFlow()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = ProfileOverviewViewState.Unknown,
            )

    fun screenStateFlow() =
        combine(
            getUser(),
            isChangingAvatar,
            isSynchronizing,
            getLastSynchronizationTime(),
        ) { user, isChangingAvatar, isSynchronizing, lastSynchronizationTime ->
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
                    lastSynchronizationTime =
                        lastSynchronizationTime?.let {
                            formatSyncTime(it, Clock.System.now(), TimeZone.currentSystemDefault())
                        },
                )
            }
        }

    fun handleLogout() = suspended {
        logout().onLeft {
            _snackbarFlow.emit(SnackbarData(formatAppError(it)))
        }
    }

    fun handleChangeAvatar(uri: Uri) = suspended {
        isChangingAvatar.emit(true)
        updateAvatar(URI.create(uri.toString())).onLeft {
            _snackbarFlow.emit(SnackbarData(formatAppError(it)))
        }
        isChangingAvatar.emit(false)
    }

    fun handleSync() = suspended {
        isSynchronizing.emit(true)
        synchronizeWithRemote(ignoreInterval = true).onLeft {
            _snackbarFlow.emit(SnackbarData(formatAppError(it)))
        }
        isSynchronizing.emit(false)
    }
}
