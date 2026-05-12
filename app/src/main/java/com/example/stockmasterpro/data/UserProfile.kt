// data/UserProfile.kt
package com.example.stockmasterpro.data

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

data class UserProfile(
    val id: String,
    val nombre: String,
    val email: String,
    val avatar: String? = null,
    val departamento: String,
    val cargo: String,
    val telefono: String? = null,
    val fechaIngreso: String,
    val rol: UserRole
)

enum class UserRole {
    ADMINISTRADOR,
    SUPERVISOR,
    OPERADOR,
    INVITADO
}

// Datos de ejemplo con estado mutable
object MockUser {

    // Estado mutable para el usuario actual
    var currentUser by mutableStateOf<UserProfile>(
        UserProfile(
            id = "1",
            nombre = "María Eugenia Nabalon",
            email = "mnabalon@ofimundo.cl",
            departamento = "Tecnología e Innovación",
            cargo = "Gerente de Tecnología e Innovación",
            telefono = "+56 9 1234 5678",
            fechaIngreso = "15/01/2026",
            rol = UserRole.SUPERVISOR
        )
    )
        private set

    // ✅ NO NECESITAMOS getCurrentUser() - usamos currentUser directamente

    // Función para actualizar usuario
    fun updateUser(updatedUser: UserProfile) {
        currentUser = updatedUser
        println("✅ Usuario actualizado: ${updatedUser.nombre}")
    }
}