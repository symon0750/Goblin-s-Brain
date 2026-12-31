package com.example.data.export

import com.example.core.common.AppError
import com.example.core.common.AppResult
import com.example.domain.model.ExportFormat
import com.example.domain.model.TaskItem
import com.example.domain.model.TaskList
import com.example.domain.port.BackupStorage
import com.example.domain.port.ExportWriter

/**
 * Stage 1 placeholder adapters for ExportWriter and BackupStorage.
 * Codecs are implemented in Stage 2 (export) and Stage 6 (backup SHA-256).
 */
class DeferredExportWriter : ExportWriter {
    override suspend fun exportList(
        list: TaskList,
        tasks: List<TaskItem>,
        format: ExportFormat
    ): AppResult<String> = AppResult.Failure(AppError.UnsupportedInCurrentStage("export:$format"))
}

class DeferredBackupStorage : BackupStorage {
    override suspend fun writeBackup(contentJson: String, targetUri: String): AppResult<Unit> =
        AppResult.Failure(AppError.UnsupportedInCurrentStage("backup_write"))

    override suspend fun readBackup(sourceUri: String): AppResult<String> =
        AppResult.Failure(AppError.UnsupportedInCurrentStage("backup_read"))
}
