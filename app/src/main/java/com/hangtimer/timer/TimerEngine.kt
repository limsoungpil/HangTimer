package com.hangtimer.timer

import com.hangtimer.data.model.TimerPhase
import com.hangtimer.data.model.TimerState
import com.hangtimer.data.model.WorkoutPreset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TimerEngine {
    private val _state = MutableStateFlow(TimerState())
    val state: StateFlow<TimerState> = _state.asStateFlow()

    private var timerJob: Job? = null

    @Volatile
    private var isPaused = false

    var onPhaseChange: (suspend (TimerPhase) -> Unit)? = null
    var onTick: (suspend (Int) -> Unit)? = null

    fun start(preset: WorkoutPreset, scope: CoroutineScope) {
        stop()
        isPaused = false

        timerJob = scope.launch {
            val totalReps = preset.reps
            val totalSets = preset.sets

            // PREPARE phase
            updateState(
                TimerPhase.PREPARE, preset.prepareTime,
                currentRep = 0, currentSet = 0,
                totalReps = totalReps, totalSets = totalSets,
                isRunning = true
            )
            onPhaseChange?.invoke(TimerPhase.PREPARE)
            countdown(preset.prepareTime)

            // Main workout loop
            for (set in 1..totalSets) {
                for (rep in 1..totalReps) {
                    // HANG phase
                    updateState(
                        TimerPhase.HANG, preset.hangTime,
                        currentRep = rep, currentSet = set,
                        totalReps = totalReps, totalSets = totalSets,
                        isRunning = true
                    )
                    onPhaseChange?.invoke(TimerPhase.HANG)
                    countdown(preset.hangTime)

                    // REST phase (skip after last rep in a set)
                    if (rep < totalReps) {
                        updateState(
                            TimerPhase.REST, preset.restTime,
                            currentRep = rep, currentSet = set,
                            totalReps = totalReps, totalSets = totalSets,
                            isRunning = true
                        )
                        onPhaseChange?.invoke(TimerPhase.REST)
                        countdown(preset.restTime)
                    }
                }

                // SET_REST phase (skip after last set)
                if (set < totalSets) {
                    updateState(
                        TimerPhase.SET_REST, preset.setRestTime,
                        currentRep = totalReps, currentSet = set,
                        totalReps = totalReps, totalSets = totalSets,
                        isRunning = true
                    )
                    onPhaseChange?.invoke(TimerPhase.SET_REST)
                    countdown(preset.setRestTime)
                }
            }

            // COMPLETE phase
            updateState(
                TimerPhase.COMPLETE, 0,
                currentRep = totalReps, currentSet = totalSets,
                totalReps = totalReps, totalSets = totalSets,
                isRunning = false
            )
            onPhaseChange?.invoke(TimerPhase.COMPLETE)
        }
    }

    fun pause() {
        isPaused = true
        _state.value = _state.value.copy(isRunning = false, isPaused = true)
    }

    fun resume() {
        isPaused = false
        _state.value = _state.value.copy(isRunning = true, isPaused = false)
    }

    fun stop() {
        timerJob?.cancel()
        timerJob = null
        isPaused = false
        _state.value = TimerState()
    }

    private suspend fun countdown(seconds: Int) {
        var remaining = seconds
        while (remaining > 0) {
            while (isPaused) {
                delay(100)
            }
            _state.value = _state.value.copy(remainingSeconds = remaining)
            onTick?.invoke(remaining)
            delay(1000)
            remaining--
        }
        _state.value = _state.value.copy(remainingSeconds = 0)
        onTick?.invoke(0)
    }

    private fun updateState(
        phase: TimerPhase,
        remainingSeconds: Int,
        currentRep: Int,
        currentSet: Int,
        totalReps: Int,
        totalSets: Int,
        isRunning: Boolean
    ) {
        _state.value = TimerState(
            phase = phase,
            remainingSeconds = remainingSeconds,
            phaseTotalSeconds = remainingSeconds,
            currentRep = currentRep,
            currentSet = currentSet,
            totalReps = totalReps,
            totalSets = totalSets,
            isRunning = isRunning,
            isPaused = false
        )
    }
}
