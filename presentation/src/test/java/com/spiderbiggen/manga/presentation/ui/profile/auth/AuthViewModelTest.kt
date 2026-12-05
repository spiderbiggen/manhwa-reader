package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.lifecycle.SavedStateHandle
import arrow.core.Either
import arrow.core.left
import arrow.core.right
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.auth.User
import com.spiderbiggen.manga.domain.usecase.auth.Login
import com.spiderbiggen.manga.domain.usecase.auth.Register
import com.spiderbiggen.manga.domain.usecase.manga.GetOverviewManga
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import kotlin.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private val user =
    User(
        id = "id",
        username = "reader",
        avatarUrl = "avatar",
        email = null,
        createdAt = Instant.fromEpochSeconds(0),
        updatedAt = Instant.fromEpochSeconds(0),
    )

class AuthViewModelTest {
    @Test
    fun `given good credentials when signing in then it succeeds`() = test {
        val viewModel = viewModel()

        viewModel.signIn("reader", "password")

        assertEquals(AuthState.Success, viewModel.settled())
    }

    @Test
    fun `given rejected credentials when signing in then they are blamed`() = test {
        val viewModel = viewModel(login = { _, _, _ -> AppError.Auth.Unauthorized().left() })

        viewModel.signIn("reader", "password")

        assertEquals(AuthState.Error("Incorrect username, email or password."), viewModel.settled())
    }

    @Test
    fun `given a taken username when registering then it stays on registration`() = test {
        val viewModel = viewModel(register = { _, _, _ -> AppError.Remote.Conflict().left() })
        viewModel.setRegistering(true)

        viewModel.createAccount("reader", "", "password")

        assertEquals(
            AuthState.Error("That username or email is already taken."),
            viewModel.settled(),
        )
        assertTrue(viewModel.isRegistering.value)
    }

    @Test
    fun `given a created account that isn't signed in when registering then it offers signing in`() =
        test {
            val viewModel =
                viewModel(register = { _, _, _ -> AppError.Auth.SignInRequired().left() })
            viewModel.setRegistering(true)

            viewModel.createAccount("reader", "", "password")

            assertTrue(viewModel.settled() is AuthState.Error)
            assertFalse(viewModel.isRegistering.value)
        }

    @Test
    fun `given a failed attempt when switching forms then the error is dropped`() = test {
        val viewModel = viewModel(login = { _, _, _ -> AppError.Auth.Unauthorized().left() })
        viewModel.signIn("reader", "password")
        val _ = viewModel.settled()

        viewModel.setRegistering(true)

        assertEquals(AuthState.Idle, viewModel.state.value)
        assertTrue(viewModel.isRegistering.value)
    }

    @Test
    fun `given an attempt in progress when switching or submitting then nothing changes`() = test {
        val result = CompletableDeferred<Either<AppError, User>>()
        var registrations = 0
        val viewModel =
            viewModel(
                login = { _, _, _ -> result.await() },
                register = { _, _, _ ->
                    registrations++
                    user.right()
                },
            )
        viewModel.signIn("reader", "password")

        viewModel.setRegistering(true)
        viewModel.createAccount("reader", "", "password")

        assertEquals(AuthState.Loading, viewModel.state.value)
        assertFalse(viewModel.isRegistering.value)
        val _ = result.complete(user.right())
        assertEquals(AuthState.Success, viewModel.settled())
        assertEquals(0, registrations)
    }

    @Test
    fun `given manga when covers are collected then they are offered newest first`() = test {
        val manga = GetOverviewManga { flowOf(listOf(overview("a", 1), overview("b", 2))) }

        val covers = viewModel(manga = manga).covers.first { it.isNotEmpty() }

        assertEquals(listOf("b", "a"), covers)
    }

    private fun test(block: suspend () -> Unit) = runBlocking { withTimeout(5_000) { block() } }

    private suspend fun AuthViewModel.settled(): AuthState = state.first {
        it != AuthState.Loading && it != AuthState.Idle
    }

    private fun viewModel(
        login: Login = Login { _, _, _ -> user.right() },
        register: Register = Register { _, _, _ -> user.right() },
        manga: GetOverviewManga = GetOverviewManga { flowOf(emptyList()) },
    ) =
        AuthViewModel(
            savedStateHandle = SavedStateHandle(),
            login = login,
            register = register,
            getOverviewManga = manga,
            formatAppError = FormatAppError(),
        )
}
