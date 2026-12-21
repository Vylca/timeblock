package app.timeblock.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Block::class], version = 1, exportSchema = true)
abstract class TimeblockDatabase : RoomDatabase() {
    abstract fun blockDao(): BlockDao

    companion object {
        @Volatile private var instance: TimeblockDatabase? = null

        fun get(context: Context): TimeblockDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TimeblockDatabase::class.java,
                    "timeblock.db",
                ).build().also { instance = it }
            }
    }
}
