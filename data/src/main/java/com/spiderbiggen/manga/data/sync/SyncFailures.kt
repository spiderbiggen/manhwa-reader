package com.spiderbiggen.manga.data.sync

import com.spiderbiggen.manga.domain.model.AppError
import java.util.UUID
import java.util.concurrent.atomic.AtomicReference

/**
 * Remembers why the last run failed.
 *
 * WorkManager reports that a run failed, but its output data cannot carry an [AppError]. The worker
 * and the status share a process, so the reason is kept here instead. A failure from before the app
 * was started has no reason, and is not reported.
 */
internal class SyncFailures {
    private val last = AtomicReference<Pair<UUID, AppError>?>(null)

    fun record(runId: UUID, error: AppError) {
        last.set(runId to error)
    }

    fun get(runId: UUID): AppError? = last.get()?.takeIf { (id, _) -> id == runId }?.second
}
