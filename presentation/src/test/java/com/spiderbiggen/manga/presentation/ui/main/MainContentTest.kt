package com.spiderbiggen.manga.presentation.ui.main

import android.Manifest
import android.graphics.Color
import android.provider.Settings
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.core.app.ActivityOptionsCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import arrow.core.left
import arrow.core.right
import coil3.ColorImage
import coil3.ImageLoader
import coil3.annotation.ExperimentalCoilApi
import coil3.test.FakeImageLoaderEngine
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.auth.User
import com.spiderbiggen.manga.domain.model.chapter.Chapter
import com.spiderbiggen.manga.domain.model.chapter.ChapterForOverview
import com.spiderbiggen.manga.domain.model.chapter.SurroundingChapters
import com.spiderbiggen.manga.domain.model.home.HomeShelves
import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.push.PushDestination
import com.spiderbiggen.manga.domain.model.release.AppReleases
import com.spiderbiggen.manga.domain.model.release.UpdateNotice
import com.spiderbiggen.manga.domain.model.series.Series
import com.spiderbiggen.manga.domain.model.series.SeriesFilter
import com.spiderbiggen.manga.domain.model.series.SeriesForOverview
import com.spiderbiggen.manga.domain.model.series.SeriesWithFavorite
import com.spiderbiggen.manga.domain.usecase.auth.ChangePassword
import com.spiderbiggen.manga.domain.usecase.auth.Login
import com.spiderbiggen.manga.domain.usecase.auth.Logout
import com.spiderbiggen.manga.domain.usecase.auth.Register
import com.spiderbiggen.manga.domain.usecase.auth.SessionEndNotice
import com.spiderbiggen.manga.domain.usecase.chapter.GetChapter
import com.spiderbiggen.manga.domain.usecase.chapter.GetChapterImages
import com.spiderbiggen.manga.domain.usecase.chapter.GetOverviewChapters
import com.spiderbiggen.manga.domain.usecase.chapter.GetSurroundingChapters
import com.spiderbiggen.manga.domain.usecase.favorite.IsFavoriteFlow
import com.spiderbiggen.manga.domain.usecase.favorite.ToggleFavorite
import com.spiderbiggen.manga.domain.usecase.home.GetHomeShelves
import com.spiderbiggen.manga.domain.usecase.push.PushNotificationSettings
import com.spiderbiggen.manga.domain.usecase.push.SchedulePushRegistration
import com.spiderbiggen.manga.domain.usecase.read.SetRead
import com.spiderbiggen.manga.domain.usecase.read.SetReadUpToChapter
import com.spiderbiggen.manga.domain.usecase.release.AppUpdates
import com.spiderbiggen.manga.domain.usecase.release.GetChangelog
import com.spiderbiggen.manga.domain.usecase.remote.RemoteSync
import com.spiderbiggen.manga.domain.usecase.remote.SyncStatus
import com.spiderbiggen.manga.domain.usecase.remote.UpdateChaptersFromRemote
import com.spiderbiggen.manga.domain.usecase.series.GetOverviewSeries
import com.spiderbiggen.manga.domain.usecase.series.GetSeries
import com.spiderbiggen.manga.domain.usecase.series.SeriesFilterSettings
import com.spiderbiggen.manga.domain.usecase.user.GetLastSynchronizationTime
import com.spiderbiggen.manga.domain.usecase.user.GetUser
import com.spiderbiggen.manga.domain.usecase.user.SynchronizeWithRemote
import com.spiderbiggen.manga.domain.usecase.user.profile.UpdateAvatar
import com.spiderbiggen.manga.presentation.di.presentationModule
import com.spiderbiggen.manga.presentation.image.ChapterImageLoaderQualifier
import com.spiderbiggen.manga.presentation.testing.FakeImagesRule
import com.spiderbiggen.manga.presentation.testing.FakePushNotificationSettings
import com.spiderbiggen.manga.presentation.ui.library.FakeFilterSettings
import com.spiderbiggen.manga.presentation.ui.update.FakeAppUpdates
import kotlin.time.Instant
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

