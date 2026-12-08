package com.spiderbiggen.manga.push

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import com.spiderbiggen.manga.data.push.NotificationPermission

/** Covers both the permission and notifications being turned off for the app in Android. */
class AndroidNotificationPermission(private val context: Context) : NotificationPermission {
    override fun isGranted(): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()
}
