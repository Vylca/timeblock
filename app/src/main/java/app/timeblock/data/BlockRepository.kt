package app.timeblock.data

import android.content.Context
import app.timeblock.notify.BlockAlarms
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

class BlockRepository(private val dao: BlockDao, private val context: Context) {

    fun observeDay(date: LocalDate): Flow<List<Block>> = dao.observeDay(date.toEpochDay())

    fun observeDaysWithBlocks(from: LocalDate, to: LocalDate): Flow<List<Long>> =
        dao.observeDaysWithBlocks(from.toEpochDay(), to.toEpochDay())

    suspend fun get(id: Long): Block? = dao.get(id)

    suspend fun save(block: Block) {
        val saved = if (block.id == 0L) block.copy(id = dao.insert(block)) else block.also { dao.update(it) }
        BlockAlarms.schedule(context, saved)
    }

    suspend fun setDone(block: Block, done: Boolean) {
        val updated = block.copy(done = done)
        dao.update(updated)
        BlockAlarms.schedule(context, updated)
    }

    suspend fun delete(block: Block) {
        dao.delete(block)
        BlockAlarms.cancel(context, block.id)
    }

    suspend fun rescheduleAll() {
        dao.upcoming(LocalDate.now().toEpochDay()).forEach { BlockAlarms.schedule(context, it) }
    }
}
