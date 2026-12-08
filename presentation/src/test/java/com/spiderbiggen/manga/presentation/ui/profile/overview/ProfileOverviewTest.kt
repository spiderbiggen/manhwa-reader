package com.spiderbiggen.manga.presentation.ui.profile.overview

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.core.app.ActivityOptionsCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import arrow.core.left
import arrow.core.right
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.auth.User
import com.spiderbiggen.manga.domain.usecase.auth.Logout
import com.spiderbiggen.manga.domain.usecase.user.GetLastSynchronizationTime
import com.spiderbiggen.manga.domain.usecase.user.GetUser
import com.spiderbiggen.manga.domain.usecase.user.SynchronizeWithRemote
import com.spiderbiggen.manga.domain.usecase.user.profile.UpdateAvatar
import com.spiderbiggen.manga.presentation.testing.FakeImagesRule
import com.spiderbiggen.manga.presentation.testing.FakePushNotificationSettings
import com.spiderbiggen.manga.presentation.ui.main.LocalAppVersion
import com.spiderbiggen.manga.presentation.ui.profile.ProfileNotices
import com.spiderbiggen.manga.presentation.ui.update.UpdateNoticeViewData
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import java.net.URI
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.time.Instant
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

private const val TIMEOUT = 5_000L
private val createdAt = Instant.parse("2026-01-01T00:00:00Z")

@Config(qualifiers = "w411dp-h891dp")
@RunWith(AndroidJUnit4::class)
class ProfileOverviewTest {
    @get:Rule val images = FakeImagesRule()
    @get:Rule val composeTestRule = createComposeRule()

    private val user =
        MutableStateFlow<User?>(
            User(
                id = "id",
                username = "reader",
                avatarUrl = "https://example.com/avatar.jpg",
                email = "reader@example.com",
                createdAt = createdAt,
                updatedAt = createdAt,
            )
        )
    private val calls = CopyOnWriteArrayList<String>()

    @Test
    fun `given a signed in user when shown then the account and its actions are displayed`() {
        setContent()

        listOf(
                "reader",
                "reader@example.com",
                "Not synced yet",
                "Change password",
                "Sign out",
                "What's new",
                "Version 1.2.0",
            )
            .forEach { composeTestRule.onNodeWithText(it).performScrollTo().assertIsDisplayed() }
        composeTestRule.onNodeWithContentDescription("Your avatar").assertExists()
    }

    @Test
    fun `given an earlier synchronization when shown then its time is displayed`() {
        setContent(lastSync = createdAt)

        composeTestRule.waitUntilAtLeastOneExists(
            hasText("Last synced", substring = true),
            TIMEOUT,
        )
    }

    @Test
    fun `given the account when the rows are clicked then each destination is requested`() {
        setContent()

        composeTestRule.onNodeWithText("Change password").performScrollTo().performClick()
        composeTestRule.onNodeWithText("What's new").performScrollTo().performClick()
        composeTestRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(listOf("password", "changelog", "back"), calls.toList())
    }

    @Test
    fun `given the account when sync is clicked then it synchronizes right away`() {
        setContent()

        composeTestRule.onNodeWithText("Sync now").performScrollTo().performClick()

        composeTestRule.waitUntil(TIMEOUT) { "sync true" in calls }
    }

