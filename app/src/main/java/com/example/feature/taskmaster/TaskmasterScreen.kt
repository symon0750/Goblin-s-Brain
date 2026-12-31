package com.example.feature.taskmaster

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Timer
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
fun TaskmasterScreen(
    viewModel: TaskmasterViewModel,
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
            title = stringResource(R.string.tool_taskmaster),
            subtitle = "Execução guiada de uma tarefa por vez com temporizador persistido.",
            stageBadge = stringResource(R.string.stage1_stub_badge),
            statusSummary = "Tabela execution_sessions pronta (sessão aberta: ${if (state.hasOpenSession) "sim" else "nenhuma"}). Motor de execução será implementado na Etapa 4.",
            icon = Icons.Outlined.Timer,
            testTag = "screen_taskmaster"
        )
    }
}
