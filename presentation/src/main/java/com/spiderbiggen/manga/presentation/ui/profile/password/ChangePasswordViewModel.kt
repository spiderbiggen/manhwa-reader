package com.spiderbiggen.manga.presentation.ui.profile.password

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.usecase.auth.ChangePassword
import com.spiderbiggen.manga.presentation.components.snackbar.SnackbarData
import com.spiderbiggen.manga.presentation.extensions.defaultScope
import com.spiderbiggen.manga.presentation.ui.profile.ProfileNotices
import com.spiderbiggen.manga.presentation.ui.profile.auth.THROTTLED_MESSAGE
import com.spiderbiggen.manga.presentation.ui.profile.auth.countDownTo
import com.spiderbiggen.manga.presentation.ui.profile.auth.passwordRejection
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import kotlin.time.TimeSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val CHANGED_MESSAGE = "Password changed. Your other devices were signed out."

class ChangePasswordViewModel(
    private val changePassword: ChangePassword,
    private val formatAppError: FormatAppError,
    private val notices: ProfileNotices,
    private val timeSource: TimeSource = TimeSource.Monotonic,
) : ViewModel() {

    private val _state = MutableStateFlow<ChangePasswordState>(ChangePasswordState.Idle)
    val state = _state.asStateFlow()

    fun submit(currentPassword: String, newPassword: String) {
        val previous = _state.value
        if (previous.isBusy || !_state.compareAndSet(previous, ChangePasswordState.Loading)) return
        val _ = defaultScope.launch {
            changePassword(currentPassword, newPassword)
                .fold(
                    { handle(it) },
                    {
                        notices.post(SnackbarData(CHANGED_MESSAGE))
                        _state.value = ChangePasswordState.Success
                    },
                )
        }
    }

    /** Drops the reason the last attempt failed, once the details it was about have changed. */
    fun clearError() {
        _state.update { if (it.isError) ChangePasswordState.Idle else it }
    }

    private suspend fun handle(error: AppError) {
        val wait = (error as? AppError.Remote.TooManyRequests)?.retryAfter
        if (wait == null) {
            _state.value = stateFor(error)
        } else {
            // Holds back further attempts until they will be accepted again. Nothing is retried.
            countDownTo(timeSource.markNow() + wait) {
                _state.value = ChangePasswordState.Waiting(it, THROTTLED_MESSAGE)
            }
            _state.value = ChangePasswordState.Idle
        }
    }

    private fun stateFor(error: AppError): ChangePasswordState =
        when {
            error is AppError.Auth.WrongPassword -> ChangePasswordState.WrongPassword
            error is AppError.Auth.SessionExpired -> ChangePasswordState.SessionExpired
            error is AppError.Auth.Invalid && error.password.isNotEmpty() ->
                ChangePasswordState.Rejected(passwordRejection(error.password))
            else -> ChangePasswordState.Failed(formatAppError(error))
        }
}

@Immutable
sealed interface ChangePasswordState {
    data object Idle : ChangePasswordState

    data object Loading : ChangePasswordState

    data object Success : ChangePasswordState

    data object SessionExpired : ChangePasswordState

    data object WrongPassword : ChangePasswordState

    /** The new password was refused. */
    @Immutable data class Rejected(val message: String) : ChangePasswordState

    @Immutable data class Failed(val message: String) : ChangePasswordState

    @Immutable data class Waiting(val seconds: Long, val message: String) : ChangePasswordState
}

private val ChangePasswordState.isBusy: Boolean
    get() = this is ChangePasswordState.Loading || this is ChangePasswordState.Waiting

private val ChangePasswordState.isError: Boolean
    get() =
        this is ChangePasswordState.WrongPassword ||
            this is ChangePasswordState.Rejected ||
            this is ChangePasswordState.Failed
