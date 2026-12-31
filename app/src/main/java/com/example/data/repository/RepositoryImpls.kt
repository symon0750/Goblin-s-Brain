package com.example.data.repository

import com.example.data.local.dao.AppMetadataDao
import com.example.data.local.dao.CustomToneDao
import com.example.data.local.dao.ExecutionSessionDao
import com.example.data.local.dao.RecurrenceRuleDao
import com.example.data.local.dao.RecurrenceTemplateSubtaskDao
import com.example.data.local.dao.SubtaskDao
import com.example.data.local.dao.TaskDao
import com.example.data.local.dao.TaskListDao
import com.example.data.local.dao.TaskTemplateDao
import com.example.data.local.dao.TaskTemplateItemDao
import com.example.data.local.dao.ToolHistoryDao
import com.example.data.local.entity.toDomain
import com.example.data.local.entity.toEntity
import com.example.data.local.prefs.UserPreferencesDataStore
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
import com.example.domain.repository.HistoryRepository
import com.example.domain.repository.PreferencesRepository
import com.example.domain.repository.RecurrenceRepository
import com.example.domain.repository.SessionRepository
import com.example.domain.repository.TaskRepository
import com.example.domain.repository.TemplateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepositoryImpl(
    private val taskListDao: TaskListDao,
    private val taskDao: TaskDao,
    private val subtaskDao: SubtaskDao
) : TaskRepository {
    override fun observeActiveLists(): Flow<List<TaskList>> =
        taskListDao.observeActive().map { list -> list.map { it.toDomain() } }

    override fun observeActiveTasksByList(taskListId: String): Flow<List<TaskItem>> =
        taskDao.observeActiveByList(taskListId).map { list -> list.map { it.toDomain() } }

    override fun observeSubtasksByTask(taskId: String): Flow<List<Subtask>> =
        subtaskDao.observeByTaskId(taskId).map { list -> list.map { it.toDomain() } }

    override suspend fun getTaskById(taskId: String): TaskItem? =
        taskDao.findById(taskId)?.toDomain()

    override suspend fun upsertTaskList(list: TaskList) =
        taskListDao.upsert(list.toEntity())

    override suspend fun upsertTask(task: TaskItem) =
        taskDao.upsert(task.toEntity())

    override suspend fun upsertSubtask(subtask: Subtask) =
        subtaskDao.upsert(subtask.toEntity())
}

class RecurrenceRepositoryImpl(
    private val recurrenceRuleDao: RecurrenceRuleDao,
    private val recurrenceTemplateSubtaskDao: RecurrenceTemplateSubtaskDao
) : RecurrenceRepository {
    override fun observeActiveRules(): Flow<List<RecurrenceRule>> =
        recurrenceRuleDao.observeActive().map { list -> list.map { it.toDomain() } }

    override fun observeTemplateSubtasks(ruleId: String): Flow<List<TemplateSubtask>> =
        recurrenceTemplateSubtaskDao.observeByRuleId(ruleId).map { list -> list.map { it.toDomain() } }

    override suspend fun getRuleById(ruleId: String): RecurrenceRule? =
        recurrenceRuleDao.findById(ruleId)?.toDomain()

    override suspend fun upsertRule(rule: RecurrenceRule) =
        recurrenceRuleDao.upsert(rule.toEntity())

    override suspend fun upsertTemplateSubtask(subtask: TemplateSubtask) =
        recurrenceTemplateSubtaskDao.upsert(subtask.toEntity())
}

class SessionRepositoryImpl(
    private val executionSessionDao: ExecutionSessionDao
) : SessionRepository {
    override fun observeOpenSession(): Flow<ExecutionSession?> =
        executionSessionDao.observeOpen().map { it?.toDomain() }

    override fun observeHistory(limit: Int, offset: Int): Flow<List<ExecutionSession>> =
        executionSessionDao.observeHistory(limit, offset).map { list -> list.map { it.toDomain() } }

    override suspend fun findOpenSessionByTaskId(taskId: String): ExecutionSession? =
        executionSessionDao.findOpenByTaskId(taskId)?.toDomain()

    override suspend fun upsertSession(session: ExecutionSession) =
        executionSessionDao.upsert(session.toEntity())
}

class TemplateRepositoryImpl(
    private val taskTemplateDao: TaskTemplateDao,
    private val taskTemplateItemDao: TaskTemplateItemDao
) : TemplateRepository {
    override fun observeTemplates(): Flow<List<TaskTemplate>> =
        taskTemplateDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeTemplateItems(templateId: String): Flow<List<TaskTemplateItem>> =
        taskTemplateItemDao.observeByTemplateId(templateId).map { list -> list.map { it.toDomain() } }

    override suspend fun upsertTemplate(template: TaskTemplate) =
        taskTemplateDao.upsert(template.toEntity())

    override suspend fun upsertTemplateItem(item: TaskTemplateItem) =
        taskTemplateItemDao.upsert(item.toEntity())
}

class HistoryRepositoryImpl(
    private val toolHistoryDao: ToolHistoryDao,
    private val customToneDao: CustomToneDao,
    private val appMetadataDao: AppMetadataDao
) : HistoryRepository {
    override fun observeToolHistory(
        toolType: ToolType?,
        limit: Int,
        offset: Int
    ): Flow<List<ToolHistoryEntry>> =
        toolHistoryDao.observe(toolType?.name, limit, offset).map { list -> list.map { it.toDomain() } }

    override fun observeCustomTones(): Flow<List<CustomTone>> =
        customToneDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun upsertHistoryEntry(entry: ToolHistoryEntry) =
        toolHistoryDao.upsert(entry.toEntity())

    override suspend fun upsertCustomTone(tone: CustomTone) =
        customToneDao.upsert(tone.toEntity())

    override suspend fun getMetadata(key: String): AppMetadataEntry? =
        appMetadataDao.findByKey(key)?.toDomain()

    override suspend fun upsertMetadata(entry: AppMetadataEntry) =
        appMetadataDao.upsert(entry.toEntity())
}

class PreferencesRepositoryImpl(
    private val dataStore: UserPreferencesDataStore
) : PreferencesRepository {
    override fun observePreferences(): Flow<UserPreferences> = dataStore.observe()

    override suspend fun updateTheme(theme: ThemePreference) = dataStore.setTheme(theme)

    override suspend fun updateActiveAiProvider(providerId: String) =
        dataStore.setActiveAiProvider(providerId)

    override suspend fun updateLastSelectedRoute(route: String) =
        dataStore.setLastSelectedRoute(route)
}
