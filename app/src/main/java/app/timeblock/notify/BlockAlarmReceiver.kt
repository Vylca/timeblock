package app.timeblock.notify

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import app.timeblock.MainActivity
import app.timeblock.TimeblockApp
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BlockAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(BlockAlarms.EXTRA_BLOCK_ID, -1L)
        if (id < 0) return
        val pending = goAsync()
        val repo = (context.applicationContext as TimeblockApp).repository
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val block = repo.get(id) ?: return@launch
                if (block.done) return@launch
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED
                ) return@launch
                val fmt = DateTimeFormatter.ofPattern("HH:mm")
                val open = PendingIntent.getActivity(
                    context, 0,
                    Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    PendingIntent.FLAG_IMMUTABLE,
                )
                val notification = NotificationCompat.Builder(context, Notifications.CHANNEL_BLOCK_START)
                    .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                    .setContentTitle(block.title)
                    .setContentText("${block.startTime.format(fmt)} to ${block.endTime.format(fmt)}")
                    .setContentIntent(open)
                    .setAutoCancel(true)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .build()
                NotificationManagerCompat.from(context).notify(id.toInt(), notification)
            } finally {
                pending.finish()
            }
        }
    }
}
