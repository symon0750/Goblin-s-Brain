package com.example.core.common

/**
 * Pure Kotlin error hierarchy covering network, AI, speech, storage, backup, and database errors.
 * No failure in AI, parsing, network, or speech may clear user input or silently mutate persisted data.
 */
sealed interface AppError {
    data object NetworkUnavailable : AppError
    data object AiTimeout : AppError
    data object AiRateLimited : AppError
    data class AiInvalidResponse(val rawSummary: String) : AppError
    data object AiProviderNotConfigured : AppError
    data object AiSafetyRefusal : AppError

    data class SpeechPermissionDenied(val permanently: Boolean) : AppError
    data object SpeechUnavailable : AppError
    data object SpeechNoMatch : AppError
    data class SpeechAudioError(val detail: String) : AppError

    data class StorageReadError(val detail: String) : AppError
    data class StorageWriteError(val detail: String) : AppError
    data class BackupCorrupted(val reason: String) : AppError
    data class BackupVersionUnsupported(val version: Int) : AppError

    data class DatabaseConstraintError(val detail: String) : AppError
    data class EntityNotFound(val entity: String, val id: String) : AppError
    data class UnsupportedInCurrentStage(val feature: String) : AppError
}
