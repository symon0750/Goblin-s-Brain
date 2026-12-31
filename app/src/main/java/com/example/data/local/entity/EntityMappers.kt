package com.example.data.local.entity

import com.example.domain.model.AppMetadataEntry
import com.example.domain.model.CustomTone
import com.example.domain.model.ExecutionSession
import com.example.domain.model.ExecutionSessionState
import com.example.domain.model.RecurrenceFrequency
import com.example.domain.model.RecurrenceRule
import com.example.domain.model.Subtask
import com.example.domain.model.TaskItem
import com.example.domain.model.TaskList
import com.example.domain.model.TaskPriority
import com.example.domain.model.TaskStatus
import com.example.domain.model.TaskTemplate
import com.example.domain.model.TaskTemplateItem
import com.example.domain.model.TemplateSubtask
import com.example.domain.model.TemplateType
import com.example.domain.model.ToolHistoryEntry
import com.example.domain.model.ToolType
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

private fun Boolean.toDbInt(): Int = if (this) 1 else 0
private fun Int.toDbBoolean(): Boolean = this == 1

fun TaskListEntity.toDomain(): TaskList = TaskList(
    id = id,
    name = name,
    sortOrder = sortOrder,
    isArchived = isArchived.toDbBoolean(),
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs
)

fun TaskList.toEntity(): TaskListEntity = TaskListEntity(
    id = id,
    name = name,
    sortOrder = sortOrder,
    isArchived = isArchived.toDbInt(),
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs
)

fun TaskEntity.toDomain(): TaskItem = TaskItem(
    id = id,
    taskListId = taskListId,
    title = title,
    notes = notes,
    categoryEmoji = categoryEmoji,
    categoryLabel = categoryLabel,
    estimateMinutes = estimateMinutes,
    priority = TaskPriority.valueOf(priority),
    dueDate = dueDate?.let(LocalDate::parse),
    dueTime = dueTime?.let(LocalTime::parse),
    status = TaskStatus.valueOf(status),
    sortOrder = sortOrder,
    recurrenceRuleId = recurrenceRuleId,
    ruleSnapshotTitle = ruleSnapshotTitle,
    occurrenceDate = occurrenceDate?.let(LocalDate::parse),
    occurrenceIndex = occurrenceIndex,
    sourceRuleRevision = sourceRuleRevision,
    isDetachedOverride = isDetachedOverride.toDbBoolean(),
    completedAtMs = completedAtMs,
    skippedAtMs = skippedAtMs,
    deletedAtMs = deletedAtMs,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs
)

fun TaskItem.toEntity(): TaskEntity = TaskEntity(
    id = id,
    taskListId = taskListId,
    title = title,
    notes = notes,
    categoryEmoji = categoryEmoji,
    categoryLabel = categoryLabel,
    estimateMinutes = estimateMinutes,
    priority = priority.name,
    dueDate = dueDate?.toString(),
    dueTime = dueTime?.toString(),
    status = status.name,
    sortOrder = sortOrder,
    recurrenceRuleId = recurrenceRuleId,
    ruleSnapshotTitle = ruleSnapshotTitle,
    occurrenceDate = occurrenceDate?.toString(),
    occurrenceIndex = occurrenceIndex,
    sourceRuleRevision = sourceRuleRevision,
    isDetachedOverride = isDetachedOverride.toDbInt(),
    completedAtMs = completedAtMs,
    skippedAtMs = skippedAtMs,
    deletedAtMs = deletedAtMs,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs
)

fun SubtaskEntity.toDomain(): Subtask = Subtask(
    id = id,
    taskId = taskId,
    parentSubtaskId = parentSubtaskId,
    title = title,
    estimateMinutes = estimateMinutes,
    isCompleted = isCompleted.toDbBoolean(),
    completedAtMs = completedAtMs,
    sortOrder = sortOrder,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs
)

fun Subtask.toEntity(): SubtaskEntity = SubtaskEntity(
    id = id,
    taskId = taskId,
    parentSubtaskId = parentSubtaskId,
    title = title,
    estimateMinutes = estimateMinutes,
    isCompleted = isCompleted.toDbInt(),
    completedAtMs = completedAtMs,
    sortOrder = sortOrder,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs
)

