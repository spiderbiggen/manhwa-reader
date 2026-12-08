package com.spiderbiggen.manga.data.push

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.ListenableWorker
import androidx.work.NetworkType
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import arrow.core.Either
import arrow.core.right
import com.spiderbiggen.manga.data.source.remote.PushTokenService
import com.spiderbiggen.manga.data.usecase.auth.FakeSessionStore
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.usecase.push.PushNotificationSettings
import java.io.IOException
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

private class RecordingPushTokenService(private val failure: Exception? = null) : PushTokenService {
    val registered = mutableListOf<String>()

    override suspend fun register(token: String, refreshToken: String) {
        failure?.let { throw it }
        registered += token
    }

    override suspend fun remove(token: String) = error("not used")
}

private object NotificationsOn : PushNotificationSettings {
    override val enabled = flowOf(true)

    override suspend fun setEnabled(enabled: Boolean): Either<AppError, Unit> = Unit.right()
}

@RunWith(AndroidJUnit4::class)
class PushRegistrationWorkerTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun `given it is scheduled twice then one run waits for a connection`() {
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        val workManager = WorkManager.getInstance(context)
        val schedule = WorkManagerPushRegistration(workManager)

        schedule()
        schedule()

        val pending =
            workManager.getWorkInfosForUniqueWork("push-registration").get().filter {
                !it.state.isFinished
            }
        assertEquals(listOf(WorkInfo.State.ENQUEUED), pending.map { it.state })
        assertEquals(NetworkType.CONNECTED, pending.single().constraints.requiredNetworkType)
    }

    @Test
    fun `given the server accepts the token when run then it succeeds`() {
        val service = RecordingPushTokenService()

        assertEquals(ListenableWorker.Result.success(), run(service))
        assertEquals(listOf("push-token"), service.registered)
    }

    @Test
    fun `given there is no connection when run then it is tried again`() {
        val service = RecordingPushTokenService(IOException("offline"))

        assertEquals(ListenableWorker.Result.retry(), run(service))
    }

    private fun run(service: PushTokenService): ListenableWorker.Result = runBlocking {
        val update =
            UpdatePushRegistration(
                service,
                FakeSessionStore(),
                NotificationsOn,
                PushTokenSource { "push-token" },
                NotificationPermission { true },
            )
        val factory =
            object : WorkerFactory() {
                override fun createWorker(
                    appContext: Context,
                    workerClassName: String,
                    workerParameters: WorkerParameters,
                ): ListenableWorker = PushRegistrationWorker(appContext, workerParameters, update)
            }
        TestListenableWorkerBuilder<PushRegistrationWorker>(context)
            .setWorkerFactory(factory)
            .build()
            .doWork()
    }
}
