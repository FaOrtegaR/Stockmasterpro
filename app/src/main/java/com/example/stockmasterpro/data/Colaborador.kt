// data/Colaborador.kt
package com.example.stockmasterpro.data

data class Colaborador(
    val id: String,
    val nombre: String,
    val email: String,
    val departamento: String,
    val cargo: String,
    val avatar: String? = null
)

// Datos de ejemplo
object MockColaboradores {
    fun getColaboradores(): List<Colaborador> {
        return listOf(
            Colaborador(
                id = "1",
                nombre = "Carlos Rodríguez",
                email = "crodriguez@ofimundo.cl",
                departamento = "Desarrollo",
                cargo = "Desarrollador Senior"
            ),
            Colaborador(
                id = "2",
                nombre = "María González",
                email = "mgonzalez@ofimundo.cl",
                departamento = "Diseño",
                cargo = "Diseñadora UX/UI"
            ),
            Colaborador(
                id = "3",
                nombre = "Juan Pérez",
                email = "jperez@ofimundo.cl",
                departamento = "Ventas",
                cargo = "Ejecutivo de Ventas"
            ),
            Colaborador(
                id = "4",
                nombre = "Ana López",
                email = "alopez@ofimundo.cl",
                departamento = "Marketing",
                cargo = "Community Manager"
            ),
            Colaborador(
                id = "5",
                nombre = "Pedro Sánchez",
                email = "psanchez@ofimundo.cl",
                departamento = "Tecnología",
                cargo = "Soporte TI"
            ),
            Colaborador(
                id = "6",
                nombre = "Laura Martínez",
                email = "lmartinez@ofimundo.cl",
                departamento = "Recursos Humanos",
                cargo = "Analista RRHH"
            ),
            Colaborador(
                id = "7",
                nombre = "Diego Torres",
                email = "dtorres@ofimundo.cl",
                departamento = "Administración",
                cargo = "Contador"
            ),
            Colaborador(
                id = "8",
                nombre = "Valentina Castro",
                email = "vcastro@ofimundo.cl",
                departamento = "Desarrollo",
                cargo = "Desarrolladora Junior"
            )
        )
    }

    fun searchColaboradores(query: String): List<Colaborador> {
        if (query.isBlank()) return getColaboradores()

        val lowerQuery = query.lowercase()
        return getColaboradores().filter {
            it.nombre.lowercase().contains(lowerQuery) ||
                    it.email.lowercase().contains(lowerQuery) ||
                    it.departamento.lowercase().contains(lowerQuery) ||
                    it.cargo.lowercase().contains(lowerQuery)
        }
    }
}