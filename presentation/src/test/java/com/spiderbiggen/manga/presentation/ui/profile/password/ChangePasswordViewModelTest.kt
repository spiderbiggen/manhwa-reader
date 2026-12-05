package com.spiderbiggen.manga.presentation.ui.profile.password

import arrow.core.left
import arrow.core.right
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.AppError.Auth.ValidationError
import com.spiderbiggen.manga.domain.usecase.auth.ChangePassword
import com.spiderbiggen.manga.presentation.ui.profile.ProfileNotices
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource
import kotlin.time.TimeSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test

class ChangePasswordViewModelTest {
    private val notices = ProfileNotices()

    @Test
    fun `given the change is accepted when submitted then the profile is told`() = test {
        val sent = mutableListOf<Pair<String, String>>()
        val viewModel =
            viewModel({ current, new ->
                sent += current to new
                Unit.right()
            })

        viewModel.submit("old password", "a new passphrase")

        assertEquals(ChangePasswordState.Success, viewModel.settled())
        assertEquals(listOf("old password" to "a new passphrase"), sent)
        assertEquals(
            "Password changed. Your other devices were signed out.",
            notices.notices.first().message,
        )
    }

    @Test
    fun `given each refusal when submitted then it is told apart`() = test {
        val breached = AppError.Auth.Invalid(password = listOf(ValidationError.Breached))
        val outcomes =
            mapOf(
                AppError.Auth.WrongPassword() to ChangePasswordState.WrongPassword,
                AppError.Auth.SessionExpired() to ChangePasswordState.SessionExpired,
                breached to
                    ChangePasswordState.Rejected(
                        "This password has appeared in a data breach. " +
                            "Choose one you haven't used anywhere."
                    ),
                AppError.Remote.TooManyRequests() to
                    ChangePasswordState.Failed("Too many attempts. Try again later."),
            )

        for ((error, expected) in outcomes) {
            val viewModel = viewModel({ _, _ -> error.left() })

            viewModel.submit("old password", "a new passphrase")

            assertEquals(expected, viewModel.settled())
        }
    }

    @Test
    fun `given a wait when submitted then attempts are held back until it has passed`() = test {
        val time = TestTimeSource()
        var attempts = 0
        val viewModel =
            viewModel(
                { _, _ ->
                    attempts++
                    AppError.Remote.TooManyRequests(30.seconds).left()
                },
                time,
            )

        viewModel.submit("old password", "a new passphrase")
        assertEquals(30L, (viewModel.settled() as ChangePasswordState.Waiting).seconds)
        viewModel.submit("old password", "a new passphrase")
        viewModel.clearError()
        time += 30.seconds

        assertEquals(
            ChangePasswordState.Idle,
            viewModel.state.first { it == ChangePasswordState.Idle },
        )
        assertEquals(1, attempts)
    }

    private fun test(block: suspend () -> Unit) = runBlocking { withTimeout(5_000) { block() } }

    private suspend fun ChangePasswordViewModel.settled(): ChangePasswordState = state.first {
        it != ChangePasswordState.Loading && it != ChangePasswordState.Idle
    }

    private fun viewModel(change: ChangePassword, time: TimeSource = TimeSource.Monotonic) =
        ChangePasswordViewModel(change, FormatAppError(), notices, time)
}
