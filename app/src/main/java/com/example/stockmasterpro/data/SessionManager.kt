// data/SessionManager.kt
package com.example.stockmasterpro.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

val Context.dataStore by preferencesDataStore(name = "session_preferences")

class SessionManager(private val context: Context) {

    companion object {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val USER_ID = stringPreferencesKey("user_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_DEPARTAMENTO = stringPreferencesKey("user_departamento")
        val USER_CARGO = stringPreferencesKey("user_cargo")
        val USER_ROL = stringPreferencesKey("user_rol")
        val REMEMBER_ME = booleanPreferencesKey("remember_me")
    }

    // Flujo para saber si el usuario está logueado
    val isLoggedIn: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[IS_LOGGED_IN] ?: false
        }

    // Guardar sesión
    suspend fun saveSession(user: UserProfile, rememberMe: Boolean = true) {
        context.dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = true
            preferences[USER_ID] = user.id
            preferences[USER_NAME] = user.nombre
            preferences[USER_EMAIL] = user.email
            preferences[USER_DEPARTAMENTO] = user.departamento
            preferences[USER_CARGO] = user.cargo
            preferences[USER_ROL] = user.rol.name
            preferences[REMEMBER_ME] = rememberMe
        }
    }

    // Verificar si hay sesión activa
    suspend fun hasActiveSession(): Boolean {
        val preferences = context.dataStore.data.first()
        return preferences[IS_LOGGED_IN] == true && (preferences[REMEMBER_ME] ?: false)
    }

    // Cerrar sesión
    suspend fun logout() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    // Obtener usuario guardado (si existe)
    suspend fun getSavedUser(): UserProfile? {
        val preferences = context.dataStore.data.first()
        return if (preferences[IS_LOGGED_IN] == true) {
            UserProfile(
                id = preferences[USER_ID] ?: return null,
                nombre = preferences[USER_NAME] ?: return null,
                email = preferences[USER_EMAIL] ?: return null,
                departamento = preferences[USER_DEPARTAMENTO] ?: "",
                cargo = preferences[USER_CARGO] ?: "",
                telefono = null,
                fechaIngreso = "",
                rol = when (preferences[USER_ROL]) {
                    "ADMINISTRADOR" -> UserRole.ADMINISTRADOR
                    "SUPERVISOR" -> UserRole.SUPERVISOR
                    "OPERADOR" -> UserRole.OPERADOR
                    else -> UserRole.INVITADO
                }
            )
        } else null
    }
}