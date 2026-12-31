package com.example.application.usecase.tools

import com.example.domain.model.ToolHistoryEntry
import com.example.domain.model.ToolType
import com.example.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow

class ObserveToolHistoryUseCase(
    private val historyRepository: HistoryRepository
) {
    operator fun invoke(
        toolType: ToolType? = null,
        limit: Int = 50,
        offset: Int = 0
    ): Flow<List<ToolHistoryEntry>> = historyRepository.observeToolHistory(toolType, limit, offset)
}
