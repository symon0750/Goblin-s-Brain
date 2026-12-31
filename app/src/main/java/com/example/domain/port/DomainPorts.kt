package com.example.domain.port

import com.example.core.common.AppResult
import com.example.domain.model.ExportFormat
import com.example.domain.model.TaskItem
import com.example.domain.model.TaskList
import kotlinx.coroutines.flow.Flow

interface TransactionRunner {
    suspend fun <T> inTransaction(block: suspend () -> T): T
}

interface AiProvider {
    val providerId: String
    val modelId: String
    val isConfigured: Boolean

    suspend fun generateStructuredJson(
        systemPrompt: String,
        userPrompt: String
    ): AppResult<String>
}

interface AiGateway {
    val activeProviderId: String
    val isConfigured: Boolean

    suspend fun executeSemanticPrompt(
        operationName: String,
        systemPrompt: String,
        userPrompt: String
    ): AppResult<String>
}

sealed interface SpeechTranscriptionEvent {
    data object Idle : SpeechTranscriptionEvent
    data object Listening : SpeechTranscriptionEvent
    data class Partial(val text: String) : SpeechTranscriptionEvent
    data class Final(val text: String) : SpeechTranscriptionEvent
    data class Error(val message: String, val isPermanentPermissionDenial: Boolean = false) :
        SpeechTranscriptionEvent
}

interface SpeechTranscriber {
    val isAvailable: Boolean
    fun observeEvents(): Flow<SpeechTranscriptionEvent>
    suspend fun startListening(localeTag: String = "pt-BR"): AppResult<Unit>
    suspend fun stopListening(): AppResult<Unit>
    suspend fun cancel(): AppResult<Unit>
}

interface ExportWriter {
    suspend fun exportList(
        list: TaskList,
        tasks: List<TaskItem>,
        format: ExportFormat
    ): AppResult<String>
}

interface BackupStorage {
    suspend fun writeBackup(contentJson: String, targetUri: String): AppResult<Unit>
    suspend fun readBackup(sourceUri: String): AppResult<String>
}
