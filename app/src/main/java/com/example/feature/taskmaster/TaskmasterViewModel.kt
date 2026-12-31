package com.example.feature.taskmaster

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.application.usecase.taskmaster.ObserveOpenExecutionSessionUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class TaskmasterUiState(
    val hasOpenSession: Boolean = false
)

class TaskmasterViewModel(
    observeOpenExecutionSessionUseCase: ObserveOpenExecutionSessionUseCase
) : ViewModel() {
    val uiState: StateFlow<TaskmasterUiState> = observeOpenExecutionSessionUseCase()
        .map { session -> TaskmasterUiState(hasOpenSession = session != null) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TaskmasterUiState()
        )
}
