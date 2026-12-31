package com.example.feature.magictodo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.application.usecase.recurrence.ObserveActiveRecurrenceRulesUseCase
import com.example.application.usecase.todo.ObserveTaskListsUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class MagicToDoUiState(
    val listCount: Int = 0,
    val activeRecurrenceRuleCount: Int = 0
)

class MagicToDoViewModel(
    observeTaskListsUseCase: ObserveTaskListsUseCase,
    observeActiveRecurrenceRulesUseCase: ObserveActiveRecurrenceRulesUseCase
) : ViewModel() {
    val uiState: StateFlow<MagicToDoUiState> = combine(
        observeTaskListsUseCase(),
        observeActiveRecurrenceRulesUseCase()
    ) { lists, rules ->
        MagicToDoUiState(
            listCount = lists.size,
            activeRecurrenceRuleCount = rules.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MagicToDoUiState()
    )
}
