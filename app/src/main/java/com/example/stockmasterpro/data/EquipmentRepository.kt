// data/EquipmentRepository.kt
package com.example.stockmasterpro.data

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

object EquipmentRepository {

    // Estado mutable para los equipos
    var equipments by mutableStateOf<List<ProductData>>(emptyList())
        private set

    init {
        // Cargar datos iniciales
        loadInitialData()
    }

    private fun loadInitialData() {
        equipments = listOf(
            // Notebook HP EliteBook - ASIGNADO a Carlos Rodríguez
            ProductData(
                id = "1",
                codigoQR = "STK-2026-001",
                nombre = "Notebook HP EliteBook 845",
                categoria = "Computadoras",
                marca = "HP",
                modelo = "EliteBook 845 G9",
                numeroSerie = "HP845G9-2026-001",
                estado = EstadoEquipo.ASIGNADO,
                stock = 15,
                stockTotal = 15,
                bodegaId = 1,
                ubicacion = "Bodega Central - Estante A3",
                ubicacionEspecifica = "Estante A3",
                precio = 850000.0,
                moneda = "CLP",
                fechaAdquisicion = "15/01/2026",
                asignadoA = "Carlos Rodríguez",
                fechaAsignacion = "10/02/2026",
                departamento = "Desarrollo",
                especificaciones = mapOf(
                    "Procesador" to "AMD Ryzen 7 PRO 6850U",
                    "RAM" to "16GB DDR5",
                    "Almacenamiento" to "512GB SSD NVMe",
                    "Pantalla" to "14\" FHD IPS",
                    "Sistema Operativo" to "Windows 11 Pro"
                ),
                ultimaMantencion = "05/02/2026",
                proximaMantencion = "05/08/2026",
                createdAt = "2026-01-15",
                updatedAt = "2026-02-10"
            ),

            // Notebook Lenovo ThinkPad - DISPONIBLE
            ProductData(
                id = "2",
                codigoQR = "STK-2026-002",
                nombre = "Notebook Lenovo ThinkPad X1",
                categoria = "Computadoras",
                marca = "Lenovo",
                modelo = "ThinkPad X1 Carbon Gen 10",
                numeroSerie = "LEN-X1-2026-002",
                estado = EstadoEquipo.DISPONIBLE,
                stock = 8,
                stockTotal = 8,
                bodegaId = 1,
                ubicacion = "Bodega Central - Estante A2",
                ubicacionEspecifica = "Estante A2",
                precio = 950000.0,
                moneda = "CLP",
                fechaAdquisicion = "20/01/2026",
                asignadoA = null,
                fechaAsignacion = null,
                departamento = null,
                especificaciones = mapOf(
                    "Procesador" to "Intel Core i7-1260P",
                    "RAM" to "16GB LPDDR5",
                    "Almacenamiento" to "512GB SSD",
                    "Pantalla" to "14\" 2.5K IPS",
                    "Sistema Operativo" to "Windows 11 Pro"
                ),
                ultimaMantencion = null,
                proximaMantencion = null,
                createdAt = "2026-01-20",
                updatedAt = "2026-01-20"
            ),

            // Monitor Samsung - DISPONIBLE
            ProductData(
                id = "3",
                codigoQR = "STK-2026-045",
                nombre = "Monitor Samsung 24\"",
                categoria = "Periféricos",
                marca = "Samsung",
                modelo = "S24R350",
                numeroSerie = "SAM24-2026-045",
                estado = EstadoEquipo.DISPONIBLE,
                stock = 8,
                stockTotal = 8,
                bodegaId = 1,
                ubicacion = "Bodega Central - Estante B2",
                ubicacionEspecifica = "Estante B2",
                precio = 180000.0,
                moneda = "CLP",
                fechaAdquisicion = "20/01/2026",
                asignadoA = null,
                fechaAsignacion = null,
                departamento = null,
                especificaciones = mapOf(
                    "Tamaño" to "24 pulgadas",
                    "Resolución" to "1920x1080 FHD",
                    "Panel" to "IPS",
                    "Conectividad" to "HDMI, VGA",
                    "Tasa refresco" to "75Hz"
                ),
                ultimaMantencion = null,
                proximaMantencion = null,
                createdAt = "2026-01-20",
                updatedAt = "2026-01-20"
            ),

            // Monitor Dell - DISPONIBLE
            ProductData(
                id = "4",
                codigoQR = "STK-2026-046",
                nombre = "Monitor Dell UltraSharp 27\"",
                categoria = "Periféricos",
                marca = "Dell",
                modelo = "U2723QE",
                numeroSerie = "DELL27-2026-046",
                estado = EstadoEquipo.DISPONIBLE,
                stock = 5,
                stockTotal = 5,
                bodegaId = 1,
                ubicacion = "Bodega Central - Estante B1",
                ubicacionEspecifica = "Estante B1",
                precio = 450000.0,
                moneda = "CLP",
                fechaAdquisicion = "25/01/2026",
                asignadoA = null,
                fechaAsignacion = null,
                departamento = null,
                especificaciones = mapOf(
                    "Tamaño" to "27 pulgadas",
                    "Resolución" to "3840x2160 4K",
                    "Panel" to "IPS Black",
                    "Conectividad" to "USB-C, HDMI, DP",
                    "Tasa refresco" to "60Hz"
                ),
                ultimaMantencion = null,
                proximaMantencion = null,
                createdAt = "2026-01-25",
                updatedAt = "2026-01-25"
            ),

            // Teclado Logitech - EN MANTENCION (Juan Pérez)
            ProductData(
                id = "5",
                codigoQR = "STK-2026-078",
                nombre = "Teclado Logitech MX Keys",
                categoria = "Periféricos",
                marca = "Logitech",
                modelo = "MX Keys",
                numeroSerie = "LOG-MX-2026-078",
                estado = EstadoEquipo.EN_MANTENCION,
                stock = 12,
                stockTotal = 12,
                bodegaId = 4,
                ubicacion = "Bodega Central - Estante C3",
                ubicacionEspecifica = "Estante C3",
                precio = 89000.0,
                moneda = "CLP",
                fechaAdquisicion = "01/02/2026",
                asignadoA = "Juan Pérez",
                fechaAsignacion = "10/02/2026",
                departamento = "Ventas",
                especificaciones = mapOf(
                    "Tipo" to "Mecánico de membrana",
                    "Conectividad" to "Bluetooth, USB-C",
                    "Iluminación" to "Retroiluminación blanca",
                    "Batería" to "Recargable"
                ),
                ultimaMantencion = null,
                proximaMantencion = null,
                createdAt = "2026-02-01",
                updatedAt = "2026-02-10"
            ),

            // Teclado Keychron - ASIGNADO a María González
            ProductData(
                id = "6",
                codigoQR = "STK-2026-079",
                nombre = "Teclado Mecánico Keychron K2",
                categoria = "Periféricos",
                marca = "Keychron",
                modelo = "K2 V2",
                numeroSerie = "KEY-K2-2026-079",
                estado = EstadoEquipo.ASIGNADO,
                stock = 3,
                stockTotal = 3,
                bodegaId = 1,
                ubicacion = "Bodega Central - Estante C2",
                ubicacionEspecifica = "Estante C2",
                precio = 120000.0,
                moneda = "CLP",
                fechaAdquisicion = "05/02/2026",
                asignadoA = "María González",
                fechaAsignacion = "10/02/2026",
                departamento = "Diseño",
                especificaciones = mapOf(
                    "Tipo" to "Mecánico Gateron",
                    "Conectividad" to "Bluetooth, USB-C",
                    "Iluminación" to "RGB",
                    "Formato" to "75%"
                ),
                ultimaMantencion = null,
                proximaMantencion = null,
                createdAt = "2026-02-05",
                updatedAt = "2026-02-10"
            ),

            // Mouse Logitech - DISPONIBLE
            ProductData(
                id = "7",
                codigoQR = "STK-2026-102",
                nombre = "Mouse Logitech MX Master 3S",
                categoria = "Periféricos",
                marca = "Logitech",
                modelo = "MX Master 3S",
                numeroSerie = "LOG-MX3-2026-102",
                estado = EstadoEquipo.DISPONIBLE,
                stock = 10,
                stockTotal = 10,
                bodegaId = 1,
                ubicacion = "Bodega Central - Estante D1",
                ubicacionEspecifica = "Estante D1",
                precio = 75000.0,
                moneda = "CLP",
                fechaAdquisicion = "10/02/2026",
                asignadoA = null,
                fechaAsignacion = null,
                departamento = null,
                especificaciones = mapOf(
                    "Sensor" to "8K DPI",
                    "Botones" to "7 programables",
                    "Conectividad" to "Bluetooth, USB-C",
                    "Batería" to "70 días"
                ),
                ultimaMantencion = null,
                proximaMantencion = null,
                createdAt = "2026-02-10",
                updatedAt = "2026-02-10"
            ),

            // Docking Station - EN REPARACION (Pedro Sánchez)
            ProductData(
                id = "8",
                codigoQR = "STK-2026-150",
                nombre = "Dell WD19TB Docking Station",
                categoria = "Accesorios",
                marca = "Dell",
                modelo = "WD19TB",
                numeroSerie = "DELL-WD19-2026-150",
                estado = EstadoEquipo.EN_REPARACION,
                stock = 6,
                stockTotal = 6,
                bodegaId = 4,
                ubicacion = "Bodega Central - Estante E1",
                ubicacionEspecifica = "Estante E1",
                precio = 210000.0,
                moneda = "CLP",
                fechaAdquisicion = "15/02/2026",
                asignadoA = "Pedro Sánchez",
                fechaAsignacion = "08/02/2026",
                departamento = "Tecnología",
                especificaciones = mapOf(
                    "Puertos" to "USB-C, HDMI, DP, Ethernet",
                    "Potencia" to "130W",
                    "Compatibilidad" to "Thunderbolt 3"
                ),
                ultimaMantencion = null,
                proximaMantencion = null,
                createdAt = "2026-02-15",
                updatedAt = "2026-02-20"
            )
        )
    }

    // Función para actualizar un equipo
    fun updateEquipment(updatedProduct: ProductData) {
        equipments = equipments.map {
            if (it.id == updatedProduct.id) updatedProduct else it
        }
        println("🔄 Repositorio actualizado: ${updatedProduct.nombre} - ${updatedProduct.estado} - Asignado a: ${updatedProduct.asignadoA}")
    }

    // Obtener todos los equipos
    fun getAllEquipments(): List<ProductData> {
        return equipments
    }

    fun searchEquipments(query: String): List<ProductData> {
        if (query.isBlank()) return equipments

        val lowerQuery = query.lowercase()
        return equipments.filter { equipment ->
            equipment.nombre.lowercase().contains(lowerQuery) ||
                    equipment.marca.lowercase().contains(lowerQuery) ||
                    equipment.modelo.lowercase().contains(lowerQuery) ||
                    equipment.codigoQR.lowercase().contains(lowerQuery) ||
                    equipment.categoria.lowercase().contains(lowerQuery)
        }
    }

    fun getEquipmentById(id: String): ProductData? {
        return equipments.find { it.id == id }
    }

    fun getEquipmentByQR(qrCode: String): ProductData? {
        return equipments.find { it.codigoQR == qrCode }
    }
}