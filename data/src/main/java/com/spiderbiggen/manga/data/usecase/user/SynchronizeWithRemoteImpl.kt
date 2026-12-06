package com.spiderbiggen.manga.data.usecase.user

import arrow.core.Either
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.local.repository.SynchronizationStore
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.usecase.user.SynchronizeWithRemote
import kotlin.time.Clock.System.now
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private val MIN_SYNC_INTERVAL = 5.minutes

class SynchronizeWithRemoteImpl(
    private val authenticationRepository: SynchronizationStore,
    private val synchronizeState: SynchronizeState,
) : SynchronizeWithRemote {

    private val mutex = Mutex()

    override suspend operator fun invoke(ignoreInterval: Boolean): Either<AppError, Unit> =
        synchronize(ignoreInterval).unlessSignedOut(authenticationRepository)

    private suspend fun synchronize(ignoreInterval: Boolean): Either<AppError, Unit> = either {
        if (mutex.isLocked) return@either
        mutex.withLock {
            val authenticationState =
                authenticationRepository.getAuthenticatedState().bind() ?: return@withLock

            val lastSyncTime = authenticationState.synchronizationCursor
            val currentTime = now()
            if (
                !ignoreInterval &&
                    lastSyncTime != null &&
                    currentTime - lastSyncTime < MIN_SYNC_INTERVAL
            ) {
                return@withLock
            }

            synchronizeState(lastSyncTime).bind()
            authenticationRepository.saveLastSynchronizationTime(currentTime).bind()
        }
    }
}
