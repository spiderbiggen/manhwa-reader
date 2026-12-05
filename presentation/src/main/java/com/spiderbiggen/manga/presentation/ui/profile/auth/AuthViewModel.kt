package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.usecase.auth.Login
import com.spiderbiggen.manga.domain.usecase.auth.Register
import com.spiderbiggen.manga.domain.usecase.manga.GetOverviewManga
import com.spiderbiggen.manga.presentation.extensions.defaultScope
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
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

private const val IS_REGISTERING_KEY = "isRegistering"

/** Drives the one screen that both signs in and creates accounts. */
class AuthViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val login: Login,
    private val register: Register,
    getOverviewManga: GetOverviewManga,
    private val formatAppError: FormatAppError,
) : ViewModel() {

    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state = _state.asStateFlow()

    val isRegistering: StateFlow<Boolean> = savedStateHandle.getStateFlow(IS_REGISTERING_KEY, false)

    val covers: StateFlow<ImmutableList<String>> =
        getOverviewManga()
            .map { recentCovers(it) }
            .distinctUntilChanged()
            .stateIn(
                scope = defaultScope,
                started = SharingStarted.WhileSubscribed(500),
                initialValue = persistentListOf(),
            )

    fun setRegistering(isRegistering: Boolean) {
        if (_state.value is AuthState.Loading) return
        savedStateHandle[IS_REGISTERING_KEY] = isRegistering
        clearError()
    }

    fun signIn(usernameOrEmail: String, password: String) = submit {
        login(usernameOrEmail, password, null)
            .fold({ AuthState.Error(formatAppError.forLogin(it)) }, { AuthState.Success })
    }

    fun createAccount(username: String, email: String, password: String) = submit {
        register(username, email, password)
            .fold(
                {
                    // The account exists, so what is left to do is signing in to it.
                    if (it is AppError.Auth.SignInRequired) {
                        savedStateHandle[IS_REGISTERING_KEY] = false
                    }
                    AuthState.Error(formatAppError.forRegistration(it))
                },
                { AuthState.Success },
            )
    }

    /** Drops the reason the last attempt failed, once the details it was about have changed. */
    fun clearError() {
        _state.update { if (it is AuthState.Error) AuthState.Idle else it }
    }

    private fun submit(attempt: suspend () -> AuthState) {
        val previous = _state.value
        if (previous is AuthState.Loading || !_state.compareAndSet(previous, AuthState.Loading)) {
            return
        }
        val _ = defaultScope.launch { _state.value = attempt() }
    }
}

@Immutable
sealed interface AuthState {
    data object Idle : AuthState

    data object Loading : AuthState

    data object Success : AuthState

    @Immutable data class Error(val message: String) : AuthState
}
