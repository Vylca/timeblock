package app.timeblock.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Wake up and sleep times that frame every day. Null until the user sets them on first launch. */
data class DayFrame(val wakeMinute: Int, val sleepMinute: Int) {
    /** Sleep at or before wake means after midnight, e.g. wake 07:00, sleep 00:30. */
    val sleepMinuteOfDay: Int get() = if (sleepMinute <= wakeMinute) sleepMinute + 24 * 60 else sleepMinute
}

class DayPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("day_prefs", Context.MODE_PRIVATE)

    private val _frame = MutableStateFlow(read())
    val frame: StateFlow<DayFrame?> = _frame.asStateFlow()

    private fun read(): DayFrame? {
        if (!prefs.contains(KEY_WAKE)) return null
        return DayFrame(prefs.getInt(KEY_WAKE, 7 * 60), prefs.getInt(KEY_SLEEP, 23 * 60))
    }

    fun set(frame: DayFrame) {
        prefs.edit().putInt(KEY_WAKE, frame.wakeMinute).putInt(KEY_SLEEP, frame.sleepMinute).apply()
        _frame.value = frame
    }

    private companion object {
        const val KEY_WAKE = "wake_minute"
        const val KEY_SLEEP = "sleep_minute"
    }
}
