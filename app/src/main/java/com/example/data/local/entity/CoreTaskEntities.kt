package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "task_lists")
data class TaskListEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int,
    @ColumnInfo(name = "is_archived")
    val isArchived: Int = 0,
    @ColumnInfo(name = "created_at_ms")
    val createdAtMs: Long,
    @ColumnInfo(name = "updated_at_ms")
    val updatedAtMs: Long
)

@Entity(
    tableName = "recurrence_rules",
    foreignKeys = [
        ForeignKey(
            entity = TaskListEntity::class,
            parentColumns = ["id"],
            childColumns = ["task_list_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = RecurrenceRuleEntity::class,
            parentColumns = ["id"],
            childColumns = ["previous_rule_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = RecurrenceRuleEntity::class,
            parentColumns = ["id"],
            childColumns = ["replaced_by_rule_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["is_active", "task_list_id"]),
        Index(value = ["task_list_id"]),
        Index(value = ["previous_rule_id"]),
        Index(value = ["replaced_by_rule_id"])
    ]
)
data class RecurrenceRuleEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "task_list_id")
    val taskListId: String,
    @ColumnInfo(name = "template_title")
    val templateTitle: String,
    @ColumnInfo(name = "template_notes")
    val templateNotes: String? = null,
    @ColumnInfo(name = "template_category_emoji")
    val templateCategoryEmoji: String? = null,
    @ColumnInfo(name = "template_category_label")
    val templateCategoryLabel: String? = null,
    @ColumnInfo(name = "template_priority")
    val templatePriority: String = "NONE",
    @ColumnInfo(name = "template_estimate_minutes")
    val templateEstimateMinutes: Int? = null,
    @ColumnInfo(name = "frequency")
    val frequency: String,
    @ColumnInfo(name = "interval_value")
    val intervalValue: Int = 1,
    @ColumnInfo(name = "days_of_week_mask")
    val daysOfWeekMask: Int = 0,
    @ColumnInfo(name = "day_of_month")
    val dayOfMonth: Int? = null,
    @ColumnInfo(name = "start_date")
    val startDate: String,
    @ColumnInfo(name = "end_date")
    val endDate: String? = null,
    @ColumnInfo(name = "max_occurrences")
    val maxOccurrences: Int? = null,
    @ColumnInfo(name = "timezone_id")
    val timezoneId: String,
    @ColumnInfo(name = "due_time_local")
    val dueTimeLocal: String? = null,
    @ColumnInfo(name = "revision")
    val revision: Int = 1,
    @ColumnInfo(name = "is_active")
    val isActive: Int = 1,
    @ColumnInfo(name = "generated_count")
    val generatedCount: Int = 0,
    @ColumnInfo(name = "scheduled_cursor_date")
    val scheduledCursorDate: String? = null,
    @ColumnInfo(name = "last_generated_date")
    val lastGeneratedDate: String? = null,
    @ColumnInfo(name = "catchup_skipped_through_date")
    val catchupSkippedThroughDate: String? = null,
    @ColumnInfo(name = "previous_rule_id")
    val previousRuleId: String? = null,
    @ColumnInfo(name = "replaced_by_rule_id")
    val replacedByRuleId: String? = null,
    @ColumnInfo(name = "ended_at_ms")
    val endedAtMs: Long? = null,
    @ColumnInfo(name = "created_at_ms")
    val createdAtMs: Long,
    @ColumnInfo(name = "updated_at_ms")
    val updatedAtMs: Long
)

@Entity(
    tableName = "recurrence_template_subtasks",
    foreignKeys = [
        ForeignKey(
            entity = RecurrenceRuleEntity::class,
            parentColumns = ["id"],
            childColumns = ["rule_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = RecurrenceTemplateSubtaskEntity::class,
            parentColumns = ["id", "rule_id"],
            childColumns = ["parent_template_subtask_id", "rule_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["id", "rule_id"], unique = true),
        Index(value = ["rule_id", "parent_template_subtask_id", "sort_order"]),
        Index(value = ["parent_template_subtask_id", "rule_id"])
    ]
)
data class RecurrenceTemplateSubtaskEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "rule_id")
    val ruleId: String,
    @ColumnInfo(name = "parent_template_subtask_id")
    val parentTemplateSubtaskId: String? = null,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "estimate_minutes")
    val estimateMinutes: Int? = null,
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int,
    @ColumnInfo(name = "created_at_ms")
    val createdAtMs: Long,
    @ColumnInfo(name = "updated_at_ms")
    val updatedAtMs: Long
)

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = TaskListEntity::class,
            parentColumns = ["id"],
            childColumns = ["task_list_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = RecurrenceRuleEntity::class,
            parentColumns = ["id"],
            childColumns = ["recurrence_rule_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["recurrence_rule_id", "occurrence_date"], unique = true),
        Index(value = ["task_list_id", "status", "sort_order"]),
        Index(value = ["task_list_id", "category_emoji", "status"]),
        Index(value = ["status", "due_date"]),
        Index(value = ["recurrence_rule_id", "status", "completed_at_ms"])
    ]
)
data class TaskEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "task_list_id")
    val taskListId: String,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "notes")
    val notes: String? = null,
    @ColumnInfo(name = "category_emoji")
    val categoryEmoji: String? = null,
    @ColumnInfo(name = "category_label")
    val categoryLabel: String? = null,
    @ColumnInfo(name = "estimate_minutes")
    val estimateMinutes: Int? = null,
    @ColumnInfo(name = "priority")
    val priority: String = "NONE",
    @ColumnInfo(name = "due_date")
    val dueDate: String? = null,
    @ColumnInfo(name = "due_time")
    val dueTime: String? = null,
    @ColumnInfo(name = "status")
    val status: String = "ACTIVE",
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int,
    @ColumnInfo(name = "recurrence_rule_id")
    val recurrenceRuleId: String? = null,
    @ColumnInfo(name = "rule_snapshot_title")
    val ruleSnapshotTitle: String? = null,
    @ColumnInfo(name = "occurrence_date")
    val occurrenceDate: String? = null,
    @ColumnInfo(name = "occurrence_index")
    val occurrenceIndex: Int? = null,
    @ColumnInfo(name = "source_rule_revision")
    val sourceRuleRevision: Int? = null,
    @ColumnInfo(name = "is_detached_override")
    val isDetachedOverride: Int = 0,
    @ColumnInfo(name = "completed_at_ms")
    val completedAtMs: Long? = null,
    @ColumnInfo(name = "skipped_at_ms")
    val skippedAtMs: Long? = null,
    @ColumnInfo(name = "deleted_at_ms")
    val deletedAtMs: Long? = null,
    @ColumnInfo(name = "created_at_ms")
    val createdAtMs: Long,
    @ColumnInfo(name = "updated_at_ms")
    val updatedAtMs: Long
)

@Entity(
    tableName = "subtasks",
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["task_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SubtaskEntity::class,
            parentColumns = ["id", "task_id"],
            childColumns = ["parent_subtask_id", "task_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["id", "task_id"], unique = true),
        Index(value = ["task_id", "parent_subtask_id", "sort_order"]),
        Index(value = ["parent_subtask_id", "task_id"])
    ]
)
data class SubtaskEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "task_id")
    val taskId: String,
    @ColumnInfo(name = "parent_subtask_id")
    val parentSubtaskId: String? = null,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "estimate_minutes")
    val estimateMinutes: Int? = null,
    @ColumnInfo(name = "is_completed")
    val isCompleted: Int = 0,
    @ColumnInfo(name = "completed_at_ms")
    val completedAtMs: Long? = null,
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int,
    @ColumnInfo(name = "created_at_ms")
    val createdAtMs: Long,
    @ColumnInfo(name = "updated_at_ms")
    val updatedAtMs: Long
)
