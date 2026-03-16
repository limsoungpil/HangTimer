package com.hangtimer.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class WorkoutHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val presetId: Long? = null,
    val presetName: String,
    val gripType: GripType,
    val gripDescription: String = "",
    val hangTime: Int,
    val restTime: Int,
    val reps: Int,
    val sets: Int,
    val setRestTime: Int,
    val completedSets: Int,
    val completedReps: Int,
    val edgeSize: Int? = null,
    val addedWeight: Float? = null,
    val totalDuration: Long,
    val date: Long = System.currentTimeMillis(),
    val notes: String = ""
)
