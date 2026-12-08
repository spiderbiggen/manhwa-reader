package com.spiderbiggen.manga.presentation.ui.update

import arrow.core.Either
import arrow.core.right
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.release.UpdateNotice
import com.spiderbiggen.manga.domain.usecase.release.AppUpdates
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test

class UpdateNoticeViewModelTest {
    private val updates = FakeAppUpdates()

    @Test
    fun `given the screen opens then the server is asked for a newer version`() = test {
        val _ = UpdateNoticeViewModel(updates)

        updates.checked.await()
    }

    @Test
    fun `given an available update then the download prefers the apk`() = test {
        updates.state.value =
            UpdateNotice.Available("1.35.0", "https://example.com/r", "https://example.com/a")
        val viewModel = UpdateNoticeViewModel(updates)

        assertEquals(
            UpdateNoticeViewData.Available("1.35.0", "https://example.com/a"),
            viewModel.notice.first { it != null },
        )
    }

    @Test
    fun `given an update without apk then the release page is used`() {
        assertEquals(
            UpdateNoticeViewData.Available("1.35.0", "https://example.com/r"),
            UpdateNotice.Available("1.35.0", "https://example.com/r", null).toViewData(),
        )
    }

    @Test
    fun `given an updated app then the notice names the installed version`() {
        assertEquals(
            UpdateNoticeViewData.Updated("1.35.0"),
            UpdateNotice.Updated("1.35.0").toViewData(),
        )
    }

    @Test
    fun `given an available update when dismissed then the update is dismissed`() = test {
        updates.state.value = UpdateNotice.Available("1.35.0", "u", null)
        val viewModel = UpdateNoticeViewModel(updates)
        viewModel.notice.first { it != null }

        viewModel.dismiss()

        updates.dismissed.await()
    }

    @Test
    fun `given an updated app when dismissed then the changes count as seen`() = test {
        updates.state.value = UpdateNotice.Updated("1.35.0")
        val viewModel = UpdateNoticeViewModel(updates)
        viewModel.notice.first { it != null }

        viewModel.dismiss()

        updates.acknowledged.await()
    }

    private fun test(block: suspend () -> Unit) = runBlocking { withTimeout(5_000) { block() } }
}

internal class FakeAppUpdates : AppUpdates {
    val state = MutableStateFlow<UpdateNotice?>(null)
    val checked = CompletableDeferred<Unit>()
    val dismissed = CompletableDeferred<Unit>()
    val acknowledged = CompletableDeferred<Unit>()

    override val notice: Flow<UpdateNotice?>
        get() = state

    override suspend fun check(): Either<AppError, Unit> =
        Unit.right().also { checked.complete(Unit) }

    override suspend fun dismiss(): Either<AppError, Unit> =
        Unit.right().also { dismissed.complete(Unit) }

    override suspend fun acknowledge(): Either<AppError, Unit> =
        Unit.right().also { acknowledged.complete(Unit) }
}
