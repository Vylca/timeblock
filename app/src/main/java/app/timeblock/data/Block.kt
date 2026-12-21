package app.timeblock.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@Entity(tableName = "blocks", indices = [Index("epochDay")])
data class Block(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    /** Key into [app.timeblock.ui.IconCatalog]. */
    val iconKey: String,
    /** Index into [app.timeblock.ui.BlockColors]. */
    val colorIndex: Int,
    /** Day of the block, as LocalDate.toEpochDay(). */
    val epochDay: Long,
    /** Minutes from midnight. */
    val startMinute: Int,
    val durationMinutes: Int,
    val done: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val date: LocalDate get() = LocalDate.ofEpochDay(epochDay)
    val endMinute: Int get() = startMinute + durationMinutes
    val startTime: LocalTime get() = LocalTime.of(startMinute / 60 % 24, startMinute % 60)
    val endTime: LocalTime get() = LocalTime.of(endMinute / 60 % 24, endMinute % 60)
    val startDateTime: LocalDateTime get() = date.atTime(startTime)
}
