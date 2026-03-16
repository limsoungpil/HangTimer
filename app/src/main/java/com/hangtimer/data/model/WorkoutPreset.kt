package com.hangtimer.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "presets")
data class WorkoutPreset(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val gripType: GripType,
    val gripDescription: String = "",
    val hangTime: Int,
    val restTime: Int,
    val reps: Int,
    val sets: Int,
    val setRestTime: Int,
    val prepareTime: Int = 10,
    val edgeSize: Int? = null,
    val addedWeight: Float? = null,
    val createdAt: Long = System.currentTimeMillis()
)
