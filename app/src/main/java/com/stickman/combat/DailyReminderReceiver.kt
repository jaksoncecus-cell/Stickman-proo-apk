package com.stickman.combat

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class DailyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val title = intent?.getStringExtra(NotificationHelper.EXTRA_TITLE)
            ?.takeIf { it.isNotBlank() }
            ?: "1.5X Daily Coins & Rewards Ready!"
        val body = intent?.getStringExtra(NotificationHelper.EXTRA_BODY)
            ?.takeIf { it.isNotBlank() }
            ?: "Claim today's free 1.5X Coin Booster, Daily Login drop, and Supply Spin in Stickman Pro Combat."

        NotificationHelper.showNotification(
            context = context,
            title = title,
            body = body,
            channelType = NotificationHelper.CHANNEL_DAILY_REWARDS
        )
    }
}
