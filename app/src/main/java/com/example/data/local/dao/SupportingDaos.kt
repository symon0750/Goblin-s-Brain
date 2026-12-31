package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.example.data.local.entity.AppMetadataEntity
import com.example.data.local.entity.CustomToneEntity
import com.example.data.local.entity.ExecutionSessionEntity
import com.example.data.local.entity.TaskTemplateEntity
import com.example.data.local.entity.TaskTemplateItemEntity
import com.example.data.local.entity.ToolHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExecutionSessionDao {
    @Query(
        "SELECT * FROM execution_sessions " +
            "WHERE state IN ('RUNNING', 'PAUSED') LIMIT 1"
    )
    fun observeOpen(): Flow<ExecutionSessionEntity?>

    @Query(
        "SELECT * FROM execution_sessions " +
            "WHERE state IN ('COMPLETED', 'INTERRUPTED', 'ABANDONED') " +
            "ORDER BY ended_at_ms DESC LIMIT :limit OFFSET :offset"
    )
    fun observeHistory(limit: Int, offset: Int): Flow<List<ExecutionSessionEntity>>

    @Query(
        "SELECT * FROM execution_sessions " +
            "WHERE task_id = :taskId AND state IN ('RUNNING', 'PAUSED') LIMIT 1"
    )
    suspend fun findOpenByTaskId(taskId: String): ExecutionSessionEntity?

    @Query("SELECT * FROM execution_sessions WHERE id = :id")
    suspend fun findById(id: String): ExecutionSessionEntity?

    @Upsert
    suspend fun upsert(entity: ExecutionSessionEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: ExecutionSessionEntity)
}

@Dao
interface TaskTemplateDao {
    @Query("SELECT * FROM task_templates ORDER BY name ASC")
    fun observeAll(): Flow<List<TaskTemplateEntity>>

    @Upsert
    suspend fun upsert(entity: TaskTemplateEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: TaskTemplateEntity)
}

@Dao
interface TaskTemplateItemDao {
    @Query(
        "SELECT * FROM task_template_items " +
            "WHERE template_id = :templateId ORDER BY parent_item_id, sort_order ASC"
    )
    fun observeByTemplateId(templateId: String): Flow<List<TaskTemplateItemEntity>>

    @Upsert
    suspend fun upsert(entity: TaskTemplateItemEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: TaskTemplateItemEntity)
}

@Dao
interface CustomToneDao {
    @Query("SELECT * FROM custom_tones ORDER BY is_favorite DESC, sort_order ASC")
    fun observeAll(): Flow<List<CustomToneEntity>>

    @Upsert
    suspend fun upsert(entity: CustomToneEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: CustomToneEntity)
}

@Dao
interface ToolHistoryDao {
    @Query(
        "SELECT * FROM tool_history " +
            "WHERE (:toolType IS NULL OR tool_type = :toolType) " +
            "ORDER BY created_at_ms DESC LIMIT :limit OFFSET :offset"
    )
    fun observe(toolType: String?, limit: Int, offset: Int): Flow<List<ToolHistoryEntity>>

    @Query("SELECT * FROM tool_history WHERE id = :id")
    suspend fun findById(id: String): ToolHistoryEntity?

    @Upsert
    suspend fun upsert(entity: ToolHistoryEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: ToolHistoryEntity)

    @Query("DELETE FROM tool_history WHERE id = :id")
    suspend fun deleteById(id: String): Int
}

@Dao
interface AppMetadataDao {
    @Query("SELECT * FROM app_metadata WHERE `key` = :key")
    suspend fun findByKey(key: String): AppMetadataEntity?

    @Upsert
    suspend fun upsert(entity: AppMetadataEntity)
}
