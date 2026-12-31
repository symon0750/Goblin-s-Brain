package com.example.feature.compiler

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.application.usecase.tools.ObserveToolHistoryUseCase
import com.example.domain.model.ToolType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class CompilerUiState(
    val historyCount: Int = 0
)

class CompilerViewModel(
    observeToolHistoryUseCase: ObserveToolHistoryUseCase
) : ViewModel() {
    val uiState: StateFlow<CompilerUiState> =
        observeToolHistoryUseCase(toolType = ToolType.COMPILER)
            .map { entries -> CompilerUiState(historyCount = entries.size) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = CompilerUiState()
            )
}
