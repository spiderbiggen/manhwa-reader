package com.spiderbiggen.manga.data.push

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import arrow.core.Either
import com.spiderbiggen.manga.domain.model.AppError

/**
 * Runs [UpdatePushRegistration]. It reads the tokens when it runs, so they are never part of the
 * input data, which WorkManager stores unencrypted.
 */
internal class PushRegistrationWorker(
    context: Context,
    params: WorkerParameters,
    private val updatePushRegistration: UpdatePushRegistration,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result =
        updatePushRegistration()
            .onLeft {
                val _ = Log.w("PushRegistration", "failed to update the push registration", it)
            }
            .toWorkResult()
}

/** Tries again later, unless the server said that the installation ID itself is unusable. */
internal fun Either<AppError, Unit>.toWorkResult(): ListenableWorker.Result =
    fold(
        ifLeft = {
            if (it is AppError.Remote.BadRequest) ListenableWorker.Result.failure()
            else ListenableWorker.Result.retry()
        },
        ifRight = { ListenableWorker.Result.success() },
    )
