package com.example.application.usecase.recurrence

import com.example.domain.model.RecurrenceRule
import com.example.domain.repository.RecurrenceRepository
import kotlinx.coroutines.flow.Flow

class ObserveActiveRecurrenceRulesUseCase(
    private val recurrenceRepository: RecurrenceRepository
) {
    operator fun invoke(): Flow<List<RecurrenceRule>> = recurrenceRepository.observeActiveRules()
}
