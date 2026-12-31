package com.example.data.speech

import com.example.core.common.AppError
import com.example.core.common.AppResult
import com.example.domain.port.SpeechTranscriber
import com.example.domain.port.SpeechTranscriptionEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Stage 1 placeholder adapter for SpeechTranscriber.
 * Real AndroidSpeechTranscriber (pt-BR) is scheduled for Stage 6 (ADR-006).
 */
class UnavailableSpeechTranscriber : SpeechTranscriber {
    private val events = MutableStateFlow<SpeechTranscriptionEvent>(SpeechTranscriptionEvent.Idle)

    override val isAvailable: Boolean = false

    override fun observeEvents(): Flow<SpeechTranscriptionEvent> = events.asStateFlow()

    override suspend fun startListening(localeTag: String): AppResult<Unit> =
        AppResult.Failure(AppError.SpeechUnavailable)

    override suspend fun stopListening(): AppResult<Unit> = AppResult.Success(Unit)

    override suspend fun cancel(): AppResult<Unit> {
        events.value = SpeechTranscriptionEvent.Idle
        return AppResult.Success(Unit)
    }
}
