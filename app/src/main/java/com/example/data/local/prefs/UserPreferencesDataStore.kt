package com.example.data.local.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.ThemePreference
import com.example.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "goblins_brain_preferences"
)

class UserPreferencesDataStore(
    private val context: Context
) {
    private object Keys {
        val THEME = stringPreferencesKey("theme_preference")
        val ACTIVE_AI_PROVIDER = stringPreferencesKey("active_ai_provider_id")
        val LAST_SELECTED_ROUTE = stringPreferencesKey("last_selected_route")
    }

    fun observe(): Flow<UserPreferences> = context.userPreferencesDataStore.data.map { prefs ->
        val rawTheme = prefs[Keys.THEME]
        val theme = runCatching { rawTheme?.let(ThemePreference::valueOf) }.getOrNull()
            ?: ThemePreference.SYSTEM
        UserPreferences(
            themePreference = theme,
            activeAiProviderId = prefs[Keys.ACTIVE_AI_PROVIDER] ?: DEFAULT_AI_PROVIDER_ID,
            lastSelectedRoute = prefs[Keys.LAST_SELECTED_ROUTE] ?: DEFAULT_ROUTE
        )
    }

    suspend fun setTheme(theme: ThemePreference) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.THEME] = theme.name
        }
    }

    suspend fun setActiveAiProvider(providerId: String) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_AI_PROVIDER] = providerId
        }
    }

    suspend fun setLastSelectedRoute(route: String) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.LAST_SELECTED_ROUTE] = route
        }
    }

    companion object {
        const val DEFAULT_AI_PROVIDER_ID = "disabled_offline"
        const val DEFAULT_ROUTE = "magic_todo"
    }
}
