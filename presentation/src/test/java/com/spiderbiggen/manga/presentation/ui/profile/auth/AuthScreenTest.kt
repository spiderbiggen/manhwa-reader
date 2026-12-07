package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.SavedStateHandle
import androidx.test.ext.junit.runners.AndroidJUnit4
import arrow.core.left
import arrow.core.right
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.AppError.Auth.ValidationError
import com.spiderbiggen.manga.domain.model.auth.User
import com.spiderbiggen.manga.domain.usecase.auth.Login
import com.spiderbiggen.manga.domain.usecase.auth.Register
import com.spiderbiggen.manga.domain.usecase.series.GetOverviewSeries
import com.spiderbiggen.manga.presentation.testing.FakeImagesRule
import com.spiderbiggen.manga.presentation.ui.main.FakeSessionEndNotice
import com.spiderbiggen.manga.presentation.ui.main.LocalAppVersion
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

private const val TIMEOUT = 5_000L
private const val PASSWORD = "correct horse battery"

private val user =
    User(
        id = "id",
        username = "reader",
        avatarUrl = "avatar",
        email = null,
        createdAt = Instant.fromEpochSeconds(0),
        updatedAt = Instant.fromEpochSeconds(0),
    )

@Config(qualifiers = "w411dp-h891dp")
@RunWith(AndroidJUnit4::class)
class AuthScreenTest {
    @get:Rule val images = FakeImagesRule()
    @get:Rule val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val calls = CopyOnWriteArrayList<String>()

    @Test
    fun `given empty fields when signing in then the missing details are pointed out`() {
        setContent()

        click("Sign in")
        composeTestRule.onNodeWithText("Enter your username or email").assertExists()
        type("Username or email", "reader")
        click("Sign in")

        composeTestRule.onNodeWithText("Enter your password").assertExists()
        assertEquals(emptyList<String>(), calls.toList())
    }

    @Test
    fun `given credentials when signing in then success is reported`() {
        setContent()

        type("Username or email", "reader")
        type("Password", PASSWORD)
        click("Sign in")

        composeTestRule.waitUntil(TIMEOUT) { "success" in calls }
        assertEquals("login reader $PASSWORD null", calls.first())
    }

    @Test
    fun `given a typed password when show is clicked then it can be hidden again`() {
        setContent()
        type("Password", PASSWORD)

        composeTestRule.onNodeWithContentDescription("Show password").performClick()

        composeTestRule.onNodeWithContentDescription("Hide password").assertExists()
    }

    @Test
    fun `given rejected credentials when edited then the reason is dropped`() {
        setContent(login = Login { _, _, _ -> AppError.Auth.Unauthorized().left() })
        type("Username or email", "reader")
        type("Password", PASSWORD)
        click("Sign in")
        waitFor("Incorrect username, email or password.")

        type("Password", "!")

        composeTestRule
            .onNodeWithText("Incorrect username, email or password.")
            .assertDoesNotExist()
    }

    @Test
    fun `given signing in is running when shown then going back is disabled`() {
        setContent(login = Login { _, _, _ -> awaitCancellation() })
        type("Username or email", "reader")
        type("Password", PASSWORD)

        click("Sign in")

        composeTestRule.onNodeWithContentDescription("Back").assertIsNotEnabled()
    }

    @Test
    fun `given too many attempts when signing in then the wait is shown`() {
        setContent(login = Login { _, _, _ -> AppError.Remote.TooManyRequests(90.seconds).left() })
        type("Username or email", "reader")
        type("Password", PASSWORD)

        click("Sign in")

        composeTestRule.waitUntilAtLeastOneExists(
            hasText("Try again in 1:", substring = true),
            TIMEOUT,
        )
        composeTestRule.onNodeWithText("Try again in 1:", substring = true).assertIsNotEnabled()
        composeTestRule.onNodeWithText("Too many failed attempts", substring = true).assertExists()
    }

    @Test
    fun `given the sign in form when back is clicked then leaving is requested`() {
        setContent()

        composeTestRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(listOf("back"), calls.toList())
    }

    @Test
    fun `given an email address when switching to registration then it moves to its field`() {
        setContent()
        type("Username or email", "reader@example.com")

        click("Create an account")

        composeTestRule.onNodeWithText("Create your account").assertExists()
        composeTestRule.onNodeWithText("reader@example.com").assertExists()
        composeTestRule.onNodeWithText("3 to 20 characters").assertExists()
    }

