package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.usecase.auth.Login
import com.spiderbiggen.manga.domain.usecase.auth.Register
import com.spiderbiggen.manga.domain.usecase.auth.SessionEndNotice
import com.spiderbiggen.manga.domain.usecase.series.GetOverviewSeries
import com.spiderbiggen.manga.presentation.extensions.defaultScope
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val FORM_KEY = "form"
internal const val SESSION_ENDED_MESSAGE = "Your session ended. Please sign in again."

/** Says why signing in is needed again, when it was the server that ended the session. */
private fun initialState(sessionEnd: SessionEndNotice): AuthState {
    if (!sessionEnd.isPending.value) return AuthState.Idle
    sessionEnd.dismiss()
    return AuthState.Error(SESSION_ENDED_MESSAGE)
}

/** Drives the one screen that signs in, creates accounts and replaces a password that has to be. */
class AuthViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val login: Login,
    private val register: Register,
    getOverviewSeries: GetOverviewSeries,
    private val formatAppError: FormatAppError,
    sessionEnd: SessionEndNotice,
    private val timeSource: TimeSource = TimeSource.Monotonic,
) : ViewModel() {

    private val _state = MutableStateFlow(initialState(sessionEnd))
    val state = _state.asStateFlow()

    val form: StateFlow<AuthForm> = savedStateHandle.getStateFlow(FORM_KEY, AuthForm.SignIn)

    private val waits = AuthWaits(defaultScope) { _state.value = it }

    val covers: StateFlow<ImmutableList<String>> =
        getOverviewSeries()
            .map { recentCovers(it) }
            .distinctUntilChanged()
            .stateIn(
                scope = defaultScope,
                started = SharingStarted.WhileSubscribed(500),
                initialValue = persistentListOf(),
            )

    fun show(form: AuthForm) {
        if (_state.value is AuthState.Loading) return
        savedStateHandle[FORM_KEY] = form
        _state.value = AuthState.Idle
        waits.resume(form)
    }

    fun signIn(usernameOrEmail: String, password: String) = submit {
        login(usernameOrEmail, password, null).fold(::signInRefused) { AuthState.Success }
    }

    /** Signs in to an account that requires [password] to be replaced by [newPassword]. */
    fun replacePassword(usernameOrEmail: String, password: String, newPassword: String) = submit {
        login(usernameOrEmail, password, newPassword).fold(::replacementRefused) {
            AuthState.Success
        }
    }

    fun createAccount(username: String, email: String, password: String) = submit {
        register(username, email, password).fold(::registrationRefused) { AuthState.Success }
    }

    /** Drops the reason the last attempt failed, once the details it was about have changed. */
    fun clearError() {
        _state.update {
            if (it is AuthState.Error || it is AuthState.Rejected) AuthState.Idle else it
        }
    }

    private fun signInRefused(error: AppError): AuthState =
        if (error is AppError.Auth.PasswordChangeRequired) {
            savedStateHandle[FORM_KEY] = AuthForm.ReplacePassword
            AuthState.Idle
        } else {
            throttled(error) ?: AuthState.Error(formatAppError.forLogin(error))
        }

    private fun replacementRefused(error: AppError): AuthState =
        when {
            error is AppError.Auth.Invalid && error.password.isNotEmpty() ->
                AuthState.Rejected(password = passwordRejection(error.password))
            // The password it replaces stopped working, so it has to be entered again.
            error is AppError.Auth.Unauthorized -> {
                savedStateHandle[FORM_KEY] = AuthForm.SignIn
                AuthState.Error(formatAppError.forLogin(error))
            }
            else -> throttled(error) ?: AuthState.Error(formatAppError.forLogin(error))
        }

    private fun registrationRefused(error: AppError): AuthState {
        // The account exists, so what is left to do is signing in to it.
        if (error is AppError.Auth.SignInRequired) savedStateHandle[FORM_KEY] = AuthForm.SignIn
        return if (error is AppError.Auth.Invalid) {
            rejected(error)
        } else {
            throttled(error) ?: AuthState.Error(formatAppError.forRegistration(error))
        }
    }

    private fun rejected(error: AppError.Auth.Invalid): AuthState =
        AuthState.Rejected(
            username = usernameRejection(error.username),
            email = emailRejection(error.email),
            password = error.password.takeIf { it.isNotEmpty() }?.let(::passwordRejection),
        )

    /** The wait that [error] asks for, if it says how long. */
    private fun throttled(error: AppError): AuthState? =
        (error as? AppError.Remote.TooManyRequests)?.retryAfter?.let {
            AuthState.Throttled(timeSource.markNow() + it)
        }

    private fun submit(attempt: suspend () -> AuthState) {
        val previous = _state.value
        val isBusy = previous is AuthState.Loading || previous is AuthState.Waiting
        if (isBusy || !_state.compareAndSet(previous, AuthState.Loading)) return
        val _ = defaultScope.launch {
            val result = attempt()
            if (result is AuthState.Throttled) {
                waits.start(form.value, result.end)
            } else {
                _state.value = result
            }
        }
    }
}

@Immutable
sealed interface AuthState {
    data object Idle : AuthState

    data object Loading : AuthState

    data object Success : AuthState

    @Immutable data class Error(val message: String) : AuthState

    /** The server refused particular fields, each for the reason given. */
    @Immutable
    data class Rejected(
        val username: String? = null,
        val email: String? = null,
        val password: String? = null,
    ) : AuthState

    /** Attempts are refused for [seconds] more. */
    @Immutable data class Waiting(val seconds: Long) : AuthState

    /** An attempt was refused until [end]. Only passed on to start waiting. */
    @Immutable data class Throttled(val end: TimeMark) : AuthState
}
