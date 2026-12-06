package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.lifecycle.SavedStateHandle
import arrow.core.Either
import arrow.core.left
import arrow.core.right
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.AppError.Auth.ValidationError
import com.spiderbiggen.manga.domain.model.auth.User
import com.spiderbiggen.manga.domain.usecase.auth.Login
import com.spiderbiggen.manga.domain.usecase.auth.Register
import com.spiderbiggen.manga.domain.usecase.auth.SessionEndNotice
import com.spiderbiggen.manga.domain.usecase.series.GetOverviewSeries
import com.spiderbiggen.manga.presentation.ui.main.FakeSessionEndNotice
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.time.TestTimeSource
import kotlin.time.TimeSource
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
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
        viewModel.show(AuthForm.Register)

        viewModel.createAccount("reader", "", "password")

        assertEquals(
            AuthState.Error("That username or email is already taken."),
            viewModel.settled(),
        )
        assertEquals(AuthForm.Register, viewModel.form.value)
    }

    @Test
    fun `given a created account that isn't signed in when registering then it offers signing in`() =
        test {
            val viewModel =
                viewModel(register = { _, _, _ -> AppError.Auth.SignInRequired().left() })
            viewModel.show(AuthForm.Register)

            viewModel.createAccount("reader", "", "password")

            assertTrue(viewModel.settled() is AuthState.Error)
            assertEquals(AuthForm.SignIn, viewModel.form.value)
        }

    @Test
    fun `given a failed attempt when switching forms then the error is dropped`() = test {
        val viewModel = viewModel(login = { _, _, _ -> AppError.Auth.Unauthorized().left() })
        viewModel.signIn("reader", "password")
        val _ = viewModel.settled()

        viewModel.show(AuthForm.Register)

        assertEquals(AuthState.Idle, viewModel.state.value)
        assertEquals(AuthForm.Register, viewModel.form.value)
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

        viewModel.show(AuthForm.Register)
        viewModel.createAccount("reader", "", "password")

        assertEquals(AuthState.Loading, viewModel.state.value)
        assertEquals(AuthForm.SignIn, viewModel.form.value)
        val _ = result.complete(user.right())
        assertEquals(AuthState.Success, viewModel.settled())
        assertEquals(0, registrations)
    }

    @Test
    fun `given series when covers are collected then they are offered newest first`() = test {
        val series = GetOverviewSeries { flowOf(listOf(overview("a", 1), overview("b", 2))) }

        val covers = viewModel(series = series).covers.first { it.isNotEmpty() }

        assertEquals(listOf("b", "a"), covers)
    }

    @Test
    fun `given a password that has to change when signing in then a new one is asked for`() = test {
        val sent = mutableListOf<String?>()
        val viewModel =
            viewModel(
                login = { _, _, newPassword ->
                    sent += newPassword
                    if (newPassword == null) AppError.Auth.PasswordChangeRequired().left()
                    else user.right()
                }
            )

        viewModel.signIn("reader", "old password")
        assertEquals(AuthForm.ReplacePassword, viewModel.form.first { it != AuthForm.SignIn })
        assertEquals(AuthState.Idle, viewModel.state.first { it != AuthState.Loading })
        viewModel.replacePassword("reader", "old password", "a new passphrase")

        assertEquals(AuthState.Success, viewModel.settled())
        assertEquals(listOf(null, "a new passphrase"), sent)
    }

    @Test
    fun `given a refused new password when replacing it then the reason is shown`() = test {
        val refusal = AppError.Auth.Invalid(password = listOf(ValidationError.Unchanged))
        val viewModel = viewModel(login = { _, _, _ -> refusal.left() })
        viewModel.show(AuthForm.ReplacePassword)

        viewModel.replacePassword("reader", "old password", "old password")

        assertEquals(
            AuthState.Rejected(password = "That's your current password. Choose a different one."),
            viewModel.settled(),
        )
        assertEquals(AuthForm.ReplacePassword, viewModel.form.value)
    }

    @Test
    fun `given refused fields when registering then each is explained`() = test {
        val refusal =
            AppError.Auth.Invalid(
                username = listOf(ValidationError.Length(3, 20)),
                password = listOf(ValidationError.Unknown("new_rule")),
            )
        val viewModel = viewModel(register = { _, _, _ -> refusal.left() })
        viewModel.show(AuthForm.Register)

        viewModel.createAccount("reader", "", "password")

        assertEquals(
            AuthState.Rejected(
                username = "Use 3 to 20 characters.",
                password = "That password wasn't accepted. Try a longer passphrase.",
            ),
            viewModel.settled(),
        )
        viewModel.clearError()
        assertEquals(AuthState.Idle, viewModel.state.value)
    }

    @Test
    fun `given a wait when signing in then attempts are held back until it has passed`() = test {
        val time = TestTimeSource()
        var attempts = 0
        val viewModel =
            viewModel(
                login = { _, _, _ ->
                    attempts++
                    AppError.Remote.TooManyRequests(90.seconds).left()
                },
                time = time,
            )

        viewModel.signIn("reader", "password")
        assertEquals(AuthState.Waiting(90), viewModel.state.first { it.isCounting })
        viewModel.signIn("reader", "password")
        viewModel.clearError()
        viewModel.show(AuthForm.Register)
        assertEquals(AuthState.Idle, viewModel.state.value)
        time += 30.seconds
        viewModel.show(AuthForm.SignIn)
        assertEquals(AuthState.Waiting(60), viewModel.state.first { it.isCounting })
        time += 60.seconds

        assertEquals(AuthState.Idle, viewModel.state.first { it == AuthState.Idle })
        assertEquals(1, attempts)
    }

    @Test
    fun `given no wait time when refused for trying too often then trying again stays possible`() =
        test {
            val viewModel =
                viewModel(login = { _, _, _ -> AppError.Remote.TooManyRequests().left() })

            viewModel.signIn("reader", "password")

            assertEquals(
                AuthState.Error("Too many attempts. Try again later."),
                viewModel.settled(),
            )
        }

    @Test
    fun `given an ended session when signing in is shown then it says why once`() = test {
        val sessionEnd = FakeSessionEndNotice(pending = true)

        val first = viewModel(sessionEnd = sessionEnd)
        val second = viewModel(sessionEnd = sessionEnd)

        assertEquals(AuthState.Error(SESSION_ENDED_MESSAGE), first.state.value)
        assertEquals(AuthState.Idle, second.state.value)
    }

    private val AuthState.isCounting: Boolean
        get() = this is AuthState.Waiting && seconds > 0

    private fun test(block: suspend () -> Unit) = runBlocking { withTimeout(5_000) { block() } }

    private suspend fun AuthViewModel.settled(): AuthState = state.first {
        it != AuthState.Loading && it != AuthState.Idle
    }

    private fun viewModel(
        login: Login = Login { _, _, _ -> user.right() },
        register: Register = Register { _, _, _ -> user.right() },
        series: GetOverviewSeries = GetOverviewSeries { flowOf(emptyList()) },
        time: TimeSource = TimeSource.Monotonic,
        sessionEnd: SessionEndNotice = FakeSessionEndNotice(),
    ) =
        AuthViewModel(
            savedStateHandle = SavedStateHandle(),
            login = login,
            register = register,
            getOverviewSeries = series,
            formatAppError = FormatAppError(),
            sessionEnd = sessionEnd,
            timeSource = time,
        )
}
