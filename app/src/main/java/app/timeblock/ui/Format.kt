package app.timeblock.ui

import java.time.LocalTime
import java.time.format.DateTimeFormatter

val TimeFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

fun minuteToTime(minute: Int): LocalTime = LocalTime.of(minute / 60 % 24, minute % 60)

fun formatMinute(minute: Int): String = minuteToTime(minute).format(TimeFormat)

fun formatDuration(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h == 0 -> "$m min"
        m == 0 -> "$h h"
        else -> "$h h $m min"
    }
}
