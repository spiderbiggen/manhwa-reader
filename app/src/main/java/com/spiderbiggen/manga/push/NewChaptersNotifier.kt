package com.spiderbiggen.manga.push

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.spiderbiggen.manga.MainActivity
import com.spiderbiggen.manga.R
import com.spiderbiggen.manga.domain.model.push.NewChaptersPush
import com.spiderbiggen.manga.domain.model.push.PushDestination
import com.spiderbiggen.manga.domain.model.push.destination

private const val CHANNEL_ID = "new-chapters"

/** Shows one notification for each push message, next to the earlier ones. */
class NewChaptersNotifier(private val context: Context) {

    fun show(messageId: String, push: NewChaptersPush) {
        // Checked in place, as lint does not follow the check into another function.
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val manager = NotificationManagerCompat.from(context)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_new_chapters),
                NotificationManager.IMPORTANCE_DEFAULT,
            )
        )
        val text = text(push)
        val notification =
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(context.getString(R.string.notification_channel_new_chapters))
                // Long series titles wrap when the notification is expanded.
                .setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setContentIntent(open(messageId, push.destination))
                .setAutoCancel(true)
                .build()
        // The tag keeps messages apart, so a newer one does not replace an earlier one.
        manager.notify(messageId, 0, notification)
    }

    private fun text(push: NewChaptersPush): String {
        val more = push.seriesCount - 1
        return if (more == 0) {
            context.getString(R.string.notification_new_chapters, push.title)
        } else {
            context.resources.getQuantityString(
                R.plurals.notification_new_chapters_more,
                more,
                push.title,
                more,
            )
        }
    }

    // A request code per message, or every notification would lead where the newest one does.
    private fun open(messageId: String, destination: PushDestination): PendingIntent =
        PendingIntent.getActivity(
            context,
            messageId.hashCode(),
            Intent(context, MainActivity::class.java)
                .addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                )
                .putPushDestination(destination),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
}