fun RecurrenceRuleEntity.toDomain(): RecurrenceRule = RecurrenceRule(
    id = id,
    taskListId = taskListId,
    templateTitle = templateTitle,
    templateNotes = templateNotes,
    templateCategoryEmoji = templateCategoryEmoji,
    templateCategoryLabel = templateCategoryLabel,
    templatePriority = TaskPriority.valueOf(templatePriority),
    templateEstimateMinutes = templateEstimateMinutes,
    frequency = RecurrenceFrequency.valueOf(frequency),
    intervalValue = intervalValue,
    daysOfWeekMask = daysOfWeekMask,
    dayOfMonth = dayOfMonth,
    startDate = LocalDate.parse(startDate),
    endDate = endDate?.let(LocalDate::parse),
    maxOccurrences = maxOccurrences,
    timezoneId = ZoneId.of(timezoneId),
    dueTimeLocal = dueTimeLocal?.let(LocalTime::parse),
    revision = revision,
    isActive = isActive.toDbBoolean(),
    generatedCount = generatedCount,
    scheduledCursorDate = scheduledCursorDate?.let(LocalDate::parse),
    lastGeneratedDate = lastGeneratedDate?.let(LocalDate::parse),
    catchupSkippedThroughDate = catchupSkippedThroughDate?.let(LocalDate::parse),
    previousRuleId = previousRuleId,
    replacedByRuleId = replacedByRuleId,
    endedAtMs = endedAtMs,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs
)

fun RecurrenceRule.toEntity(): RecurrenceRuleEntity = RecurrenceRuleEntity(
    id = id,
    taskListId = taskListId,
    templateTitle = templateTitle,
    templateNotes = templateNotes,
    templateCategoryEmoji = templateCategoryEmoji,
    templateCategoryLabel = templateCategoryLabel,
    templatePriority = templatePriority.name,
    templateEstimateMinutes = templateEstimateMinutes,
    frequency = frequency.name,
    intervalValue = intervalValue,
    daysOfWeekMask = daysOfWeekMask,
    dayOfMonth = dayOfMonth,
    startDate = startDate.toString(),
    endDate = endDate?.toString(),
    maxOccurrences = maxOccurrences,
    timezoneId = timezoneId.id,
    dueTimeLocal = dueTimeLocal?.toString(),
    revision = revision,
    isActive = isActive.toDbInt(),
    generatedCount = generatedCount,
    scheduledCursorDate = scheduledCursorDate?.toString(),
    lastGeneratedDate = lastGeneratedDate?.toString(),
    catchupSkippedThroughDate = catchupSkippedThroughDate?.toString(),
    previousRuleId = previousRuleId,
    replacedByRuleId = replacedByRuleId,
    endedAtMs = endedAtMs,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs
)

fun RecurrenceTemplateSubtaskEntity.toDomain(): TemplateSubtask = TemplateSubtask(
    id = id,
    ruleId = ruleId,
    parentTemplateSubtaskId = parentTemplateSubtaskId,
    title = title,
    estimateMinutes = estimateMinutes,
    sortOrder = sortOrder,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs
)

fun TemplateSubtask.toEntity(): RecurrenceTemplateSubtaskEntity = RecurrenceTemplateSubtaskEntity(
    id = id,
    ruleId = ruleId,
    parentTemplateSubtaskId = parentTemplateSubtaskId,
    title = title,
    estimateMinutes = estimateMinutes,
    sortOrder = sortOrder,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs
)

fun ExecutionSessionEntity.toDomain(): ExecutionSession = ExecutionSession(
    id = id,
    taskId = taskId,
    subtaskId = subtaskId,
    taskTitleSnapshot = taskTitleSnapshot,
    taskListNameSnapshot = taskListNameSnapshot,
    subtaskTitleSnapshot = subtaskTitleSnapshot,
    occurrenceDateSnapshot = occurrenceDateSnapshot?.let(LocalDate::parse),
    state = ExecutionSessionState.valueOf(state),
    estimatedMinutesSnapshot = estimatedMinutesSnapshot,
    plannedDurationSeconds = plannedDurationSeconds,
    accumulatedElapsedSeconds = accumulatedElapsedSeconds,
    startedAtMs = startedAtMs,
    lastResumedAtMs = lastResumedAtMs,
    pausedAtMs = pausedAtMs,
    endedAtMs = endedAtMs
)

