package com.spiderbiggen.manga.presentation.ui.changelog

import arrow.core.left
import arrow.core.right
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.release.AppRelease
import com.spiderbiggen.manga.domain.model.release.AppReleases
import com.spiderbiggen.manga.domain.usecase.release.GetChangelog
import com.spiderbiggen.manga.presentation.ui.update.FakeAppUpdates
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import kotlin.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChangelogViewModelTest {
    private val updates = FakeAppUpdates()
    private val release =
        AppRelease("1.35.0", Instant.parse("2026-12-04T10:00:00Z"), "u", null, emptyList())

    @Test
    fun `given releases when opened then they are shown and counted as seen`() = test {
        val viewModel =
            ChangelogViewModel(
                { AppReleases(release, false, listOf(release)).right() },
                updates,
                FormatAppError(),
            )

        val state = viewModel.state.first { it !is ChangelogViewState.Loading }
        updates.acknowledged.await()

        assertEquals(
            listOf("1.35.0"),
            (state as ChangelogViewState.Ready).releases.map { it.version },
        )
    }

    @Test
    fun `given a failure when opened then the message is shown until it is retried`() = test {
        var attempts = 0
        val getChangelog = GetChangelog {
            if (attempts++ == 0) AppError.Remote.NoConnection().left()
            else AppReleases(null, false, emptyList()).right()
        }
        val viewModel = ChangelogViewModel(getChangelog, updates, FormatAppError())

        val failed = viewModel.state.first { it is ChangelogViewState.Failed }
        viewModel.load()
        val ready = viewModel.state.first { it is ChangelogViewState.Ready }

        assertEquals(ChangelogViewState.Failed("Couldn't connect to server"), failed)
        assertTrue((ready as ChangelogViewState.Ready).releases.isEmpty())
    }

    private fun test(block: suspend () -> Unit) = runBlocking { withTimeout(5_000) { block() } }
}
