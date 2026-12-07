package com.spiderbiggen.manga.data.sync

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.spiderbiggen.manga.domain.usecase.remote.UpdateStateFromRemote

/** Creates the workers of the app, which WorkManager cannot do for ones that need arguments. */
class SyncWorkerFactory
internal constructor(
    private val updateStateFromRemote: UpdateStateFromRemote,
    private val failures: SyncFailures,
) : WorkerFactory() {

    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters,
    ): ListenableWorker? =
        if (workerClassName == SyncWorker::class.java.name) {
            SyncWorker(appContext, workerParameters, updateStateFromRemote, failures)
        } else {
            // Falls back to the default factory.
            null
        }
}
