package com.spiderbiggen.manga.domain.usecase.remote

import kotlinx.coroutines.flow.Flow

/** Runs [UpdateStateFromRemote] in the background and reports how it is going. */
interface RemoteSync {
    val status: Flow<SyncStatus>

    /** Starts a run, unless one is already waiting or busy. */
    fun sync()

    /** Starts a run that ignores what is cached, and replaces one that is waiting or busy. */
    fun refresh()
}
