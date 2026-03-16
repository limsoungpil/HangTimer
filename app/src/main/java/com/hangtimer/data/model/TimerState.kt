package com.hangtimer.data.model

enum class TimerPhase {
    IDLE, PREPARE, HANG, REST, SET_REST, COMPLETE
}

data class TimerState(
    val phase: TimerPhase = TimerPhase.IDLE,
    val remainingSeconds: Int = 0,
    val phaseTotalSeconds: Int = 0,
    val currentRep: Int = 0,
    val currentSet: Int = 0,
    val totalReps: Int = 0,
    val totalSets: Int = 0,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false
)
