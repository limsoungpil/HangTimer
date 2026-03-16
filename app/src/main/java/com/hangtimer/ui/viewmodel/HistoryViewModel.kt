package com.hangtimer.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.hangtimer.HangTimerApp
import com.hangtimer.data.model.WorkoutHistory
import com.hangtimer.data.repository.WorkoutRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val repository: WorkoutRepository
) : ViewModel() {

    val historyList: StateFlow<List<WorkoutHistory>> = repository.getAllHistory()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun getHistoryById(id: Long): StateFlow<WorkoutHistory?> {
        return repository.getHistoryById(id)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )
    }

    fun updateHistory(history: WorkoutHistory) {
        viewModelScope.launch {
            repository.updateHistory(history)
        }
    }

    fun deleteHistory(history: WorkoutHistory) {
        viewModelScope.launch {
            repository.deleteHistory(history)
        }
    }

    fun deleteAllHistory() {
        viewModelScope.launch {
            repository.deleteAllHistory()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as HangTimerApp
                HistoryViewModel(app.repository)
            }
        }
    }
}
