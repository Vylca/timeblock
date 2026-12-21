package app.timeblock.notify

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import app.timeblock.data.Block
import java.time.ZoneId

object BlockAlarms {
    const val EXTRA_BLOCK_ID = "block_id"

    private fun pendingIntent(context: Context, blockId: Long, create: Boolean): PendingIntent? {
        val intent = Intent(context, BlockAlarmReceiver::class.java).putExtra(EXTRA_BLOCK_ID, blockId)
        val flags = PendingIntent.FLAG_IMMUTABLE or
            if (create) PendingIntent.FLAG_UPDATE_CURRENT else PendingIntent.FLAG_NO_CREATE
        return PendingIntent.getBroadcast(context, blockId.toInt(), intent, flags)
    }

    /** Schedules (or replaces) the start alert for [block]. Past or done blocks get their alert cancelled. */
    fun schedule(context: Context, block: Block) {
        val triggerAt = block.startDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        if (block.done || triggerAt <= System.currentTimeMillis()) {
            cancel(context, block.id)
            return
        }
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val pi = pendingIntent(context, block.id, create = true) ?: return
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    fun cancel(context: Context, blockId: Long) {
        val pi = pendingIntent(context, blockId, create = false) ?: return
        context.getSystemService(AlarmManager::class.java).cancel(pi)
        pi.cancel()
    }
}
