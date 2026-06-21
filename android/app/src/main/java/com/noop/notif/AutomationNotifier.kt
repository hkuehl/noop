package com.noop.notif

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.noop.R
import com.noop.ui.appLaunchIntent

/**
 * Posts local notifications when automations fire (inactivity reminder, smart alarm) so the user
 * can tell WHICH automation buzzed without opening the strap log. Mirrors [BatteryAlertNotifier]
 * in pattern: guarded by OS notification permission, channel created on demand, defensive
 * runCatching around notify(). On-device only.
 */
object AutomationNotifier {
    private const val CHANNEL_ID = "noop_automation_alerts"
    private const val NOTIF_ID_INACTIVITY = 4205
    private const val NOTIF_ID_SMART_ALARM = 4206

    @SuppressLint("MissingPermission")
    fun postInactivity(context: Context, minutes: Int) {
        runCatching {
            if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
            ensureChannel(context)
            val n = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_heart)
                .setContentTitle("Inactivity reminder")
                .setContentText("You've been sitting for $minutes minutes — time to move.")
                .setContentIntent(openAppIntent(context))
                .setAutoCancel(true)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()
            NotificationManagerCompat.from(context).notify(NOTIF_ID_INACTIVITY, n)
        }
    }

    @SuppressLint("MissingPermission")
    fun postSmartAlarm(context: Context) {
        runCatching {
            if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
            ensureChannel(context)
            val n = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_heart)
                .setContentTitle("Smart alarm")
                .setContentText("Your strap just buzzed your wake alarm.")
                .setContentIntent(openAppIntent(context))
                .setAutoCancel(true)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build()
            NotificationManagerCompat.from(context).notify(NOTIF_ID_SMART_ALARM, n)
        }
    }

    private fun openAppIntent(context: Context): PendingIntent =
        PendingIntent.getActivity(
            context, 4,
            appLaunchIntent(context),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        runCatching {
            val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (mgr.getNotificationChannel(CHANNEL_ID) != null) return
            mgr.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID, "Automation alerts",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = "Notifications when automations fire (inactivity reminder, smart alarm)."
                },
            )
        }
    }
}