fun ExecutionSession.toEntity(): ExecutionSessionEntity = ExecutionSessionEntity(
    id = id,
    taskId = taskId,
    subtaskId = subtaskId,
    taskTitleSnapshot = taskTitleSnapshot,
    taskListNameSnapshot = taskListNameSnapshot,
    subtaskTitleSnapshot = subtaskTitleSnapshot,
    occurrenceDateSnapshot = occurrenceDateSnapshot?.toString(),
    state = state.name,
    estimatedMinutesSnapshot = estimatedMinutesSnapshot,
    plannedDurationSeconds = plannedDurationSeconds,
    accumulatedElapsedSeconds = accumulatedElapsedSeconds,
    startedAtMs = startedAtMs,
    lastResumedAtMs = lastResumedAtMs,
    pausedAtMs = pausedAtMs,
    endedAtMs = endedAtMs
)

fun TaskTemplateEntity.toDomain(): TaskTemplate = TaskTemplate(
    id = id,
    name = name,
    templateType = TemplateType.valueOf(templateType),
    isBuiltin = isBuiltin.toDbBoolean(),
    categoryEmoji = categoryEmoji,
    defaultPriority = TaskPriority.valueOf(defaultPriority),
    defaultEstimateMinutes = defaultEstimateMinutes,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs
)

fun TaskTemplate.toEntity(): TaskTemplateEntity = TaskTemplateEntity(
    id = id,
    name = name,
    templateType = templateType.name,
    isBuiltin = isBuiltin.toDbInt(),
    categoryEmoji = categoryEmoji,
    defaultPriority = defaultPriority.name,
    defaultEstimateMinutes = defaultEstimateMinutes,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs
)

fun TaskTemplateItemEntity.toDomain(): TaskTemplateItem = TaskTemplateItem(
    id = id,
    templateId = templateId,
    parentItemId = parentItemId,
    title = title,
    estimateMinutes = estimateMinutes,
    sortOrder = sortOrder
)

fun TaskTemplateItem.toEntity(): TaskTemplateItemEntity = TaskTemplateItemEntity(
    id = id,
    templateId = templateId,
    parentItemId = parentItemId,
    title = title,
    estimateMinutes = estimateMinutes,
    sortOrder = sortOrder
)

fun CustomToneEntity.toDomain(): CustomTone = CustomTone(
    id = id,
    name = name,
    styleInstruction = styleInstruction,
    examplesJson = examplesJson,
    isBuiltin = isBuiltin.toDbBoolean(),
    isFavorite = isFavorite.toDbBoolean(),
    sortOrder = sortOrder,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs
)

fun CustomTone.toEntity(): CustomToneEntity = CustomToneEntity(
    id = id,
    name = name,
    styleInstruction = styleInstruction,
    examplesJson = examplesJson,
    isBuiltin = isBuiltin.toDbInt(),
    isFavorite = isFavorite.toDbInt(),
    sortOrder = sortOrder,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs
)

fun ToolHistoryEntity.toDomain(): ToolHistoryEntry = ToolHistoryEntry(
    id = id,
    toolType = ToolType.valueOf(toolType),
    parentEntryId = parentEntryId,
    inputPayloadJson = inputPayloadJson,
    outputPayloadJson = outputPayloadJson,
    settingsJson = settingsJson,
    providerId = providerId,
    modelId = modelId,
    isPinned = isPinned.toDbBoolean(),
    createdAtMs = createdAtMs
)

fun ToolHistoryEntry.toEntity(): ToolHistoryEntity = ToolHistoryEntity(
    id = id,
    toolType = toolType.name,
    parentEntryId = parentEntryId,
    inputPayloadJson = inputPayloadJson,
    outputPayloadJson = outputPayloadJson,
    settingsJson = settingsJson,
    providerId = providerId,
    modelId = modelId,
    isPinned = isPinned.toDbInt(),
    createdAtMs = createdAtMs
)

fun AppMetadataEntity.toDomain(): AppMetadataEntry = AppMetadataEntry(
    key = key,
    value = value,
    updatedAtMs = updatedAtMs
)

fun AppMetadataEntry.toEntity(): AppMetadataEntity = AppMetadataEntity(
    key = key,
    value = value,
    updatedAtMs = updatedAtMs
)
