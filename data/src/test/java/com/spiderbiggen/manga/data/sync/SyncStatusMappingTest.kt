package com.spiderbiggen.manga.data.sync

import androidx.work.Data
import androidx.work.WorkInfo
import androidx.work.workDataOf
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.usecase.remote.SyncStatus
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Test

class SyncStatusMappingTest {

    private val error = AppError.Remote.NoConnection()

    @Test
    fun `given no work when mapped then the status is idle`() {
        assertEquals(SyncStatus.Idle, emptyList<WorkInfo>().toSyncStatus { null })
    }

    @Test
    fun `given work that is waiting when mapped then it is syncing without the core`() {
        val status = listOf(info(WorkInfo.State.ENQUEUED)).toSyncStatus { null }

        assertEquals(SyncStatus.Syncing(coreSynced = false), status)
    }

    @Test
    fun `given work that reported its core when mapped then the core is synced`() {
        val running =
            info(
                WorkInfo.State.RUNNING,
                progress = workDataOf(SyncWorker.KEY_CORE_SYNCED to true),
            )

        assertEquals(SyncStatus.Syncing(coreSynced = true), listOf(running).toSyncStatus { null })
    }

    @Test
    fun `given finished work when mapped then it is synced`() {
        assertEquals(
            SyncStatus.Synced,
            listOf(info(WorkInfo.State.SUCCEEDED)).toSyncStatus { null },
        )
    }

    @Test
    fun `given a failure with a reason when mapped then the reason is passed on`() {
        val failed = info(WorkInfo.State.FAILED)

        val status = listOf(failed).toSyncStatus { if (it == failed.id) error else null }

        assertEquals(SyncStatus.Failed(failed.id.toString(), error), status)
    }

    @Test
    fun `given a failure from an earlier start when mapped then it is not reported`() {
        assertEquals(SyncStatus.Idle, listOf(info(WorkInfo.State.FAILED)).toSyncStatus { null })
    }

    @Test
    fun `given a replaced run and a new one when mapped then the new one counts`() {
        val status =
            listOf(info(WorkInfo.State.CANCELLED), info(WorkInfo.State.RUNNING)).toSyncStatus {
                null
            }

        assertEquals(SyncStatus.Syncing(coreSynced = false), status)
    }

    @Test
    fun `given only a replaced run when mapped then the status is idle`() {
        assertEquals(SyncStatus.Idle, listOf(info(WorkInfo.State.CANCELLED)).toSyncStatus { null })
    }

    private fun info(state: WorkInfo.State, progress: Data = Data.EMPTY) =
        WorkInfo(id = UUID.randomUUID(), state = state, tags = emptySet(), progress = progress)
}