    @Test
    fun `given the registration form when going back then signing in is shown again`() {
        setContent()
        click("Create an account")

        composeTestRule.runOnUiThread {
            composeTestRule.activity.onBackPressedDispatcher.onBackPressed()
        }
        composeTestRule.onNodeWithText("Welcome back").assertExists()

        click("Create an account")
        composeTestRule.onNodeWithContentDescription("Back").performClick()
        composeTestRule.onNodeWithText("Welcome back").assertExists()
        assertEquals(emptyList<String>(), calls.toList())
    }

    @Test
    fun `given invalid details when registering then they are pointed out`() {
        setContent()
        click("Create an account")
        type("Email (optional)", "nonsense")

        click("Create account")

        composeTestRule
            .onNodeWithText("Enter a valid email address, or leave it empty")
            .assertExists()
        assertEquals(emptyList<String>(), calls.toList())
    }

    @Test
    fun `given valid details when registering then the account is created`() {
        setContent()
        click("Create an account")
        type("Username", "reader")
        type("Password", PASSWORD)

        click("Create account")

        composeTestRule.waitUntil(TIMEOUT) { "success" in calls }
        assertEquals("register reader  $PASSWORD", calls.first())
    }

    @Test
    fun `given the server refuses fields when registering then each says why`() {
        setContent(
            register =
                Register { _, _, _ ->
                    AppError.Auth.Invalid(
                            username = listOf(ValidationError.Length(3, 20)),
                            password = listOf(ValidationError.Breached),
                        )
                        .left()
                }
        )
        click("Create an account")
        type("Username", "reader")
        type("Password", PASSWORD)

        click("Create account")

        waitFor("Use 3 to 20 characters.")
        composeTestRule.onNodeWithText("data breach", substring = true).assertExists()
    }

    @Test
    fun `given a password has to be replaced when signing in then a new one is asked for`() {
        setContent(
            login =
                Login { name, password, newPassword ->
                    if (newPassword == null) {
                        AppError.Auth.PasswordChangeRequired().left()
                    } else {
                        calls += "replace $name $password $newPassword"
                        user.right()
                    }
                }
        )
        type("Username or email", "reader")
        type("Password", "old password")
        click("Sign in")
        waitFor("reader needs a new password before signing in.")

        click("Save and sign in")
        composeTestRule.onNodeWithText("At least 12 characters").assertExists()
        type("New password", PASSWORD)
        click("Save and sign in")

        composeTestRule.waitUntil(TIMEOUT) { "success" in calls }
        assertEquals("replace reader old password $PASSWORD", calls.first())
    }

    @Config(qualifiers = "w1280dp-h800dp")
    @Test
    fun `given a wide window when shown then the form is displayed`() {
        setContent()

        composeTestRule.onNodeWithText("Welcome back").assertIsDisplayed()
    }

    @Config(qualifiers = "w891dp-h411dp")
    @Test
    fun `given a short wide window when shown then the form is displayed`() {
        setContent()

        composeTestRule.onNodeWithText("Username or email").assertExists()
    }

    @Config(qualifiers = "w700dp-h900dp")
    @Test
    fun `given a tall medium window when shown then the introduction is displayed`() {
        setContent()

        composeTestRule.onNodeWithText("Welcome back").assertIsDisplayed()
        composeTestRule.onNodeWithText("1.2.0").assertExists()
    }

    private fun click(text: String) {
        composeTestRule.onNodeWithText(text).performScrollTo().performClick()
        composeTestRule.waitForIdle()
    }

    private fun type(label: String, text: String) {
        composeTestRule.onNodeWithText(label).performScrollTo().performTextInput(text)
        composeTestRule.waitForIdle()
    }

    private fun waitFor(text: String) {
        composeTestRule.waitUntilAtLeastOneExists(hasText(text), TIMEOUT)
    }

    private fun setContent(
        login: Login = Login { name, password, newPassword ->
            calls += "login $name $password $newPassword"
            user.right()
        },
        register: Register = Register { name, email, password ->
            calls += "register $name $email $password"
            user.right()
        },
    ) {
        val viewModel =
            AuthViewModel(
                savedStateHandle = SavedStateHandle(),
                login = login,
                register = register,
                getOverviewSeries = GetOverviewSeries { flowOf(emptyList()) },
                formatAppError = FormatAppError(),
                sessionEnd = FakeSessionEndNotice(),
            )
        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppVersion provides "1.2.0") {
                InkyTheme {
                    AuthScreen(
                        viewModel = viewModel,
                        onBackClick = { calls += "back" },
                        onSuccess = { calls += "success" },
                    )
                }
            }
        }
    }
}
