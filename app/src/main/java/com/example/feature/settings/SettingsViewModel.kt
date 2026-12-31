package com.example.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.application.usecase.backup.ObserveUserPreferencesUseCase
import com.example.application.usecase.backup.UpdateThemePreferenceUseCase
import com.example.domain.model.ThemePreference
import com.example.domain.model.UserPreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    observeUserPreferencesUseCase: ObserveUserPreferencesUseCase,
    private val updateThemePreferenceUseCase: UpdateThemePreferenceUseCase
) : ViewModel() {
    val uiState: StateFlow<UserPreferences> = observeUserPreferencesUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences()
        )

    fun onThemeSelected(theme: ThemePreference) {
        viewModelScope.launch {
            updateThemePreferenceUseCase(theme)
        }
    }
}
