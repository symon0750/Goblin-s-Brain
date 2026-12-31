package com.example.application.usecase.taskmaster

import com.example.domain.model.ExecutionSession
import com.example.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow

class ObserveOpenExecutionSessionUseCase(
    private val sessionRepository: SessionRepository
) {
    operator fun invoke(): Flow<ExecutionSession?> = sessionRepository.observeOpenSession()
}