private const val TIMEOUT = 5_000L
private val time = Instant.fromEpochSeconds(0)
private val signedInUser = User("id", "reader", "https://example.com/a.jpg", null, time, time)

/** Drives the whole app on fake data, to check that the destinations lead to each other. */
@Config(qualifiers = "w411dp-h891dp")
@RunWith(AndroidJUnit4::class)
class MainContentTest {
    @get:Rule val images = FakeImagesRule()
    @get:Rule val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val user = MutableStateFlow<User?>(null)
    private val updates = FakeAppUpdates()
    private val sessionEnd = FakeSessionEndNotice()
    private val filters = FakeFilterSettings()
    private val notificationSettings = FakePushNotificationSettings()
    private val tappedNotifications = Channel<PushDestination>(Channel.BUFFERED)
    private var registrations = 0
    private var overviews = listOf(overview)

    // Stands in for Android's permission prompt, which answers with this.
    private var permissionResult = false
    private val permissionPrompt =
        object : ActivityResultRegistryOwner {
            override val activityResultRegistry =
                object : ActivityResultRegistry() {
                    override fun <I, O> onLaunch(
                        requestCode: Int,
                        contract: ActivityResultContract<I, O>,
                        input: I,
                        options: ActivityOptionsCompat?,
                    ) {
                        @Suppress("UNCHECKED_CAST")
                        val _ = dispatchResult(requestCode, permissionResult as O)
                    }
                }
        }

    // Allowed unless a test is about asking for it.
    @Before
    fun allowNotifications() {
        shadowOf(composeTestRule.activity.application)
            .grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
    }

    @After
    fun stopDependencyInjection() {
        stopKoin()
    }

    @Test
    fun `given the library when reading a series then back returns step by step`() {
        start()

        click("Library")
        waitFor("Tower of God")
        click("Tower of God")
        waitFor("Start with chapter 1", useUnmergedTree = true)
        composeTestRule
            .onNodeWithText("Start with chapter 1", useUnmergedTree = true)
            .performClick()
        waitFor("Chapter Finished")

        back("Chapter Finished")
        back("Start with chapter 1")
        composeTestRule.onNodeWithText("Tower of God").assertExists()
        composeTestRule.onNode(hasText("Library") and hasClickAction()).assertIsSelected()
    }

    @Test
    fun `given the library is scrolled to its end when a series opens then the list stays put`() {
        overviews =
            List(30) {
                overview.copy(series = series.copy(id = SeriesId("$it"), title = "Series $it"))
            }
        start()
        click("Library")
        waitFor("Series 0")
        composeTestRule.onNode(hasScrollToIndexAction()).performScrollToIndex(29)
        composeTestRule.onNode(hasScrollToIndexAction()).performTouchInput { swipeUp() }
        composeTestRule.waitForIdle()
        val last = composeTestRule.onNodeWithText("Series 29")
        val before = last.fetchSemanticsNode().positionInRoot.y
        val barTop =
            composeTestRule
                .onNode(hasText("Library") and hasClickAction())
                .fetchSemanticsNode()
                .boundsInRoot
                .top
        assertTrue(last.fetchSemanticsNode().boundsInRoot.bottom <= barTop)

        composeTestRule.mainClock.autoAdvance = false
        last.performClick()
        repeat(8) {
            composeTestRule.mainClock.advanceTimeByFrame()
            assertEquals(before, last.fetchSemanticsNode().positionInRoot.y, 0.5f)
        }
        composeTestRule.mainClock.autoAdvance = true
        waitFor("Start with chapter 1", useUnmergedTree = true)
    }

