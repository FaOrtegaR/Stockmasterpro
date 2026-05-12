// data/ProductData.kt
package com.example.stockmasterpro.data

data class ProductData(
    val id: String,                    // ⚠️ CAMBIAREMOS a Int más adelante
    val codigoQR: String,
    val nombre: String,
    val categoria: String,
    val marca: String,
    val modelo: String,
    val numeroSerie: String,
    val estado: EstadoEquipo,
    val stock: Int,                     // Mantenemos por ahora
    val stockTotal: Int = stock,         // NUEVO: con valor por defecto
    val bodegaId: Int? = null,           // NUEVO: opcional
    val ubicacion: String,               // Mantenemos
    val ubicacionEspecifica: String? = null, // NUEVO: opcional
    val precio: Double? = null,          // NUEVO: opcional
    val moneda: String = "CLP",          // NUEVO: con default
    val fechaAdquisicion: String,
    val asignadoA: String?,
    val fechaAsignacion: String?,
    val departamento: String?,
    val especificaciones: Map<String, String>,
    val ultimaMantencion: String?,
    val proximaMantencion: String?,
    val createdAt: String? = null,       // NUEVO: opcional
    val updatedAt: String? = null        // NUEVO: opcional
)

enum class EstadoEquipo {
    DISPONIBLE,
    ASIGNADO,
    EN_MANTENCION,
    EN_REPARACION,
    NO_DISPONIBLE
}