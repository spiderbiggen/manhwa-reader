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
import com.spiderbiggen.manga.data.source.remote.PushRegistrationService
import com.spiderbiggen.manga.data.usecase.auth.FakeSessionStore
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

private class RecordingRegistrationService(private val failure: Exception? = null) :
    PushRegistrationService {
    val registered = mutableListOf<String>()

    override suspend fun register(installationId: String, refreshToken: String) {
        failure?.let { throw it }
        registered += installationId
    }

    override suspend fun remove(installationId: String) = error("not used")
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
    fun `given the server accepts the installation when run then it succeeds`() {
        val service = RecordingRegistrationService()

        assertEquals(ListenableWorker.Result.success(), run(service))
        assertEquals(listOf("installation-id"), service.registered)
    }

    @Test
    fun `given there is no connection when run then it is tried again`() {
        val service = RecordingRegistrationService(IOException("offline"))

        assertEquals(ListenableWorker.Result.retry(), run(service))
    }

    private fun run(service: PushRegistrationService): ListenableWorker.Result = runBlocking {
        val update =
            UpdatePushRegistration(
                service,
                FakeSessionStore(),
                FakePushSettings(),
                InstallationIdSource { "installation-id" },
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
