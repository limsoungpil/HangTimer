package com.hangtimer.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.hangtimer.HangTimerApp
import com.hangtimer.data.model.WorkoutPreset
import com.hangtimer.data.repository.WorkoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PresetViewModel(
    private val repository: WorkoutRepository
) : ViewModel() {

    val presets: StateFlow<List<WorkoutPreset>> = repository.getAllPresets()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _editingPreset = MutableStateFlow<WorkoutPreset?>(null)
    val editingPreset: StateFlow<WorkoutPreset?> = _editingPreset.asStateFlow()

    fun loadPreset(id: Long) {
        viewModelScope.launch {
            if (id > 0) {
                _editingPreset.value = repository.getPresetByIdSync(id)
            } else {
                _editingPreset.value = null
            }
        }
    }

    fun savePreset(preset: WorkoutPreset) {
        viewModelScope.launch {
            if (preset.id == 0L) {
                repository.insertPreset(preset)
            } else {
                repository.updatePreset(preset)
            }
        }
    }

    fun deletePreset(preset: WorkoutPreset) {
        viewModelScope.launch {
            repository.deletePreset(preset)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as HangTimerApp
                PresetViewModel(app.repository)
            }
        }
    }
}
