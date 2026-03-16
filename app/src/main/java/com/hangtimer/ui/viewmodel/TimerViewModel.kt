package com.hangtimer.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.hangtimer.HangTimerApp
import com.hangtimer.data.model.TimerPhase
import com.hangtimer.data.model.TimerState
import com.hangtimer.data.model.WorkoutHistory
import com.hangtimer.data.model.WorkoutPreset
import com.hangtimer.data.repository.WorkoutRepository
import com.hangtimer.timer.TimerEngine
import com.hangtimer.util.SoundManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TimerViewModel(
    private val repository: WorkoutRepository,
    application: Application
) : AndroidViewModel(application) {

    private val timerEngine = TimerEngine()
    private val soundManager = SoundManager(application.applicationContext)

    val timerState: StateFlow<TimerState> = timerEngine.state

    private val _preset = MutableStateFlow<WorkoutPreset?>(null)
    val preset: StateFlow<WorkoutPreset?> = _preset.asStateFlow()

    private var startTime: Long = 0
    private var lastPhaseChangeTime: Long = 0

    fun loadAndStart(presetId: Long) {
        viewModelScope.launch {
            val loadedPreset = repository.getPresetByIdSync(presetId) ?: return@launch
            _preset.value = loadedPreset

            timerEngine.onPhaseChange = { phase ->
                lastPhaseChangeTime = System.currentTimeMillis()
                when (phase) {
                    TimerPhase.PREPARE -> soundManager.speakPrepare()
                    TimerPhase.HANG -> soundManager.speakHangStart()
                    TimerPhase.REST -> soundManager.speakRest()
                    TimerPhase.SET_REST -> soundManager.speakSetRest()
                    TimerPhase.COMPLETE -> {
                        soundManager.speakComplete()
                        saveHistory()
                    }
                    else -> {}
                }
            }

            timerEngine.onTick = { remainingSeconds ->
                val sincePhaseChange = System.currentTimeMillis() - lastPhaseChangeTime
                if (remainingSeconds in 1..3 && sincePhaseChange > 1000) {
                    soundManager.speakCountdown(remainingSeconds)
                }
            }

            startTime = System.currentTimeMillis()
            timerEngine.start(loadedPreset, viewModelScope)
        }
    }

    fun pause() {
        timerEngine.pause()
    }

    fun resume() {
        timerEngine.resume()
    }

    fun stop() {
        timerEngine.stop()
    }

    private fun saveHistory() {
        val currentPreset = _preset.value ?: return
        val currentState = timerState.value
        val totalDuration = System.currentTimeMillis() - startTime

        viewModelScope.launch {
            val history = WorkoutHistory(
                presetId = currentPreset.id,
                presetName = currentPreset.name,
                gripType = currentPreset.gripType,
                gripDescription = currentPreset.gripDescription,
                hangTime = currentPreset.hangTime,
                restTime = currentPreset.restTime,
                reps = currentPreset.reps,
                sets = currentPreset.sets,
                setRestTime = currentPreset.setRestTime,
                completedSets = currentState.currentSet,
                completedReps = currentState.currentRep,
                edgeSize = currentPreset.edgeSize,
                addedWeight = currentPreset.addedWeight,
                totalDuration = totalDuration,
                date = System.currentTimeMillis(),
                notes = ""
            )
            repository.insertHistory(history)
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerEngine.stop()
        soundManager.release()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as HangTimerApp
                TimerViewModel(app.repository, app)
            }
        }
    }
}
