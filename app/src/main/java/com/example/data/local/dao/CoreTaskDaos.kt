package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.example.data.local.entity.RecurrenceRuleEntity
import com.example.data.local.entity.RecurrenceTemplateSubtaskEntity
import com.example.data.local.entity.SubtaskEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.TaskListEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskListDao {
    @Query("SELECT * FROM task_lists WHERE is_archived = 0 ORDER BY sort_order ASC")
    fun observeActive(): Flow<List<TaskListEntity>>

    @Upsert
    suspend fun upsert(entity: TaskListEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: TaskListEntity)

    @Query("DELETE FROM task_lists WHERE id = :id")
    suspend fun deleteById(id: String): Int
}

@Dao
interface RecurrenceRuleDao {
    @Query("SELECT * FROM recurrence_rules WHERE is_active = 1 ORDER BY created_at_ms DESC")
    fun observeActive(): Flow<List<RecurrenceRuleEntity>>

    @Query("SELECT * FROM recurrence_rules WHERE id = :id")
    suspend fun findById(id: String): RecurrenceRuleEntity?

    @Upsert
    suspend fun upsert(entity: RecurrenceRuleEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: RecurrenceRuleEntity)

    @Query("DELETE FROM recurrence_rules WHERE id = :id")
    suspend fun deleteById(id: String): Int
}

@Dao
interface RecurrenceTemplateSubtaskDao {
    @Query(
        "SELECT * FROM recurrence_template_subtasks " +
            "WHERE rule_id = :ruleId ORDER BY parent_template_subtask_id, sort_order ASC"
    )
    fun observeByRuleId(ruleId: String): Flow<List<RecurrenceTemplateSubtaskEntity>>

    @Upsert
    suspend fun upsert(entity: RecurrenceTemplateSubtaskEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: RecurrenceTemplateSubtaskEntity)
}

@Dao
interface TaskDao {
    @Query(
        "SELECT * FROM tasks " +
            "WHERE task_list_id = :taskListId AND status = 'ACTIVE' " +
            "ORDER BY sort_order ASC"
    )
    fun observeActiveByList(taskListId: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun findById(id: String): TaskEntity?

    @Upsert
    suspend fun upsert(entity: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteById(id: String): Int
}

@Dao
interface SubtaskDao {
    @Query(
        "SELECT * FROM subtasks " +
            "WHERE task_id = :taskId ORDER BY parent_subtask_id, sort_order ASC"
    )
    fun observeByTaskId(taskId: String): Flow<List<SubtaskEntity>>

    @Upsert
    suspend fun upsert(entity: SubtaskEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: SubtaskEntity)

    @Query("DELETE FROM subtasks WHERE id = :id")
    suspend fun deleteById(id: String): Int
}
