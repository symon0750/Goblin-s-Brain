package com.example.feature.chef

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Restaurant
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
fun ChefScreen(
    viewModel: ChefViewModel,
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
            title = stringResource(R.string.tool_chef),
            subtitle = "Sugestão de receitas a partir de ingredientes, equipamentos e nível de habilidade.",
            stageBadge = stringResource(R.string.stage1_stub_badge),
            statusSummary = "Histórico conectado: ${state.historyCount} registro(s). Implementação completa na Etapa 6.",
            icon = Icons.Outlined.Restaurant,
            testTag = "screen_chef"
        )
    }
}
