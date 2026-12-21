package app.timeblock.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import app.timeblock.TimeblockApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Alarms are wiped on reboot and app update, so put them back. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                (context.applicationContext as TimeblockApp).repository.rescheduleAll()
            } finally {
                pending.finish()
            }
        }
    }
}