    @Test
    fun `given a keyboard when moving down the library then the focus stays visible and reaches the bar`() {
        overviews =
            List(30) {
                overview.copy(series = series.copy(id = SeriesId("$it"), title = "Series $it"))
            }
        start(inputMode = InputMode.Keyboard)
        val libraryTab = composeTestRule.onNode(hasText("Library") and hasClickAction())
        libraryTab.performSemanticsAction(SemanticsActions.OnClick)
        waitFor("Series 0")
        val barTop = libraryTab.fetchSemanticsNode().boundsInRoot.top
        composeTestRule
            .onNodeWithText("Series 0")
            .performSemanticsAction(SemanticsActions.RequestFocus)
        composeTestRule.onNodeWithText("Series 0").assertIsFocused()

        // The grid has three columns, so this ends in the last row.
        for (index in 3..27 step 3) {
            pressDown()
            val card = composeTestRule.onNodeWithText("Series $index").assertIsFocused()
            val node = card.fetchSemanticsNode()
            assertTrue(node.positionInRoot.y + node.size.height <= barTop)
        }
        pressDown()

        composeTestRule.onNode(hasText("Home") and hasClickAction()).assertIsFocused()
    }

    @Test
    fun `given an update notice when the changelog is opened then back returns to the tab`() {
        updates.state.value = UpdateNotice.Updated("1.2.0")
        start()

        click("Library")
        waitFor("See what's new")
        click("See what's new")
        waitFor("Nothing to tell yet.")
        composeTestRule.onNodeWithContentDescription("Back").performClick()

        waitFor("See what's new")
    }

    @Test
    fun `given nobody is signed in when the profile is opened then signing in is shown`() {
        start()

        composeTestRule.onNodeWithContentDescription("Profile").performClick()
        waitFor("Welcome back")
        composeTestRule.onNodeWithContentDescription("Back").performClick()

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Welcome back").assertDoesNotExist()
        composeTestRule.onNode(hasText("Home") and hasClickAction()).assertIsSelected()
    }

    @Test
    fun `given a signed in user when leaving the profile pages then they lead back to it`() {
        user.value = signedInUser
        start()

        composeTestRule.onNodeWithContentDescription("Profile").performClick()
        waitFor("Change password")
        composeTestRule.onNodeWithText("Change password").performScrollTo().performClick()
        waitFor("Current password")
        composeTestRule.onNodeWithContentDescription("Back").performClick()
        waitFor("Sign out")

        composeTestRule.onNodeWithText("What's new").performScrollTo().performClick()
        waitFor("Nothing to tell yet.")
        composeTestRule.onNodeWithContentDescription("Back").performClick()
        waitFor("Sign out")

        composeTestRule.onNodeWithText("Sign out").performScrollTo().performClick()
        waitFor("Welcome back")
    }

    @Test
    fun `given the server ends the session when on home then signing in is offered`() {
        start()

        sessionEnd.isPending.value = true

        waitFor("You've been signed out. Sign in again to keep syncing.")
        click("Sign in")
        waitFor("Your session ended. Please sign in again.")
    }

    @Test
    fun `given a tapped notification of one series then its chapters open on top of home`() {
        val _ = tappedNotifications.trySend(PushDestination.Series(SeriesId("series")))
        start()

        waitFor("Start with chapter 1", useUnmergedTree = true)
        back("Start with chapter 1")

        composeTestRule.onNode(hasText("Home") and hasClickAction()).assertIsSelected()
    }

    @Test
    fun `given a tapped notification of several series then the favorites are shown`() {
        start()

        val _ = tappedNotifications.trySend(PushDestination.Favorites)

        composeTestRule.waitUntil(TIMEOUT) {
            runBlocking { SeriesFilter.Favorites in filters.active.first() }
        }
        composeTestRule.onNode(hasText("Library") and hasClickAction()).assertIsSelected()
    }

    @Test
    fun `given a signed in user when notifications are turned off then it is saved`() {
        user.value = signedInUser
        start()

        composeTestRule.onNodeWithContentDescription("Profile").performClick()
        waitFor("New chapter notifications")
        composeTestRule
            .onNodeWithText("New chapter notifications")
            .performScrollTo()
            .assertIsOn()
            .performClick()

        composeTestRule.waitUntil(TIMEOUT) { !notificationSettings.enabled.value }
        composeTestRule.onNodeWithText("New chapter notifications").assertIsOff()
        assertEquals(false, notificationSettings.enabled.value)
    }

