package com.example.domain.repository

import com.example.domain.model.AppMetadataEntry
import com.example.domain.model.CustomTone
import com.example.domain.model.ExecutionSession
import com.example.domain.model.RecurrenceRule
import com.example.domain.model.Subtask
import com.example.domain.model.TaskItem
import com.example.domain.model.TaskList
import com.example.domain.model.TaskTemplate
import com.example.domain.model.TaskTemplateItem
import com.example.domain.model.TemplateSubtask
import com.example.domain.model.ThemePreference
import com.example.domain.model.ToolHistoryEntry
import com.example.domain.model.ToolType
import com.example.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun observeActiveLists(): Flow<List<TaskList>>
    fun observeActiveTasksByList(taskListId: String): Flow<List<TaskItem>>
    fun observeSubtasksByTask(taskId: String): Flow<List<Subtask>>
    suspend fun getTaskById(taskId: String): TaskItem?
    suspend fun upsertTaskList(list: TaskList)
    suspend fun upsertTask(task: TaskItem)
    suspend fun upsertSubtask(subtask: Subtask)
}

interface RecurrenceRepository {
    fun observeActiveRules(): Flow<List<RecurrenceRule>>
    fun observeTemplateSubtasks(ruleId: String): Flow<List<TemplateSubtask>>
    suspend fun getRuleById(ruleId: String): RecurrenceRule?
    suspend fun upsertRule(rule: RecurrenceRule)
    suspend fun upsertTemplateSubtask(subtask: TemplateSubtask)
}

interface SessionRepository {
    fun observeOpenSession(): Flow<ExecutionSession?>
    fun observeHistory(limit: Int = 50, offset: Int = 0): Flow<List<ExecutionSession>>
    suspend fun findOpenSessionByTaskId(taskId: String): ExecutionSession?
    suspend fun upsertSession(session: ExecutionSession)
}

interface TemplateRepository {
    fun observeTemplates(): Flow<List<TaskTemplate>>
    fun observeTemplateItems(templateId: String): Flow<List<TaskTemplateItem>>
    suspend fun upsertTemplate(template: TaskTemplate)
    suspend fun upsertTemplateItem(item: TaskTemplateItem)
}

interface HistoryRepository {
    fun observeToolHistory(
        toolType: ToolType? = null,
        limit: Int = 50,
        offset: Int = 0
    ): Flow<List<ToolHistoryEntry>>

    fun observeCustomTones(): Flow<List<CustomTone>>
    suspend fun upsertHistoryEntry(entry: ToolHistoryEntry)
    suspend fun upsertCustomTone(tone: CustomTone)
    suspend fun getMetadata(key: String): AppMetadataEntry?
    suspend fun upsertMetadata(entry: AppMetadataEntry)
}

interface PreferencesRepository {
    fun observePreferences(): Flow<UserPreferences>
    suspend fun updateTheme(theme: ThemePreference)
    suspend fun updateActiveAiProvider(providerId: String)
    suspend fun updateLastSelectedRoute(route: String)
}
