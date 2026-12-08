package com.spiderbiggen.manga.presentation.ui.profile.overview

import arrow.core.Either
import arrow.core.left
import arrow.core.right
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.auth.User
import com.spiderbiggen.manga.domain.usecase.auth.Logout
import com.spiderbiggen.manga.domain.usecase.user.GetLastSynchronizationTime
import com.spiderbiggen.manga.domain.usecase.user.GetUser
import com.spiderbiggen.manga.domain.usecase.user.SynchronizeWithRemote
import com.spiderbiggen.manga.domain.usecase.user.profile.UpdateAvatar
import com.spiderbiggen.manga.presentation.testing.FakePushNotificationSettings
import com.spiderbiggen.manga.presentation.ui.profile.ProfileNotices
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import kotlin.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test

private val createdAt = Instant.parse("2026-01-01T00:00:00Z")

private val user =
    User(
        id = "id",
        username = "reader",
        avatarUrl = "avatar",
        email = null,
        createdAt = createdAt,
        updatedAt = createdAt,
    )

class ProfileOverviewViewModelTest {
    @Test
    fun `given a signed in user when the profile opens then it synchronizes if due`() = test {
        val requested = mutableListOf<Boolean>()
        val finish = CompletableDeferred<Unit>()
        val viewModel =
            viewModel(
                SynchronizeWithRemote { ignoreInterval ->
                    requested += ignoreInterval
                    finish.await()
                    Unit.right()
                }
            )

        viewModel.state.first { it.isSynchronizing }
        finish.complete(Unit)
        viewModel.state.first { !it.isSynchronizing }

        assertEquals(listOf(false), requested)
    }

    @Test
    fun `given synchronizing fails before anyone listens then it is still reported`() = test {
        val failure: Either<AppError, Unit> = AppError.Remote.NoConnection().left()
        val finished = CompletableDeferred<Unit>()
        val viewModel =
            viewModel(
                SynchronizeWithRemote {
                    finished.complete(Unit)
                    failure
                }
            )

        val opened = launch { viewModel.state.collect() }
        finished.await()
        val notice = viewModel.snackbarFlow.first()

        assertEquals(FormatAppError()(AppError.Remote.NoConnection()), notice.message)
        opened.cancel()
    }

    @Test
    fun `given notifications are on when turned off then the choice is saved and shown`() = test {
        val settings = FakePushNotificationSettings()
        val viewModel = viewModel(SynchronizeWithRemote { Unit.right() }, settings)

        viewModel.handleNotificationsChange(false)
        viewModel.state.first {
            (it as? ProfileOverviewViewState.Authenticated)?.notificationsEnabled == false
        }

        assertEquals(false, settings.enabled.value)
    }

    @Test
    fun `given the choice cannot be saved when changed then it is reported`() = test {
        val error = AppError.Database.Io(java.io.IOException("disk full"))
        val viewModel =
            viewModel(
                SynchronizeWithRemote { Unit.right() },
                FakePushNotificationSettings(error),
            )

        viewModel.handleNotificationsChange(false)

        assertEquals(FormatAppError()(error), viewModel.snackbarFlow.first().message)
    }

    private val ProfileOverviewViewState.isSynchronizing: Boolean
        get() = (this as? ProfileOverviewViewState.Authenticated)?.isSynchronizing == true

    private fun test(block: suspend kotlinx.coroutines.CoroutineScope.() -> Unit) = runBlocking {
        withTimeout(5_000) { block() }
    }

    private fun viewModel(
        synchronize: SynchronizeWithRemote,
        settings: FakePushNotificationSettings = FakePushNotificationSettings(),
    ) =
        ProfileOverviewViewModel(
            getUser = GetUser { flowOf(user) },
            getLastSynchronizationTime = GetLastSynchronizationTime { flowOf(null) },
            logout = Logout { Unit.right() },
            updateAvatar = UpdateAvatar { Unit.right() },
            synchronizeWithRemote = synchronize,
            formatAppError = FormatAppError(),
            notices = ProfileNotices(),
            notificationSettings = settings,
        )
}
