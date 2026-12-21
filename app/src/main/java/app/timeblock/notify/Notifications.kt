package app.timeblock.notify

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context

object Notifications {
    const val CHANNEL_BLOCK_START = "block_start"

    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_BLOCK_START,
            "Block start",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply { description = "Alerts when a timeblock begins" }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }
}
