package com.example.feature.formalizer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.application.usecase.tools.ObserveToolHistoryUseCase
import com.example.domain.model.ToolType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class FormalizerUiState(
    val historyCount: Int = 0
)

class FormalizerViewModel(
    observeToolHistoryUseCase: ObserveToolHistoryUseCase
) : ViewModel() {
    val uiState: StateFlow<FormalizerUiState> =
        observeToolHistoryUseCase(toolType = ToolType.FORMALIZER)
            .map { entries -> FormalizerUiState(historyCount = entries.size) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = FormalizerUiState()
            )
}