    @Test
    fun `given a running synchronization when shown then it cannot be started again`() {
        // The icon keeps turning while this runs, so the clock never becomes idle on its own.
        composeTestRule.mainClock.autoAdvance = false
        setContent(synchronize = SynchronizeWithRemote { awaitCancellation() })

        composeTestRule.waitUntil(TIMEOUT) {
            composeTestRule.mainClock.advanceTimeByFrame()
            composeTestRule.onAllNodes(hasText("Syncing…")).fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithText("Syncing…").assertIsNotEnabled()
        composeTestRule.onNodeWithText("Favorites and reading progress").assertExists()
    }

    @Test
    fun `given synchronizing fails when shown then the error is displayed`() {
        val error = AppError.Remote.NoConnection()
        setContent(synchronize = SynchronizeWithRemote { error.left() })

        composeTestRule.waitUntilAtLeastOneExists(hasText(FormatAppError()(error)), TIMEOUT)
    }

    @Test
    fun `given the account when signed out then leaving the profile is requested`() {
        setContent(logout = Logout { Unit.right().also { user.value = null } })

        composeTestRule.onNodeWithText("Sign out").performScrollTo().performClick()

        composeTestRule.waitUntil(TIMEOUT) { "signed out" in calls }
        composeTestRule.onNodeWithText("reader").assertDoesNotExist()
    }

    @Test
    fun `given a newer version when shown then the changelog row announces it`() {
        setContent(
            updateNotice = UpdateNoticeViewData.Available("1.3.0", "https://example.com/app.apk")
        )

        composeTestRule
            .onNodeWithText("Version 1.2.0 · 1.3.0 available")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("New").assertExists()
    }

    @Test
    fun `given a picture is picked when editing the avatar then it is uploaded`() {
        setContent(pickedPicture = Uri.parse("content://media/1"))

        composeTestRule.onNodeWithContentDescription("Edit avatar").performClick()

        composeTestRule.waitUntil(TIMEOUT) { "avatar content://media/1" in calls }
    }

    @Test
    fun `given the picker is closed when editing the avatar then nothing is uploaded`() {
        setContent(pickedPicture = null)

        composeTestRule.onNodeWithContentDescription("Edit avatar").performClick()
        composeTestRule.waitForIdle()

        assertEquals(emptyList<String>(), calls.filter { it.startsWith("avatar") })
    }

    @Config(qualifiers = "w1280dp-h800dp")
    @Test
    fun `given a wide window when shown then the account is displayed`() {
        setContent()

        composeTestRule.onNodeWithText("reader").assertIsDisplayed()
    }

    @Config(qualifiers = "w891dp-h411dp")
    @Test
    fun `given a short wide window when shown then the account is displayed`() {
        setContent()

        composeTestRule.onNodeWithText("reader").performScrollTo().assertIsDisplayed()
    }

    private fun setContent(
        synchronize: SynchronizeWithRemote = SynchronizeWithRemote { ignoreInterval ->
            calls += "sync $ignoreInterval"
            Unit.right()
        },
        logout: Logout = Logout { Unit.right() },
        lastSync: Instant? = null,
        updateNotice: UpdateNoticeViewData? = null,
        pickedPicture: Uri? = null,
    ) {
        val viewModel =
            ProfileOverviewViewModel(
                getUser = GetUser { user },
                getLastSynchronizationTime = GetLastSynchronizationTime { flowOf(lastSync) },
                logout = logout,
                updateAvatar =
                    UpdateAvatar { uri: URI ->
                        calls += "avatar $uri"
                        Unit.right()
                    },
                synchronizeWithRemote = synchronize,
                formatAppError = FormatAppError(),
                notices = ProfileNotices(),
                notificationSettings = FakePushNotificationSettings(),
            )
        composeTestRule.setContent {
            CompositionLocalProvider(
                LocalAppVersion provides "1.2.0",
                LocalActivityResultRegistryOwner provides FakePicker(pickedPicture),
            ) {
                InkyTheme {
                    ProfileOverview(
                        viewModel = viewModel,
                        covers = persistentListOf("https://example.com/cover.jpg"),
                        snackbarHostState = remember { SnackbarHostState() },
                        navigation =
                            ProfileNavigationActions(
                                onBack = { calls += "back" },
                                onChangePassword = { calls += "password" },
                                onChangelog = { calls += "changelog" },
                                onSignedOut = { calls += "signed out" },
                            ),
                        updateNotice = updateNotice,
                    )
                }
            }
        }
        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.waitUntil(TIMEOUT) {
            composeTestRule.mainClock.advanceTimeByFrame()
            composeTestRule.onAllNodes(hasText("reader")).fetchSemanticsNodes().isNotEmpty()
        }
        // The synchronization on opening is not what the tests are about.
        calls.removeAll { it == "sync false" }
    }
}

/** Answers the photo picker right away with [picture], as if the user picked it. */
private class FakePicker(private val picture: Uri?) : ActivityResultRegistryOwner {
    override val activityResultRegistry =
        object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(
                requestCode: Int,
                contract: ActivityResultContract<I, O>,
                input: I,
                options: ActivityOptionsCompat?,
            ) {
                val result = if (picture == null) Activity.RESULT_CANCELED else Activity.RESULT_OK
                val _ = dispatchResult(requestCode, result, Intent().setData(picture))
            }
        }
}
