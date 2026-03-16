package com.hangtimer.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Update
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.hangtimer.data.model.WorkoutHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {
    @Query("SELECT * FROM history ORDER BY date DESC")
    fun getAllHistory(): Flow<List<WorkoutHistory>>

    @Query("SELECT * FROM history WHERE id = :id")
    fun getHistoryById(id: Long): Flow<WorkoutHistory?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: WorkoutHistory): Long

    @Update
    suspend fun updateHistory(history: WorkoutHistory)

    @Delete
    suspend fun deleteHistory(history: WorkoutHistory)

    @Query("DELETE FROM history")
    suspend fun deleteAllHistory()
}
