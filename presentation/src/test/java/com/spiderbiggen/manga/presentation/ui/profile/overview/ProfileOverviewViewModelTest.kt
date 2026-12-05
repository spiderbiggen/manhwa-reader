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
import com.spiderbiggen.manga.presentation.ui.profile.ProfileNotices
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import kotlin.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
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
    fun `given synchronizing fails when the profile opens then it is reported`() = test {
        val finish = CompletableDeferred<Unit>()
        val failure: Either<AppError, Unit> = AppError.Remote.NoConnection().left()
        val viewModel =
            viewModel(
                SynchronizeWithRemote {
                    finish.await()
                    failure
                }
            )
        val notice = async(start = CoroutineStart.UNDISPATCHED) { viewModel.snackbarFlow.first() }

        viewModel.state.first { it.isSynchronizing }
        finish.complete(Unit)

        assertEquals(FormatAppError()(AppError.Remote.NoConnection()), notice.await().message)
    }

    private val ProfileOverviewViewState.isSynchronizing: Boolean
        get() = (this as? ProfileOverviewViewState.Authenticated)?.isSynchronizing == true

    private fun test(block: suspend kotlinx.coroutines.CoroutineScope.() -> Unit) = runBlocking {
        withTimeout(5_000) { block() }
    }

    private fun viewModel(synchronize: SynchronizeWithRemote) =
        ProfileOverviewViewModel(
            getUser = GetUser { flowOf(user) },
            getLastSynchronizationTime = GetLastSynchronizationTime { flowOf(null) },
            logout = Logout { Unit.right() },
            updateAvatar = UpdateAvatar { Unit.right() },
            synchronizeWithRemote = synchronize,
            formatAppError = FormatAppError(),
            notices = ProfileNotices(),
        )
}
