package com.spiderbiggen.manga.domain.usecase.remote

import com.spiderbiggen.manga.domain.model.AppError

/** How the synchronization with the server is going. */
sealed interface SyncStatus {
    /** Nothing is running, and nothing is known about an earlier run. */
    data object Idle : SyncStatus

    /**
     * A run is waiting to start or busy.
     *
     * @property coreSynced the series and the favorites and read state are stored. The chapters of
     *   the favorite series may still be coming in.
     */
    data class Syncing(val coreSynced: Boolean) : SyncStatus

    /** The last run finished. */
    data object Synced : SyncStatus

    /**
     * The last run failed.
     *
     * @property runId tells the runs apart, so a failure is only reported once.
     */
    data class Failed(val runId: String, val error: AppError) : SyncStatus
}
