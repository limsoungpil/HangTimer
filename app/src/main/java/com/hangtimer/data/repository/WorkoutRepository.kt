package com.hangtimer.data.repository

import com.hangtimer.data.db.HistoryDao
import com.hangtimer.data.db.PresetDao
import com.hangtimer.data.model.WorkoutHistory
import com.hangtimer.data.model.WorkoutPreset
import kotlinx.coroutines.flow.Flow

class WorkoutRepository(
    private val presetDao: PresetDao,
    private val historyDao: HistoryDao
) {
    // Preset operations
    fun getAllPresets(): Flow<List<WorkoutPreset>> = presetDao.getAllPresets()

    fun getPresetById(id: Long): Flow<WorkoutPreset?> = presetDao.getPresetById(id)

    suspend fun getPresetByIdSync(id: Long): WorkoutPreset? = presetDao.getPresetByIdSync(id)

    suspend fun insertPreset(preset: WorkoutPreset): Long = presetDao.insertPreset(preset)

    suspend fun updatePreset(preset: WorkoutPreset) = presetDao.updatePreset(preset)

    suspend fun deletePreset(preset: WorkoutPreset) = presetDao.deletePreset(preset)

    // History operations
    fun getAllHistory(): Flow<List<WorkoutHistory>> = historyDao.getAllHistory()

    fun getHistoryById(id: Long): Flow<WorkoutHistory?> = historyDao.getHistoryById(id)

    suspend fun insertHistory(history: WorkoutHistory): Long = historyDao.insertHistory(history)

    suspend fun updateHistory(history: WorkoutHistory) = historyDao.updateHistory(history)

    suspend fun deleteHistory(history: WorkoutHistory) = historyDao.deleteHistory(history)

    suspend fun deleteAllHistory() = historyDao.deleteAllHistory()
}
