package com.example.feature.chef

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.application.usecase.tools.ObserveToolHistoryUseCase
import com.example.domain.model.ToolType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class ChefUiState(
    val historyCount: Int = 0
)

class ChefViewModel(
    observeToolHistoryUseCase: ObserveToolHistoryUseCase
) : ViewModel() {
    val uiState: StateFlow<ChefUiState> =
        observeToolHistoryUseCase(toolType = ToolType.CHEF)
            .map { entries -> ChefUiState(historyCount = entries.size) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = ChefUiState()
            )
}
