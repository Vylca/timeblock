package app.timeblock.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.timeblock.TimeblockApp
import app.timeblock.data.Block
import app.timeblock.data.DayFrame
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class TimelineViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as TimeblockApp).repository
    private val dayPrefs = (app as TimeblockApp).dayPrefs

    /** Wake up and sleep times, null until set on first launch. */
    val frame: StateFlow<DayFrame?> = dayPrefs.frame
    fun setFrame(frame: DayFrame) = dayPrefs.set(frame)

    private val _date = MutableStateFlow(LocalDate.now())
    val date: StateFlow<LocalDate> = _date.asStateFlow()

    val blocks: StateFlow<List<Block>> = _date
        .flatMapLatest { repo.observeDay(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Days of the visible week that have at least one block, for the dots under the week strip. */
    val busyDays: StateFlow<Set<LocalDate>> = _date
        .flatMapLatest { d ->
            val start = weekStart(d)
            repo.observeDaysWithBlocks(start, start.plusDays(6))
        }
        .map { days -> days.map(LocalDate::ofEpochDay).toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    fun selectDate(date: LocalDate) { _date.value = date }

    fun save(block: Block) = viewModelScope.launch { repo.save(block) }
    fun delete(block: Block) = viewModelScope.launch { repo.delete(block) }
    fun move(block: Block, newStartMinute: Int) = viewModelScope.launch {
        val start = newStartMinute.coerceIn(0, 24 * 60 - block.durationMinutes)
        if (start != block.startMinute) repo.save(block.copy(startMinute = start))
    }
    fun toggleDone(block: Block) = viewModelScope.launch { repo.setDone(block, !block.done) }

    companion object {
        fun weekStart(d: LocalDate): LocalDate = d.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    }
}