    @Test
    fun `given notifications are not allowed yet when declined then they are turned off`() {
        shadowOf(composeTestRule.activity.application)
            .denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        user.value = signedInUser
        start()

        waitFor("Know when new chapters are out")
        click("Not now")

        composeTestRule.waitUntil(TIMEOUT) { !notificationSettings.enabled.value }
        composeTestRule.onNodeWithText("Know when new chapters are out").assertDoesNotExist()
    }

    @Test
    fun `given notifications are allowed from the dialog then the installation registers again`() {
        permissionResult = true
        askForNotifications()

        click("Allow")

        composeTestRule.waitUntil(TIMEOUT) { registrations == 1 }
        assertEquals(true, notificationSettings.enabled.value)
    }

    @Test
    fun `given the first prompt is not allowed then notifications are turned off and no more`() {
        askForNotifications()

        click("Allow")

        composeTestRule.waitUntil(TIMEOUT) { !notificationSettings.enabled.value }
        assertEquals(true, notificationSettings.permissionRefused.value)
        assertNull(shadowOf(composeTestRule.activity.application).nextStartedActivity)
    }

    @Test
    fun `given Android no longer asks then its notification settings open`() {
        notificationSettings.permissionRefused.value = true
        askForNotifications()

        click("Allow")

        assertEquals(
            Settings.ACTION_APP_NOTIFICATION_SETTINGS,
            shadowOf(composeTestRule.activity.application).nextStartedActivity?.action,
        )
    }

    private fun askForNotifications() {
        shadowOf(composeTestRule.activity.application)
            .denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        user.value = signedInUser
        start()
        waitFor("Know when new chapters are out")
    }

    // Goes through the window, because the view moves the focus and not the compose root.
    private fun pressDown() {
        composeTestRule.runOnUiThread {
            val window = composeTestRule.activity.window.decorView
            for (action in listOf(KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP)) {
                val _ = window.dispatchKeyEvent(KeyEvent(action, KeyEvent.KEYCODE_DPAD_DOWN))
            }
        }
        composeTestRule.waitForIdle()
    }

    private fun click(text: String) {
        composeTestRule.onNodeWithText(text).performClick()
        composeTestRule.waitForIdle()
    }

