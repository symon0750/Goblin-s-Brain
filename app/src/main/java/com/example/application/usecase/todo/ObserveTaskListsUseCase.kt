package com.example.application.usecase.todo

import com.example.domain.model.TaskList
import com.example.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow

class ObserveTaskListsUseCase(
    private val taskRepository: TaskRepository
) {
    operator fun invoke(): Flow<List<TaskList>> = taskRepository.observeActiveLists()
}
