package app.timeblock

import android.app.Application
import app.timeblock.data.BlockRepository
import app.timeblock.data.TimeblockDatabase
import app.timeblock.notify.Notifications

class TimeblockApp : Application() {
    val repository: BlockRepository by lazy {
        BlockRepository(TimeblockDatabase.get(this).blockDao(), this)
    }

    override fun onCreate() {
        super.onCreate()
        Notifications.createChannel(this)
    }
}