    private fun back(leaving: String) {
        composeTestRule.runOnUiThread {
            composeTestRule.activity.onBackPressedDispatcher.onBackPressed()
        }
        composeTestRule.waitUntil(TIMEOUT) {
            composeTestRule
                .onAllNodes(hasText(leaving), useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isEmpty()
        }
    }

    private fun waitFor(text: String, useUnmergedTree: Boolean = false) {
        composeTestRule.waitUntil(TIMEOUT) {
            composeTestRule
                .onAllNodes(hasText(text), useUnmergedTree)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
    }

    @OptIn(ExperimentalCoilApi::class)
    private fun start(inputMode: InputMode = InputMode.Touch) {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val loader =
            ImageLoader.Builder(context)
                .components {
                    add(
                        FakeImageLoaderEngine.Builder()
                            .default(ColorImage(Color.GRAY, width = 100, height = 100))
                            .build()
                    )
                }
                .build()
        val _ = startKoin {
            androidContext(context)
            modules(
                presentationModule,
                accountUseCases(),
                appUseCases(),
                seriesUseCases(),
                chapterUseCases(),
                module { single<ImageLoader>(ChapterImageLoaderQualifier) { loader } },
            )
        }
        val tapped = tappedNotifications.receiveAsFlow()
        composeTestRule.setContent {
            CompositionLocalProvider(
                LocalActivityResultRegistryOwner provides permissionPrompt,
                LocalInputModeManager provides FixedInputMode(inputMode),
            ) {
                MainContent(tapped)
            }
        }
        composeTestRule.waitForIdle()
    }

    private fun accountUseCases() = module {
        single<GetUser> { GetUser { user } }
        single<SynchronizeWithRemote> { SynchronizeWithRemote { Unit.right() } }
        single<GetLastSynchronizationTime> { GetLastSynchronizationTime { flowOf(null) } }
        single<Login> { Login { _, _, _ -> AppError.Auth.Unauthorized().left() } }
        single<Register> { Register { _, _, _ -> AppError.Auth.Unauthorized().left() } }
        single<Logout> { Logout { Unit.right().also { user.value = null } } }
        single<UpdateAvatar> { UpdateAvatar { Unit.right() } }
        single<ChangePassword> { ChangePassword { _, _ -> Unit.right() } }
        single<SessionEndNotice> { sessionEnd }
        single<PushNotificationSettings> { notificationSettings }
        single { SchedulePushRegistration { registrations++ } }
    }

    private fun appUseCases() = module {
        single<RemoteSync> { IdleRemoteSync() }
        single<AppUpdates> { updates }
        single<GetChangelog> {
            GetChangelog {
                AppReleases(latest = null, updateAvailable = false, releases = persistentListOf())
                    .right()
            }
        }
    }

    private fun seriesUseCases() = module {
        single<GetHomeShelves> { GetHomeShelves { flowOf(emptyShelves) } }
        single<SeriesFilterSettings> { filters }
        single<GetOverviewSeries> { GetOverviewSeries { flowOf(overviews) } }
        single<GetSeries> { GetSeries { flowOf(SeriesWithFavorite(series, isFavorite = false)) } }
        single<IsFavoriteFlow> { IsFavoriteFlow { flowOf(false) } }
        single<ToggleFavorite> { ToggleFavorite { true.right() } }
    }

    private fun chapterUseCases() = module {
        single<GetOverviewChapters> { GetOverviewChapters { flowOf(listOf(chapter)) } }
        single<UpdateChaptersFromRemote> { UpdateChaptersFromRemote { _, _ -> Unit.right() } }
        single<GetChapter> { GetChapter { flowOf(chapter) } }
        single<GetChapterImages> { GetChapterImages { persistentListOf("page").right() } }
        single<GetSurroundingChapters> { GetSurroundingChapters { SurroundingChapters().right() } }
        single<SetRead> { SetRead { _, _ -> Unit.right() } }
        single<SetReadUpToChapter> { SetReadUpToChapter { Unit.right() } }
    }
}

private val series =
    Series(
        sources = persistentListOf("Asura"),
        id = SeriesId("series"),
        title = "Tower of God",
        coverImage = "https://example.com/cover.jpg",
        dominantColor = null,
        description = null,
        status = "Ongoing",
        updatedAt = time,
    )

private val chapter =
    ChapterForOverview(
        Chapter(id = ChapterId("chapter"), index = 1u, title = null, updatedAt = time),
        isRead = false,
    )

private val overview =
    SeriesForOverview(
        series = series,
        isFavorite = false,
        isRead = false,
        lastChapterId = chapter.chapter.id,
        readChapterCount = 0,
        totalChapterCount = 1,
    )

private val emptyShelves =
    HomeShelves(
        hero = null,
        topPicks = persistentListOf(),
        continueReading = persistentListOf(),
        becauseYouRead = null,
        topRatedByGenre = persistentListOf(),
        backFromHiatus = persistentListOf(),
    )

/** Robolectric stays in touch mode, in which buttons and cards can not be focused. */
private class FixedInputMode(override val inputMode: InputMode) : InputModeManager {
    override fun requestInputMode(inputMode: InputMode): Boolean = inputMode == this.inputMode
}

private class IdleRemoteSync : RemoteSync {
    override val status: Flow<SyncStatus>
        get() = flowOf(SyncStatus.Idle)

    override fun sync() = Unit

    override fun refresh() = Unit
}
