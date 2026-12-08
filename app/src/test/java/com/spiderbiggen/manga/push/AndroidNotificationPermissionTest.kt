package com.spiderbiggen.manga.push

import android.app.Application
import android.app.NotificationManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class AndroidNotificationPermissionTest {
    private val application = ApplicationProvider.getApplicationContext<Application>()
    private val manager = shadowOf(application.getSystemService(NotificationManager::class.java))
    private val permission = AndroidNotificationPermission(application)

    @Test
    fun `given Android allows or blocks notifications then that is reported`() {
        manager.setNotificationsEnabled(true)
        assertTrue(permission.isGranted())

        manager.setNotificationsEnabled(false)
        assertFalse(permission.isGranted())
    }
}
