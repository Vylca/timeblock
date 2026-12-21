package app.timeblock.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockDao {
    @Query("SELECT * FROM blocks WHERE epochDay = :epochDay ORDER BY startMinute, id")
    fun observeDay(epochDay: Long): Flow<List<Block>>

    @Query("SELECT DISTINCT epochDay FROM blocks WHERE epochDay BETWEEN :from AND :to")
    fun observeDaysWithBlocks(from: Long, to: Long): Flow<List<Long>>

    @Query("SELECT * FROM blocks WHERE id = :id")
    suspend fun get(id: Long): Block?

    @Query("SELECT * FROM blocks WHERE epochDay >= :fromEpochDay AND done = 0")
    suspend fun upcoming(fromEpochDay: Long): List<Block>

    @Insert
    suspend fun insert(block: Block): Long

    @Update
    suspend fun update(block: Block)

    @Delete
    suspend fun delete(block: Block)
}
