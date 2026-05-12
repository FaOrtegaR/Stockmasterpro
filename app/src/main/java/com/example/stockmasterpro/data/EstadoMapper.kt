// data/EstadoMapper.kt
package com.example.stockmasterpro.data

object EstadoMapper {

    // Mapeo de VARCHAR de Margarita a tus enums
    fun fromString(estado: String?): EstadoEquipo {
        return when (estado?.lowercase() ?: "") {
            "disponible", "nuevo", "usado" -> EstadoEquipo.DISPONIBLE
            "asignado" -> EstadoEquipo.ASIGNADO
            "mantención", "mantencion", "en_mantencion" -> EstadoEquipo.EN_MANTENCION
            "reparación", "reparacion", "en_reparacion" -> EstadoEquipo.EN_REPARACION
            "eliminado", "donado", "no_disponible", "baja" -> EstadoEquipo.NO_DISPONIBLE
            else -> EstadoEquipo.DISPONIBLE // valor por defecto
        }
    }

    // Mapeo de tus enums a VARCHAR para guardar en BD
    fun toString(estado: EstadoEquipo): String {
        return when (estado) {
            EstadoEquipo.DISPONIBLE -> "disponible"
            EstadoEquipo.ASIGNADO -> "asignado"
            EstadoEquipo.EN_MANTENCION -> "en_mantencion"
            EstadoEquipo.EN_REPARACION -> "en_reparacion"
            EstadoEquipo.NO_DISPONIBLE -> "no_disponible"
        }
    }

    // Obtener color hex desde estado
    fun getColorHex(estado: EstadoEquipo): String {
        return when (estado) {
            EstadoEquipo.DISPONIBLE -> "#0E0C3C"
            EstadoEquipo.ASIGNADO -> "#2E2096"
            EstadoEquipo.EN_MANTENCION -> "#2E2096"
            EstadoEquipo.EN_REPARACION -> "#E3314F"
            EstadoEquipo.NO_DISPONIBLE -> "#4A4A4A"
        }
    }

    // Obtener icono desde estado
    fun getIcono(estado: EstadoEquipo): String {
        return when (estado) {
            EstadoEquipo.DISPONIBLE -> "CheckCircle"
            EstadoEquipo.ASIGNADO -> "Person"
            EstadoEquipo.EN_MANTENCION -> "Construction"
            EstadoEquipo.EN_REPARACION -> "Build"
            EstadoEquipo.NO_DISPONIBLE -> "Delete"
        }
    }
}