package com.example.feature.estimator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.application.usecase.tools.ObserveToolHistoryUseCase
import com.example.domain.model.ToolType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class EstimatorUiState(
    val historyCount: Int = 0
)

class EstimatorViewModel(
    observeToolHistoryUseCase: ObserveToolHistoryUseCase
) : ViewModel() {
    val uiState: StateFlow<EstimatorUiState> =
        observeToolHistoryUseCase(toolType = ToolType.ESTIMATOR)
            .map { entries -> EstimatorUiState(historyCount = entries.size) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = EstimatorUiState()
            )
}
