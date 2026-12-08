package com.spiderbiggen.manga.presentation.ui.profile.password

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import arrow.core.left
import arrow.core.right
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.AppError.Auth.ValidationError
import com.spiderbiggen.manga.domain.usecase.auth.ChangePassword
import com.spiderbiggen.manga.presentation.testing.FakeImagesRule
import com.spiderbiggen.manga.presentation.ui.profile.ProfileNotices
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.time.Duration.Companion.seconds
import kotlinx.collections.immutable.persistentListOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

private const val TIMEOUT = 5_000L
private const val PASSWORD = "correct horse battery"

@Config(qualifiers = "w411dp-h891dp")
@RunWith(AndroidJUnit4::class)
class ChangePasswordScreenTest {
    @get:Rule val images = FakeImagesRule()
    @get:Rule val composeTestRule = createComposeRule()

    private val calls = CopyOnWriteArrayList<String>()

    @Test
    fun `given empty fields when submitted then what is missing is pointed out`() {
        setContent()

        submit()
        composeTestRule.onNodeWithText("Enter your current password").assertExists()
        type("Current password", "old password")
        submit()

        assertEquals(emptyList<String>(), calls.toList())
    }

    @Test
    fun `given both passwords when submitted then the password is changed`() {
        setContent()

        type("Current password", "old password")
        type("New password", PASSWORD)
        submit()

        composeTestRule.waitUntil(TIMEOUT) { "done" in calls }
        assertEquals("change old password $PASSWORD", calls.first())
    }

    @Test
    fun `given a wrong current password when edited then the reason is dropped`() {
        setContent { _, _ -> AppError.Auth.WrongPassword().left() }
        fillAndSubmit()
        waitFor("That isn't your current password.")

        type("Current password", "!")

        composeTestRule.onNodeWithText("That isn't your current password.").assertDoesNotExist()
    }

    @Test
    fun `given the new password is refused when submitted then the reason is shown`() {
        setContent { _, _ ->
            AppError.Auth.Invalid(password = listOf(ValidationError.Unchanged)).left()
        }

        fillAndSubmit()

        waitFor("That's your current password. Choose a different one.")
    }

    @Test
    fun `given the server is unreachable when submitted then the error is shown`() {
        val error = AppError.Remote.NoConnection()
        setContent { _, _ -> error.left() }

        fillAndSubmit()

        waitFor(FormatAppError()(error))
    }

    @Test
    fun `given too many attempts when submitted then the wait is shown`() {
        setContent { _, _ -> AppError.Remote.TooManyRequests(90.seconds).left() }

        fillAndSubmit()

        composeTestRule.waitUntilAtLeastOneExists(
            hasText("Try again in 1:", substring = true),
            TIMEOUT,
        )
        composeTestRule.onNodeWithText("Try again in 1:", substring = true).assertIsNotEnabled()
    }

    @Test
    fun `given the session expired when submitted then the screen is left`() {
        setContent { _, _ -> AppError.Auth.SessionExpired().left() }

        fillAndSubmit()

        composeTestRule.waitUntil(TIMEOUT) { "done" in calls }
    }

    @Test
    fun `given the screen when back is clicked then going back is requested`() {
        setContent()

        composeTestRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(listOf("back"), calls.toList())
    }

    private fun fillAndSubmit() {
        type("Current password", "old password")
        type("New password", PASSWORD)
        submit()
    }

    private fun type(label: String, text: String) {
        composeTestRule.onNodeWithText(label).performScrollTo().performTextInput(text)
        composeTestRule.waitForIdle()
    }

    private fun submit() {
        // The title reads the same as the button.
        composeTestRule
            .onNode(hasText("Change password") and hasClickAction())
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
    }

    private fun waitFor(text: String) {
        composeTestRule.waitUntilAtLeastOneExists(hasText(text), TIMEOUT)
    }

    private fun setContent(
        change: ChangePassword = ChangePassword { current, new ->
            calls += "change $current $new"
            Unit.right()
        }
    ) {
        val viewModel = ChangePasswordViewModel(change, FormatAppError(), ProfileNotices())
        composeTestRule.setContent {
            InkyTheme {
                ChangePasswordScreen(
                    viewModel = viewModel,
                    covers = persistentListOf(),
                    onBackClick = { calls += "back" },
                    onDone = { calls += "done" },
                )
            }
        }
    }
}
