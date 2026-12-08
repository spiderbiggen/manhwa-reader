package com.spiderbiggen.manga.push

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.push.NewChaptersPush
import com.spiderbiggen.manga.domain.model.push.PushDestination
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
// A plain application, so that the test does not start Koin and Firebase.
@Config(application = Application::class)
class NewChaptersNotifierTest {
    private val application = ApplicationProvider.getApplicationContext<Application>()
    private val notifications =
        shadowOf(application.getSystemService(NotificationManager::class.java))
    private val notifier = NewChaptersNotifier(application)
    private val push = NewChaptersPush(1, "Solo Leveling", listOf(SeriesId("0198a1")))

    private fun allowNotifications() =
        shadowOf(application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

    private fun shownTexts() =
        notifications.allNotifications.map {
            it.extras.getCharSequence(Notification.EXTRA_TEXT).toString()
        }

    @Test
    fun `given one series when shown then the notification names it`() {
        allowNotifications()

        notifier.show("a", push)

        assertEquals(listOf("New chapters for Solo Leveling"), shownTexts())
    }

    @Test
    fun `given several series when shown then the others are counted`() {
        allowNotifications()

        notifier.show("a", push.copy(seriesCount = 4))

        assertEquals(listOf("Updates for Solo Leveling and 3 more"), shownTexts())
    }

    @Test
    fun `given two messages when shown then neither replaces the other`() {
        allowNotifications()

        notifier.show("a", push)
        notifier.show("b", push)

        assertEquals(2, notifications.allNotifications.size)
    }

    @Test
    fun `given two messages when tapped then each leads to its own destination`() {
        allowNotifications()

        notifier.show("a", push)
        notifier.show("b", push.copy(seriesCount = 2))

        assertEquals(
            setOf(PushDestination.Series(SeriesId("0198a1")), PushDestination.Favorites),
            notifications.allNotifications
                .map { shadowOf(it.contentIntent).savedIntent.pushDestination() }
                .toSet(),
        )
    }

    @Test
    fun `given no permission when shown then nothing is posted`() {
        notifier.show("a", push)

        assertEquals(emptyList<String>(), shownTexts())
    }
}
