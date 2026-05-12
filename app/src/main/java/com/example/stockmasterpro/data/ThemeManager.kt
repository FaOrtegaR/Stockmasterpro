// data/ThemeManager.kt
package com.example.stockmasterpro.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.themeDataStore by preferencesDataStore(name = "theme_preferences")

class ThemeManager(private val context: Context) {

    companion object {
        val DARK_MODE_ENABLED = booleanPreferencesKey("dark_mode_enabled")
        val FOLLOW_SYSTEM = booleanPreferencesKey("follow_system")
    }

    val isDarkMode: Flow<Boolean> = context.themeDataStore.data
        .map { preferences ->
            preferences[DARK_MODE_ENABLED] ?: false
        }

    val isFollowingSystem: Flow<Boolean> = context.themeDataStore.data
        .map { preferences ->
            preferences[FOLLOW_SYSTEM] ?: true
        }

    suspend fun setDarkMode(enabled: Boolean) {
        context.themeDataStore.edit { preferences ->
            preferences[DARK_MODE_ENABLED] = enabled
        }
    }

    suspend fun setFollowSystem(enabled: Boolean) {
        context.themeDataStore.edit { preferences ->
            preferences[FOLLOW_SYSTEM] = enabled
        }
    }

    suspend fun getCurrentThemePreference(): Boolean {
        val followSystem = isFollowingSystem.first()
        return if (followSystem) {
            false // Usar sistema
        } else {
            isDarkMode.first()
        }
    }
}