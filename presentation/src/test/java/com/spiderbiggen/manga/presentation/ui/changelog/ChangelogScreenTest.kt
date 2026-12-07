package com.spiderbiggen.manga.presentation.ui.changelog

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import arrow.core.right
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.domain.model.release.AppReleases
import com.spiderbiggen.manga.domain.model.release.ChangeKind
import com.spiderbiggen.manga.domain.usecase.release.GetChangelog
import com.spiderbiggen.manga.presentation.ui.main.LocalAppVersion
import com.spiderbiggen.manga.presentation.ui.update.FakeAppUpdates
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@Config(qualifiers = "w411dp-h891dp")
@RunWith(AndroidJUnit4::class)
class ChangelogScreenTest {
    @get:Rule val composeTestRule = createComposeRule()

    private val openedUris = mutableListOf<String>()

    @Test
    fun `given the changelog is loading when shown then a progress indicator is displayed`() {
        setContent(ChangelogViewState.Loading)

        composeTestRule
            .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate))
            .assertIsDisplayed()
    }

    @Test
    fun `given loading failed when retry is clicked then retry is requested`() {
        var retries = 0
        setContent(ChangelogViewState.Failed("No connection"), onRetryClick = { retries++ })

        composeTestRule.onNodeWithText("No connection").assertIsDisplayed()
        composeTestRule.onNodeWithText("Try again").performClick()

        assertEquals(1, retries)
    }

    @Test
    fun `given releases when shown then their changes are listed by kind`() {
        setContent(
            ready(
                release(
                    "1.2.0",
                    ChangeKind.Feature to "Shelves on the home screen",
                    ChangeKind.Fix to "Covers no longer flicker",
                    ChangeKind.Performance to "Faster chapter list",
                )
            )
        )

        listOf(
                "1.2.0",
                "date of 1.2.0",
                "New features",
                "Shelves on the home screen",
                "Bug fixes",
                "Covers no longer flicker",
                "Performance",
                "Faster chapter list",
            )
            .forEach { composeTestRule.onNodeWithText(it).assertIsDisplayed() }
    }

    @Test
    fun `given the installed release when shown then it is marked as installed`() {
        setContent(ready(release("1.2.0")), installedVersion = "1.2.0")

        composeTestRule.onNodeWithText("Installed").assertIsDisplayed()
    }

    @Test
    fun `given only other releases when shown then none is marked as installed`() {
        setContent(ready(release("1.2.0")), installedVersion = "1.1.0")

        composeTestRule.onNodeWithText("Installed").assertDoesNotExist()
        composeTestRule.onNodeWithText("Download", substring = true).assertDoesNotExist()
    }

    @Test
    fun `given no releases when shown then the empty message is displayed`() {
        setContent(ready())

        composeTestRule.onNodeWithText("Nothing to tell yet.").assertIsDisplayed()
    }

    @Test
    fun `given a newer version when download is clicked then its link is opened`() {
        setContent(ready(update = UpdateViewData("1.3.0", "https://example.com/app.apk")))

        composeTestRule.onNodeWithText("Download 1.3.0").performClick()

        assertEquals(listOf("https://example.com/app.apk"), openedUris)
    }

    @Test
    fun `given the top bar when back is clicked then going back is requested`() {
        var back = 0
        setContent(ChangelogViewState.Loading, onBackClick = { back++ })

        composeTestRule.onNodeWithText("What's new").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(1, back)
    }

    @Test
    fun `given a view model when shown then the changelog is loaded`() {
        val viewModel =
            ChangelogViewModel(
                getChangelog =
                    GetChangelog {
                        AppReleases(
                                releases = persistentListOf(),
                                latest = null,
                                updateAvailable = false,
                            )
                            .right()
                    },
                appUpdates = FakeAppUpdates(),
                formatAppError = FormatAppError(),
            )
        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppVersion provides "1.2.0-debug (3)") {
                InkyTheme { ChangelogScreen(viewModel = viewModel, onBackClick = {}) }
            }
        }

        composeTestRule.waitUntilAtLeastOneExists(
            hasText("Nothing to tell yet."),
            timeoutMillis = 5_000,
        )
    }

    private fun release(version: String, vararg changes: Pair<ChangeKind, String>) =
        ReleaseViewData(
            version = version,
            date = "date of $version",
            groups =
                changes
                    .map { (kind, summary) ->
                        ChangeGroupViewData(kind, persistentListOf(summary))
                    }
                    .toImmutableList(),
        )

    private fun ready(vararg releases: ReleaseViewData, update: UpdateViewData? = null) =
        ChangelogViewState.Ready(releases.toList().toImmutableList(), update)

    private fun setContent(
        state: ChangelogViewState,
        installedVersion: String = "1.0.0",
        onBackClick: () -> Unit = {},
        onRetryClick: () -> Unit = {},
    ) {
        val uriHandler =
            object : UriHandler {
                override fun openUri(uri: String) {
                    openedUris += uri
                }
            }
        composeTestRule.setContent {
            CompositionLocalProvider(LocalUriHandler provides uriHandler) {
                InkyTheme {
                    ChangelogScreen(
                        state = state,
                        installedVersion = installedVersion,
                        onBackClick = onBackClick,
                        onRetryClick = onRetryClick,
                    )
                }
            }
        }
    }
}
