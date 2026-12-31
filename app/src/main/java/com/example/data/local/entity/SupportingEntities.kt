package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "execution_sessions",
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["task_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = SubtaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["subtask_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["task_id", "ended_at_ms"]),
        Index(value = ["state", "ended_at_ms"]),
        Index(value = ["subtask_id"])
    ]
)
data class ExecutionSessionEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "task_id")
    val taskId: String? = null,
    @ColumnInfo(name = "subtask_id")
    val subtaskId: String? = null,
    @ColumnInfo(name = "task_title_snapshot")
    val taskTitleSnapshot: String,
    @ColumnInfo(name = "task_list_name_snapshot")
    val taskListNameSnapshot: String,
    @ColumnInfo(name = "subtask_title_snapshot")
    val subtaskTitleSnapshot: String? = null,
    @ColumnInfo(name = "occurrence_date_snapshot")
    val occurrenceDateSnapshot: String? = null,
    @ColumnInfo(name = "state")
    val state: String,
    @ColumnInfo(name = "estimated_minutes_snapshot")
    val estimatedMinutesSnapshot: Int? = null,
    @ColumnInfo(name = "planned_duration_seconds")
    val plannedDurationSeconds: Long,
    @ColumnInfo(name = "accumulated_elapsed_seconds")
    val accumulatedElapsedSeconds: Long,
    @ColumnInfo(name = "started_at_ms")
    val startedAtMs: Long,
    @ColumnInfo(name = "last_resumed_at_ms")
    val lastResumedAtMs: Long? = null,
    @ColumnInfo(name = "paused_at_ms")
    val pausedAtMs: Long? = null,
    @ColumnInfo(name = "ended_at_ms")
    val endedAtMs: Long? = null
)

@Entity(tableName = "task_templates")
data class TaskTemplateEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "template_type")
    val templateType: String,
    @ColumnInfo(name = "is_builtin")
    val isBuiltin: Int = 0,
    @ColumnInfo(name = "category_emoji")
    val categoryEmoji: String? = null,
    @ColumnInfo(name = "default_priority")
    val defaultPriority: String = "NONE",
    @ColumnInfo(name = "default_estimate_minutes")
    val defaultEstimateMinutes: Int? = null,
    @ColumnInfo(name = "created_at_ms")
    val createdAtMs: Long,
    @ColumnInfo(name = "updated_at_ms")
    val updatedAtMs: Long
)

@Entity(
    tableName = "task_template_items",
    foreignKeys = [
        ForeignKey(
            entity = TaskTemplateEntity::class,
            parentColumns = ["id"],
            childColumns = ["template_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TaskTemplateItemEntity::class,
            parentColumns = ["id", "template_id"],
            childColumns = ["parent_item_id", "template_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["id", "template_id"], unique = true),
        Index(value = ["template_id", "parent_item_id", "sort_order"]),
        Index(value = ["parent_item_id", "template_id"])
    ]
)
data class TaskTemplateItemEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "template_id")
    val templateId: String,
    @ColumnInfo(name = "parent_item_id")
    val parentItemId: String? = null,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "estimate_minutes")
    val estimateMinutes: Int? = null,
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int
)

@Entity(tableName = "custom_tones")
data class CustomToneEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "style_instruction")
    val styleInstruction: String,
    @ColumnInfo(name = "examples_json")
    val examplesJson: String,
    @ColumnInfo(name = "is_builtin")
    val isBuiltin: Int = 0,
    @ColumnInfo(name = "is_favorite")
    val isFavorite: Int = 0,
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int,
    @ColumnInfo(name = "created_at_ms")
    val createdAtMs: Long,
    @ColumnInfo(name = "updated_at_ms")
    val updatedAtMs: Long
)

@Entity(
    tableName = "tool_history",
    foreignKeys = [
        ForeignKey(
            entity = ToolHistoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["parent_entry_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["tool_type", "created_at_ms"]),
        Index(value = ["parent_entry_id"])
    ]
)
data class ToolHistoryEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "tool_type")
    val toolType: String,
    @ColumnInfo(name = "parent_entry_id")
    val parentEntryId: String? = null,
    @ColumnInfo(name = "input_payload_json")
    val inputPayloadJson: String,
    @ColumnInfo(name = "output_payload_json")
    val outputPayloadJson: String,
    @ColumnInfo(name = "settings_json")
    val settingsJson: String,
    @ColumnInfo(name = "provider_id")
    val providerId: String,
    @ColumnInfo(name = "model_id")
    val modelId: String,
    @ColumnInfo(name = "is_pinned")
    val isPinned: Int = 0,
    @ColumnInfo(name = "created_at_ms")
    val createdAtMs: Long
)

@Entity(tableName = "app_metadata")
data class AppMetadataEntity(
    @PrimaryKey
    @ColumnInfo(name = "key")
    val key: String,
    @ColumnInfo(name = "value")
    val value: String,
    @ColumnInfo(name = "updated_at_ms")
    val updatedAtMs: Long
)
