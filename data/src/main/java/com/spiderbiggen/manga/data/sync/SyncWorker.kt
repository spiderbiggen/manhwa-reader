package com.spiderbiggen.manga.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.spiderbiggen.manga.domain.usecase.remote.UpdateStateFromRemote

/** Brings the local state up to date with the server. */
internal class SyncWorker(
    context: Context,
    params: WorkerParameters,
    private val updateStateFromRemote: UpdateStateFromRemote,
    private val failures: SyncFailures,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result =
        updateStateFromRemote(
                skipCache = inputData.getBoolean(KEY_SKIP_CACHE, false),
                onCoreSynced = { setProgress(workDataOf(KEY_CORE_SYNCED to true)) },
            )
            .fold(
                ifLeft = {
                    failures.record(id, it)
                    Result.failure()
                },
                ifRight = { Result.success() },
            )

    companion object {
        const val KEY_SKIP_CACHE = "skip_cache"
        const val KEY_CORE_SYNCED = "core_synced"
    }
}
