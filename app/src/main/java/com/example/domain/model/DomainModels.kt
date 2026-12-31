package com.example.domain.model

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

data class TaskList(
    val id: String,
    val name: String,
    val sortOrder: Int,
    val isArchived: Boolean = false,
    val createdAtMs: Long,
    val updatedAtMs: Long
)

data class TaskItem(
    val id: String,
    val taskListId: String,
    val title: String,
    val notes: String? = null,
    val categoryEmoji: String? = null,
    val categoryLabel: String? = null,
    val estimateMinutes: Int? = null,
    val priority: TaskPriority = TaskPriority.NONE,
    val dueDate: LocalDate? = null,
    val dueTime: LocalTime? = null,
    val status: TaskStatus = TaskStatus.ACTIVE,
    val sortOrder: Int,
    val recurrenceRuleId: String? = null,
    val ruleSnapshotTitle: String? = null,
    val occurrenceDate: LocalDate? = null,
    val occurrenceIndex: Int? = null,
    val sourceRuleRevision: Int? = null,
    val isDetachedOverride: Boolean = false,
    val completedAtMs: Long? = null,
    val skippedAtMs: Long? = null,
    val deletedAtMs: Long? = null,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun isOverdue(today: LocalDate): Boolean =
        status == TaskStatus.ACTIVE && dueDate != null && dueDate.isBefore(today)
}

data class Subtask(
    val id: String,
    val taskId: String,
    val parentSubtaskId: String? = null,
    val title: String,
    val estimateMinutes: Int? = null,
    val isCompleted: Boolean = false,
    val completedAtMs: Long? = null,
    val sortOrder: Int,
    val createdAtMs: Long,
    val updatedAtMs: Long
)

data class RecurrenceRule(
    val id: String,
    val taskListId: String,
    val templateTitle: String,
    val templateNotes: String? = null,
    val templateCategoryEmoji: String? = null,
    val templateCategoryLabel: String? = null,
    val templatePriority: TaskPriority = TaskPriority.NONE,
    val templateEstimateMinutes: Int? = null,
    val frequency: RecurrenceFrequency,
    val intervalValue: Int = 1,
    val daysOfWeekMask: Int = 0,
    val dayOfMonth: Int? = null,
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val maxOccurrences: Int? = null,
    val timezoneId: ZoneId,
    val dueTimeLocal: LocalTime? = null,
    val revision: Int = 1,
    val isActive: Boolean = true,
    val generatedCount: Int = 0,
    val scheduledCursorDate: LocalDate? = null,
    val lastGeneratedDate: LocalDate? = null,
    val catchupSkippedThroughDate: LocalDate? = null,
    val previousRuleId: String? = null,
    val replacedByRuleId: String? = null,
    val endedAtMs: Long? = null,
    val createdAtMs: Long,
    val updatedAtMs: Long
)

data class TemplateSubtask(
    val id: String,
    val ruleId: String,
    val parentTemplateSubtaskId: String? = null,
    val title: String,
    val estimateMinutes: Int? = null,
    val sortOrder: Int,
    val createdAtMs: Long,
    val updatedAtMs: Long
)

data class ExecutionSession(
    val id: String,
    val taskId: String? = null,
    val subtaskId: String? = null,
    val taskTitleSnapshot: String,
    val taskListNameSnapshot: String,
    val subtaskTitleSnapshot: String? = null,
    val occurrenceDateSnapshot: LocalDate? = null,
    val state: ExecutionSessionState,
    val estimatedMinutesSnapshot: Int? = null,
    val plannedDurationSeconds: Long,
    val accumulatedElapsedSeconds: Long,
    val startedAtMs: Long,
    val lastResumedAtMs: Long? = null,
    val pausedAtMs: Long? = null,
    val endedAtMs: Long? = null
)

data class TaskTemplate(
    val id: String,
    val name: String,
    val templateType: TemplateType,
    val isBuiltin: Boolean = false,
    val categoryEmoji: String? = null,
    val defaultPriority: TaskPriority = TaskPriority.NONE,
    val defaultEstimateMinutes: Int? = null,
    val createdAtMs: Long,
    val updatedAtMs: Long
)

data class TaskTemplateItem(
    val id: String,
    val templateId: String,
    val parentItemId: String? = null,
    val title: String,
    val estimateMinutes: Int? = null,
    val sortOrder: Int
)

data class CustomTone(
    val id: String,
    val name: String,
    val styleInstruction: String,
    val examplesJson: String,
    val isBuiltin: Boolean = false,
    val isFavorite: Boolean = false,
    val sortOrder: Int,
    val createdAtMs: Long,
    val updatedAtMs: Long
)

data class ToolHistoryEntry(
    val id: String,
    val toolType: ToolType,
    val parentEntryId: String? = null,
    val inputPayloadJson: String,
    val outputPayloadJson: String,
    val settingsJson: String,
    val providerId: String,
    val modelId: String,
    val isPinned: Boolean = false,
    val createdAtMs: Long
)

data class AppMetadataEntry(
    val key: String,
    val value: String,
    val updatedAtMs: Long
)

data class UserPreferences(
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val activeAiProviderId: String = "disabled_offline",
    val lastSelectedRoute: String = "magic_todo"
)
