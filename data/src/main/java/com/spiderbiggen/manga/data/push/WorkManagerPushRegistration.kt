package com.spiderbiggen.manga.data.push

import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.spiderbiggen.manga.domain.usecase.push.SchedulePushRegistration
import java.util.concurrent.TimeUnit

private const val UNIQUE_WORK_NAME = "push-registration"
private const val BACKOFF_SECONDS = 30L

internal class WorkManagerPushRegistration(private val workManager: WorkManager) :
    SchedulePushRegistration {

    override fun invoke() {
        val request =
            OneTimeWorkRequestBuilder<PushRegistrationWorker>()
                .setConstraints(
                    Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
                )
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_SECONDS, TimeUnit.SECONDS)
                .build()
        // One queue for adding and removing, so that an older attempt cannot undo a newer one.
        val _ = workManager.enqueueUniqueWork(UNIQUE_WORK_NAME, ExistingWorkPolicy.REPLACE, request)
    }
}
