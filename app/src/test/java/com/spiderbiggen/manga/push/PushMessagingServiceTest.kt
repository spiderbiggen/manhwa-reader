package com.spiderbiggen.manga.push

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.firebase.messaging.RemoteMessage
import com.spiderbiggen.manga.domain.usecase.push.SchedulePushRegistration
import com.spiderbiggen.manga.domain.usecase.push.ShouldShowPush
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class PushMessagingServiceTest {
    private val application = ApplicationProvider.getApplicationContext<Application>()
    private val notifications =
        shadowOf(application.getSystemService(NotificationManager::class.java))
    private var wanted = true
    private var scheduled = 0

    @Before
    fun startDependencyInjection() {
        shadowOf(application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val _ = startKoin {
            androidContext(application)
            modules(
                module {
                    single { ShouldShowPush { wanted } }
                    single { SchedulePushRegistration { scheduled++ } }
                }
            )
        }
    }

    @After
    fun stopDependencyInjection() {
        stopKoin()
    }

    @Test
    fun `given a new chapters message when received then it is shown`() {
        receive("new_chapters")

        assertEquals(1, notifications.allNotifications.size)
    }

    @Test
    fun `given another type of message when received then nothing is shown`() {
        receive("announcement")

        assertEquals(0, notifications.allNotifications.size)
    }

    @Test
    fun `given notifications are unwanted when received then nothing is shown`() {
        wanted = false

        receive("new_chapters")

        assertEquals(0, notifications.allNotifications.size)
    }

    @Test
    fun `given FCM registered the app then the registration is updated`() {
        service().onRegistered("installation-id")

        assertEquals(1, scheduled)
    }

    private fun service() = Robolectric.setupService(PushMessagingService::class.java)

    private fun receive(type: String) {
        val data =
            mapOf(
                "type" to type,
                "series_count" to "1",
                "title" to "Solo Leveling",
                "series_ids" to """["0198a1"]""",
            )
        service()
            .onMessageReceived(
                RemoteMessage.Builder("sender").setMessageId("a").setData(data).build()
            )
    }
}
