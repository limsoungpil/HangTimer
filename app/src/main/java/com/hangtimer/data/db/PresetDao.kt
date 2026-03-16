package com.hangtimer.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.hangtimer.data.model.WorkoutPreset
import kotlinx.coroutines.flow.Flow

@Dao
interface PresetDao {
    @Query("SELECT * FROM presets ORDER BY createdAt DESC")
    fun getAllPresets(): Flow<List<WorkoutPreset>>

    @Query("SELECT * FROM presets WHERE id = :id")
    fun getPresetById(id: Long): Flow<WorkoutPreset?>

    @Query("SELECT * FROM presets WHERE id = :id")
    suspend fun getPresetByIdSync(id: Long): WorkoutPreset?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreset(preset: WorkoutPreset): Long

    @Update
    suspend fun updatePreset(preset: WorkoutPreset)

    @Delete
    suspend fun deletePreset(preset: WorkoutPreset)
}
