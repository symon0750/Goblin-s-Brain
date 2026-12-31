package com.example.data.ai

import com.example.core.common.AppError
import com.example.core.common.AppResult
import com.example.domain.port.AiGateway
import com.example.domain.port.AiProvider

/**
 * Controlled offline AI provider used during Stage 1 before Stage 3 provider selection (ADR-005).
 */
class DisabledOfflineAiProvider : AiProvider {
    override val providerId: String = "disabled_offline"
    override val modelId: String = "none"
    override val isConfigured: Boolean = false

    override suspend fun generateStructuredJson(
        systemPrompt: String,
        userPrompt: String
    ): AppResult<String> = AppResult.Failure(AppError.AiProviderNotConfigured)
}

class AiGatewayImpl(
    private val provider: AiProvider
) : AiGateway {
    override val activeProviderId: String get() = provider.providerId
    override val isConfigured: Boolean get() = provider.isConfigured

    override suspend fun executeSemanticPrompt(
        operationName: String,
        systemPrompt: String,
        userPrompt: String
    ): AppResult<String> = provider.generateStructuredJson(systemPrompt, userPrompt)
}
