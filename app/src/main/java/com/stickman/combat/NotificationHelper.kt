package com.stickman.combat

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.util.Calendar
import java.util.concurrent.atomic.AtomicInteger

object NotificationHelper {
    const val CHANNEL_DAILY_REWARDS = "daily_rewards"
    const val CHANNEL_MATCH_ALERTS = "match_alerts"

    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"

    private const val DAILY_REMINDER_REQUEST_CODE = 4201
    private val notificationIdCounter = AtomicInteger(100)

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val dailyChannel = NotificationChannel(
            CHANNEL_DAILY_REWARDS,
            "Daily Boosters & Rewards",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Reminders for 1.5x Daily Boosters, Supply Wheel spins, and daily login rewards."
        }

        val alertsChannel = NotificationChannel(
            CHANNEL_MATCH_ALERTS,
            "Arena Milestones & Crates",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Alerts for booster activations, rank promotions, and mystery crates."
        }

        manager.createNotificationChannel(dailyChannel)
        manager.createNotificationChannel(alertsChannel)
    }

    fun hasPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun showNotification(
        context: Context,
        title: String,
        body: String,
        channelType: String = CHANNEL_MATCH_ALERTS
    ) {
        ensureChannels(context)
        if (!hasPermission(context)) return

        val channelId = if (channelType == CHANNEL_DAILY_REWARDS) {
            CHANNEL_DAILY_REWARDS
        } else {
            CHANNEL_MATCH_ALERTS
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        val contentPendingIntent = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(
                if (channelId == CHANNEL_MATCH_ALERTS) NotificationCompat.PRIORITY_HIGH
                else NotificationCompat.PRIORITY_DEFAULT
            )
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context)
                .notify(notificationIdCounter.incrementAndGet(), notification)
        } catch (_: SecurityException) {
            // Permission revoked at runtime
        }
    }

    fun scheduleDailyReminder(
        context: Context,
        enabled: Boolean,
        title: String = "PROTECT YOUR RANKING!",
        body: String = "Come play! Your XP is waiting, don't let rivals overtake your ranking tier. Claim your 1.5X Daily Boosters!"
    ) {
        ensureChannels(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val intent = Intent(context, DailyReminderReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            DAILY_REMINDER_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
        if (!enabled) return

        // Schedule next reminder for ~11:00 AM next day (or +20 hours if already near/past 11 AM)
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 11)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis() + 60_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }
}
