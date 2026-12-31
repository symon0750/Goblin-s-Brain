package com.example.feature.estimator

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.designsystem.ToolFoundationCard

@Composable
fun EstimatorScreen(
    viewModel: EstimatorViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        ToolFoundationCard(
            title = stringResource(R.string.tool_estimator),
            subtitle = "Estimativa de duração para atividades com opção de aplicar no Magic ToDo.",
            stageBadge = stringResource(R.string.stage1_stub_badge),
            statusSummary = "Histórico conectado: ${state.historyCount} registro(s). Integração de IA será implementada na Etapa 3.",
            icon = Icons.Outlined.HourglassTop,
            testTag = "screen_estimator"
        )
    }
}
