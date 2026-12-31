package com.example.feature.professor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.application.usecase.tools.ObserveToolHistoryUseCase
import com.example.domain.model.ToolType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class ProfessorUiState(
    val historyCount: Int = 0
)

class ProfessorViewModel(
    observeToolHistoryUseCase: ObserveToolHistoryUseCase
) : ViewModel() {
    val uiState: StateFlow<ProfessorUiState> =
        observeToolHistoryUseCase(toolType = ToolType.PROFESSOR)
            .map { entries -> ProfessorUiState(historyCount = entries.size) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = ProfessorUiState()
            )
}
