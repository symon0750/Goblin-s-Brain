package com.example.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.designsystem.ToolFoundationCard
import com.example.domain.model.ThemePreference

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val prefs by viewModel.uiState.collectAsStateWithLifecycle()
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        ToolFoundationCard(
            title = stringResource(R.string.nav_settings),
            subtitle = "Preferências locais, provedor de IA, histórico geral e backup/restauração.",
            stageBadge = stringResource(R.string.stage1_stub_badge),
            statusSummary = "DataStore conectado • Provedor ativo: ${prefs.activeAiProviderId}.",
            icon = Icons.Outlined.Settings,
            testTag = "screen_settings"
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Tema do aplicativo",
                    style = MaterialTheme.typography.titleMedium
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ThemeOptionChip(
                        label = "Sistema",
                        selected = prefs.themePreference == ThemePreference.SYSTEM,
                        onClick = { viewModel.onThemeSelected(ThemePreference.SYSTEM) },
                        testTag = "theme_chip_system"
                    )
                    ThemeOptionChip(
                        label = "Claro",
                        selected = prefs.themePreference == ThemePreference.LIGHT,
                        onClick = { viewModel.onThemeSelected(ThemePreference.LIGHT) },
                        testTag = "theme_chip_light"
                    )
                    ThemeOptionChip(
                        label = "Escuro",
                        selected = prefs.themePreference == ThemePreference.DARK,
                        onClick = { viewModel.onThemeSelected(ThemePreference.DARK) },
                        testTag = "theme_chip_dark"
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        modifier = Modifier.testTag(testTag)
    )
}
