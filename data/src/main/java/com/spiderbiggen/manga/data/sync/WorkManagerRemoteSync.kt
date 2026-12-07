package com.spiderbiggen.manga.data.sync

import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.usecase.remote.RemoteSync
import com.spiderbiggen.manga.domain.usecase.remote.SyncStatus
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal class WorkManagerRemoteSync(
    private val workManager: WorkManager,
    private val failures: SyncFailures,
) : RemoteSync {

    override val status: Flow<SyncStatus> =
        workManager
            .getWorkInfosForUniqueWorkFlow(UNIQUE_WORK_NAME)
            .map { infos -> infos.toSyncStatus(failures::get) }
            .distinctUntilChanged()

    override fun sync() = enqueue(skipCache = false, policy = ExistingWorkPolicy.KEEP)

    override fun refresh() = enqueue(skipCache = true, policy = ExistingWorkPolicy.REPLACE)

    private fun enqueue(skipCache: Boolean, policy: ExistingWorkPolicy) {
        val request =
            OneTimeWorkRequestBuilder<SyncWorker>()
                // No network constraint: without a connection the run fails and says so, where it
                // would otherwise wait for one without anyone knowing.
                .setConstraints(Constraints.NONE)
                .setInputData(workDataOf(SyncWorker.KEY_SKIP_CACHE to skipCache))
                .build()
        val _ = workManager.enqueueUniqueWork(UNIQUE_WORK_NAME, policy, request)
    }

    private companion object {
        const val UNIQUE_WORK_NAME = "remote-sync"
    }
}

/**
 * The status of the newest run. A cancelled run is what is left of one that was replaced, so it is
 * ignored, and a failure nobody recorded a reason for is from before the app was started.
 */
internal fun List<WorkInfo>.toSyncStatus(failureOf: (UUID) -> AppError?): SyncStatus {
    val active = firstOrNull { !it.state.isFinished }
    val failed = firstOrNull { it.state == WorkInfo.State.FAILED }
    return when {
        active != null ->
            SyncStatus.Syncing(active.progress.getBoolean(SyncWorker.KEY_CORE_SYNCED, false))
        failed != null ->
            failureOf(failed.id)?.let { SyncStatus.Failed(failed.id.toString(), it) }
                ?: SyncStatus.Idle
        any { it.state == WorkInfo.State.SUCCEEDED } -> SyncStatus.Synced
        else -> SyncStatus.Idle
    }
}
