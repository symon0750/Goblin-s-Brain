package com.example.feature.magictodo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckBox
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
fun MagicToDoScreen(
    viewModel: MagicToDoViewModel,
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
            title = stringResource(R.string.tool_magic_todo),
            subtitle = "Listas independentes, tarefas com subtarefas multinível, filtros e recorrência.",
            stageBadge = stringResource(R.string.stage1_stub_badge),
            statusSummary = "Persistência local conectada: ${state.listCount} aba(s) • ${state.activeRecurrenceRuleCount} série(s) recorrente(s) ativa(s). CRUD completo será implementado na Etapa 2.",
            icon = Icons.Outlined.CheckBox,
            testTag = "screen_magic_todo"
        )
    }
}
