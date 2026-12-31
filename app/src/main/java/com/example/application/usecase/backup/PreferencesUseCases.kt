package com.example.application.usecase.backup

import com.example.domain.model.ThemePreference
import com.example.domain.model.UserPreferences
import com.example.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow

class ObserveUserPreferencesUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    operator fun invoke(): Flow<UserPreferences> = preferencesRepository.observePreferences()
}

class UpdateThemePreferenceUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    suspend operator fun invoke(theme: ThemePreference) {
        preferencesRepository.updateTheme(theme)
    }
}

class UpdateLastRouteUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    suspend operator fun invoke(route: String) {
        preferencesRepository.updateLastSelectedRoute(route)
    }
}
