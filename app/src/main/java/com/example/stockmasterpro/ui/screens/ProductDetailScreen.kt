// ui/screens/ProductDetailScreen.kt
package com.example.stockmasterpro.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.stockmasterpro.data.EstadoEquipo
import com.example.stockmasterpro.data.ProductData
import com.example.stockmasterpro.data.Colaborador
import com.example.stockmasterpro.data.MockColaboradores
import com.example.stockmasterpro.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

// Data class para configuración de estados
data class EstadoConfig(
    val backgroundColor: Color,
    val iconColor: Color,
    val textColor: Color,
    val icon: ImageVector,
    val statusText: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    product: ProductData,
    responsibleUser: String? = null,
    onBackPressed: () -> Unit,
    onBackToDashboard: () -> Unit,
    onAssign: (String) -> Unit,
    onMaintenance: (String) -> Unit,
    onRepair: (String) -> Unit,
    onFinalizeMaintenance: (String) -> Unit,
    onFinalizeRepair: (String) -> Unit,
    onProductUpdated: (ProductData) -> Unit
) {
    // ✅ ESTADO LOCAL PARA EL EQUIPO
    var currentProduct by remember { mutableStateOf(product) }
    var showEstadoDialog by remember { mutableStateOf(false) }

    // ✅ ESTADOS PARA ASIGNACIÓN
    var showAsignarDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedColaborador by remember { mutableStateOf<Colaborador?>(null) }

    // ✅ DETECTAR MODO OSCURO
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5

    // ✅ FUNCIÓN PARA OBTENER FECHA ACTUAL
    fun getCurrentDate(): String {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return dateFormat.format(Date())
    }

    // ✅ FUNCIÓN PARA CALCULAR PRÓXIMA MANTENCIÓN (+6 MESES)
    fun calcularProximaMantencion(): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.MONTH, 6)
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return dateFormat.format(calendar.time)
    }

    // ✅ FUNCIÓN PARA ACTUALIZAR PRODUCTO
    fun actualizarProducto(nuevoProducto: ProductData) {
        currentProduct = nuevoProducto
        onProductUpdated(nuevoProducto)
        println("🔄 Producto actualizado: ${nuevoProducto.asignadoA}")
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Detalle del Equipo",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onBackToDashboard) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Dashboard",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->

        // ✅ CORREGIDO: Primero el valor actual del producto, luego el del Dashboard
        val displayResponsible = currentProduct.asignadoA ?: responsibleUser
        println("👤 displayResponsible: $displayResponsible - currentProduct.asignadoA: ${currentProduct.asignadoA}")

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Estado del equipo
            item {
                EditableStatusCard(
                    estado = currentProduct.estado,
                    isDarkTheme = isDarkTheme,
                    onEditClick = { showEstadoDialog = true }
                )
            }

            // Información general - CON UBICACIÓN CONDICIONAL
            item {
                val itemsGenerales = mutableListOf<Pair<Pair<String, String>, ImageVector>>()

                // Siempre mostrar estos campos
                itemsGenerales.add(Pair("Código QR", currentProduct.codigoQR) to Icons.Default.QrCode)
                itemsGenerales.add(Pair("Número de Serie", currentProduct.numeroSerie) to Icons.Default.Info)
                itemsGenerales.add(Pair("Categoría", currentProduct.categoria) to Icons.Default.Category)
                itemsGenerales.add(Pair("Marca / Modelo", "${currentProduct.marca} ${currentProduct.modelo}") to Icons.Default.Devices)

                // Ubicación - SOLO para ciertos estados (NO para Asignado ni De Baja)
                if (currentProduct.estado != EstadoEquipo.ASIGNADO &&
                    currentProduct.estado != EstadoEquipo.NO_DISPONIBLE) {
                    itemsGenerales.add(Pair("Ubicación", currentProduct.ubicacion) to Icons.Default.LocationOn)
                }

                // Stock y Fecha siempre visibles
                itemsGenerales.add(Pair("Stock disponible", "${currentProduct.stock} unidades") to Icons.Default.Inventory)
                itemsGenerales.add(Pair("Fecha Adquisición", currentProduct.fechaAdquisicion) to Icons.Default.CalendarToday)

                InfoCard(
                    title = "Información General",
                    items = itemsGenerales
                )
            }

            // Asignación
            if ((currentProduct.estado == EstadoEquipo.ASIGNADO ||
                        currentProduct.estado == EstadoEquipo.EN_MANTENCION ||
                        currentProduct.estado == EstadoEquipo.EN_REPARACION) &&
                displayResponsible != null) {
                item {
                    AssignmentCard(
                        asignadoA = displayResponsible,
                        departamento = when (displayResponsible) {
                            "Juan Pérez" -> "Ventas"
                            "Pedro Sánchez" -> "Tecnología"
                            "Carlos Rodríguez" -> "Desarrollo"
                            "María González" -> "Diseño"
                            "Ana López" -> "Marketing"
                            else -> currentProduct.departamento
                        },
                        fechaAsignacion = when (displayResponsible) {
                            "Juan Pérez" -> "10/02/2026"
                            "Pedro Sánchez" -> "08/02/2026"
                            "Carlos Rodríguez" -> "10/02/2026"
                            "María González" -> "10/02/2026"
                            "Ana López" -> "09/02/2026"
                            else -> currentProduct.fechaAsignacion
                        },
                        isDarkTheme = isDarkTheme
                    )
                }
            }

            // Especificaciones técnicas
            if (currentProduct.estado != EstadoEquipo.NO_DISPONIBLE &&
                currentProduct.especificaciones.isNotEmpty()) {
                item {
                    SpecificationsCard(
                        especificaciones = currentProduct.especificaciones,
                        isDarkTheme = isDarkTheme
                    )
                }
            }

            // Mantenciones
            item {
                when (currentProduct.estado) {
                    EstadoEquipo.ASIGNADO -> {
                        MaintenanceCard(
                            ultimaMantencion = currentProduct.ultimaMantencion,
                            proximaMantencion = currentProduct.proximaMantencion,
                            mostrarProxima = true,
                            isDarkTheme = isDarkTheme
                        )
                    }
                    else -> {
                        MaintenanceCard(
                            ultimaMantencion = currentProduct.ultimaMantencion,
                            proximaMantencion = null,
                            mostrarProxima = false,
                            isDarkTheme = isDarkTheme
                        )
                    }
                }
            }

            // ✅ ACCIONES
            item {
                ActionButtons(
                    estado = currentProduct.estado,
                    productId = currentProduct.id,
                    onAssign = { productId ->
                        showAsignarDialog = true
                        println("📝 Abriendo diálogo de asignación para: $productId")
                    },
                    onMaintenance = { productId ->
                        val productoActualizado = currentProduct.copy(
                            estado = EstadoEquipo.EN_MANTENCION
                        )
                        actualizarProducto(productoActualizado)
                        onMaintenance(productId)
                    },
                    onRepair = { productId ->
                        val productoActualizado = currentProduct.copy(
                            estado = EstadoEquipo.EN_REPARACION
                        )
                        actualizarProducto(productoActualizado)
                        onRepair(productId)
                    },
                    onFinalizeMaintenance = { productId ->
                        val fechaActual = getCurrentDate()
                        val nuevaProxima = calcularProximaMantencion()
                        val productoActualizado = currentProduct.copy(
                            estado = EstadoEquipo.ASIGNADO,
                            ultimaMantencion = fechaActual,
                            proximaMantencion = nuevaProxima
                        )
                        actualizarProducto(productoActualizado)
                        onFinalizeMaintenance(productId)
                    },
                    onFinalizeRepair = { productId ->
                        val fechaActual = getCurrentDate()
                        val nuevaProxima = calcularProximaMantencion()
                        val productoActualizado = currentProduct.copy(
                            estado = EstadoEquipo.ASIGNADO,
                            ultimaMantencion = fechaActual,
                            proximaMantencion = nuevaProxima
                        )
                        actualizarProducto(productoActualizado)
                        onFinalizeRepair(productId)
                    },
                    onChangeState = { showEstadoDialog = true },
                    isDarkTheme = isDarkTheme
                )
            }
        }
    }

    // ✅ DIÁLOGO PARA CAMBIAR ESTADO - CORREGIDO (limpia asignadoA al cambiar a Disponible)
    if (showEstadoDialog) {
        EstadoEquipoDialog(
            currentEstado = currentProduct.estado,
            onDismiss = { showEstadoDialog = false },
            onConfirm = { nuevoEstado ->
                // Si el nuevo estado es DISPONIBLE, limpiar asignadoA y fechaAsignacion
                val productoActualizado = if (nuevoEstado == EstadoEquipo.DISPONIBLE) {
                    currentProduct.copy(
                        estado = nuevoEstado,
                        asignadoA = null,
                        fechaAsignacion = null
                    )
                } else {
                    currentProduct.copy(estado = nuevoEstado)
                }
                actualizarProducto(productoActualizado)
                showEstadoDialog = false
                println("✅ Estado cambiado a: $nuevoEstado")
            },
            isDarkTheme = isDarkTheme
        )
    }

    // ✅ DIÁLOGO PARA ASIGNAR COLABORADOR
    if (showAsignarDialog) {
        AsignarColaboradorDialog(
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            colaboradores = MockColaboradores.searchColaboradores(searchQuery),
            onColaboradorSelected = { colaborador ->
                selectedColaborador = colaborador
                val fechaActual = getCurrentDate()
                val productoActualizado = currentProduct.copy(
                    estado = EstadoEquipo.ASIGNADO,
                    asignadoA = colaborador.nombre,
                    fechaAsignacion = fechaActual,
                    departamento = colaborador.departamento
                )
                actualizarProducto(productoActualizado)
                onAssign(currentProduct.id)
                showAsignarDialog = false
                searchQuery = ""
                selectedColaborador = null
                println("✅ Producto asignado a: ${colaborador.nombre}")
            },
            onDismiss = {
                showAsignarDialog = false
                searchQuery = ""
                selectedColaborador = null
            },
            isDarkTheme = isDarkTheme
        )
    }
}

@Composable
fun EditableStatusCard(
    estado: EstadoEquipo,
    isDarkTheme: Boolean,
    onEditClick: () -> Unit
) {
    val config = when (estado) {
        EstadoEquipo.DISPONIBLE -> EstadoConfig(
            backgroundColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDarkTheme) 0.2f else 0.1f),
            iconColor = MaterialTheme.colorScheme.primary,
            textColor = MaterialTheme.colorScheme.primary,
            icon = Icons.Default.CheckCircle,
            statusText = "Disponible"
        )
        EstadoEquipo.ASIGNADO -> EstadoConfig(
            backgroundColor = MaterialTheme.colorScheme.secondary.copy(alpha = if (isDarkTheme) 0.2f else 0.1f),
            iconColor = MaterialTheme.colorScheme.secondary,
            textColor = MaterialTheme.colorScheme.secondary,
            icon = Icons.Default.Person,
            statusText = "Asignado"
        )
        EstadoEquipo.EN_MANTENCION -> EstadoConfig(
            backgroundColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDarkTheme) 0.15f else 0.08f),
            iconColor = MaterialTheme.colorScheme.primary,
            textColor = MaterialTheme.colorScheme.primary,
            icon = Icons.Default.Construction,
            statusText = "En Mantención"
        )
        EstadoEquipo.EN_REPARACION -> EstadoConfig(
            backgroundColor = MaterialTheme.colorScheme.error.copy(alpha = if (isDarkTheme) 0.2f else 0.1f),
            iconColor = MaterialTheme.colorScheme.error,
            textColor = MaterialTheme.colorScheme.error,
            icon = Icons.Default.Build,
            statusText = "En Reparación"
        )
        EstadoEquipo.NO_DISPONIBLE -> EstadoConfig(
            backgroundColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (isDarkTheme) 0.2f else 0.1f),
            iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            textColor = MaterialTheme.colorScheme.onSurfaceVariant,
            icon = Icons.Default.Delete,
            statusText = "De Baja"
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEditClick() },
        colors = CardDefaults.cardColors(
            containerColor = config.backgroundColor
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Estado",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar estado",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = config.statusText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = config.textColor
                )
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(config.iconColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = config.icon,
                    contentDescription = "Estado",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun EstadoEquipoDialog(
    currentEstado: EstadoEquipo,
    onDismiss: () -> Unit,
    onConfirm: (EstadoEquipo) -> Unit,
    isDarkTheme: Boolean
) {
    var selectedEstado by remember { mutableStateOf(currentEstado) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Cambiar Estado del Equipo",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Divider(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )

                // Disponible
                EstadoOption(
                    estado = EstadoEquipo.DISPONIBLE,
                    label = "Disponible",
                    icon = Icons.Default.CheckCircle,
                    iconColor = MaterialTheme.colorScheme.primary,
                    isSelected = selectedEstado == EstadoEquipo.DISPONIBLE,
                    onSelect = { selectedEstado = EstadoEquipo.DISPONIBLE },
                    isDarkTheme = isDarkTheme
                )

                // Asignado
                EstadoOption(
                    estado = EstadoEquipo.ASIGNADO,
                    label = "Asignado",
                    icon = Icons.Default.Person,
                    iconColor = MaterialTheme.colorScheme.secondary,
                    isSelected = selectedEstado == EstadoEquipo.ASIGNADO,
                    onSelect = { selectedEstado = EstadoEquipo.ASIGNADO },
                    isDarkTheme = isDarkTheme
                )

                // En Mantención
                EstadoOption(
                    estado = EstadoEquipo.EN_MANTENCION,
                    label = "En Mantención",
                    icon = Icons.Default.Construction,
                    iconColor = MaterialTheme.colorScheme.primary,
                    isSelected = selectedEstado == EstadoEquipo.EN_MANTENCION,
                    onSelect = { selectedEstado = EstadoEquipo.EN_MANTENCION },
                    isDarkTheme = isDarkTheme
                )

                // En Reparación
                EstadoOption(
                    estado = EstadoEquipo.EN_REPARACION,
                    label = "En Reparación",
                    icon = Icons.Default.Build,
                    iconColor = MaterialTheme.colorScheme.error,
                    isSelected = selectedEstado == EstadoEquipo.EN_REPARACION,
                    onSelect = { selectedEstado = EstadoEquipo.EN_REPARACION },
                    isDarkTheme = isDarkTheme
                )

                // De Baja
                EstadoOption(
                    estado = EstadoEquipo.NO_DISPONIBLE,
                    label = "De Baja",
                    icon = Icons.Default.Delete,
                    iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    isSelected = selectedEstado == EstadoEquipo.NO_DISPONIBLE,
                    onSelect = { selectedEstado = EstadoEquipo.NO_DISPONIBLE },
                    isDarkTheme = isDarkTheme
                )

                Divider(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text("Cancelar")
                    }

                    Button(
                        onClick = { onConfirm(selectedEstado) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text("Cambiar Estado")
                    }
                }
            }
        }
    }
}

@Composable
fun EstadoOption(
    estado: EstadoEquipo,
    label: String,
    icon: ImageVector,
    iconColor: Color,
    isSelected: Boolean,
    onSelect: () -> Unit,
    isDarkTheme: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                iconColor.copy(alpha = if (isDarkTheme) 0.2f else 0.1f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            }
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Seleccionado",
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Box(modifier = Modifier.size(20.dp))
            }

            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )

            Text(
                text = label,
                fontSize = 16.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) iconColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )

            RadioButton(
                selected = isSelected,
                onClick = onSelect,
                colors = RadioButtonDefaults.colors(
                    selectedColor = iconColor
                )
            )
        }
    }
}

@Composable
fun ActionButtons(
    estado: EstadoEquipo,
    productId: String,
    onAssign: (String) -> Unit,
    onMaintenance: (String) -> Unit,
    onRepair: (String) -> Unit,
    onFinalizeMaintenance: (String) -> Unit,
    onFinalizeRepair: (String) -> Unit,
    onChangeState: () -> Unit,
    isDarkTheme: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onChangeState,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Cambiar Estado",
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Cambiar Estado")
        }

        when (estado) {
            EstadoEquipo.DISPONIBLE -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { onAssign(productId) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.PersonAdd,
                            contentDescription = "Asignar",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Asignar")
                    }

                    Button(
                        onClick = { onMaintenance(productId) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Construction,
                            contentDescription = "Mantención",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Mantención")
                    }
                }
            }

            EstadoEquipo.ASIGNADO -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { onMaintenance(productId) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Construction,
                            contentDescription = "Mantención",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Mantención")
                    }

                    Button(
                        onClick = { onRepair(productId) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Build,
                            contentDescription = "Reparación",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reparación")
                    }
                }
            }

            EstadoEquipo.EN_MANTENCION -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { onFinalizeMaintenance(productId) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Finalizar",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Finalizar Mantención")
                    }

                    Button(
                        onClick = { onRepair(productId) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Build,
                            contentDescription = "Reparación",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Enviar a Reparación")
                    }
                }
            }

            EstadoEquipo.EN_REPARACION -> {
                Button(
                    onClick = { onFinalizeRepair(productId) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Finalizar",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Finalizar Reparación")
                }
            }

            EstadoEquipo.NO_DISPONIBLE -> {
                // No mostrar botones adicionales
            }
        }
    }
}

@Composable
fun InfoCard(
    title: String,
    items: List<Pair<Pair<String, String>, ImageVector>>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Divider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )

            items.forEach { (info, icon) ->
                InfoRow(
                    label = info.first,
                    value = info.second,
                    icon = icon
                )
            }
        }
    }
}

@Composable
fun AssignmentCard(
    asignadoA: String,
    departamento: String?,
    fechaAsignacion: String?,
    isDarkTheme: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(
                alpha = if (isDarkTheme) 0.15f else 0.05f
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Asignado a",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Divider(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
            )

            InfoRow(
                label = "Responsable",
                value = asignadoA,
                icon = Icons.Default.Person
            )

            InfoRow(
                label = "Departamento",
                value = departamento ?: "-",
                icon = Icons.Default.Business
            )

            InfoRow(
                label = "Fecha asignación",
                value = fechaAsignacion ?: "-",
                icon = Icons.Default.Event
            )
        }
    }
}

@Composable
fun SpecificationsCard(
    especificaciones: Map<String, String>,
    isDarkTheme: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Especificaciones Técnicas",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Divider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )

            especificaciones.forEach { (key, value) ->
                InfoRow(
                    label = key,
                    value = value,
                    icon = Icons.Default.Settings
                )
            }
        }
    }
}

@Composable
fun MaintenanceCard(
    ultimaMantencion: String?,
    proximaMantencion: String?,
    mostrarProxima: Boolean = true,
    isDarkTheme: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Mantenimiento",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Divider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )

            InfoRow(
                label = "Última mantención",
                value = ultimaMantencion ?: "Sin registro",
                icon = Icons.Default.History
            )

            if (mostrarProxima) {
                InfoRow(
                    label = "Próxima mantención",
                    value = proximaMantencion ?: "No programada",
                    icon = Icons.Default.Schedule
                )
            }
        }
    }
}

@Composable
fun InfoRow(
    label: String,
    value: String,
    icon: ImageVector
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun AsignarColaboradorDialog(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    colaboradores: List<Colaborador>,
    onColaboradorSelected: (Colaborador) -> Unit,
    onDismiss: () -> Unit,
    isDarkTheme: Boolean
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(500.dp)
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Asignar Equipo",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = "Selecciona el colaborador que recibirá el equipo",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    label = { Text("Buscar colaborador") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Buscar",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = { /* Buscar */ }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        cursorColor = MaterialTheme.colorScheme.primary
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(colaboradores) { colaborador ->
                        ColaboradorItem(
                            colaborador = colaborador,
                            onClick = { onColaboradorSelected(colaborador) },
                            isDarkTheme = isDarkTheme
                        )
                    }

                    if (colaboradores.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No se encontraron colaboradores",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun ColaboradorItem(
    colaborador: Colaborador,
    onClick: () -> Unit,
    isDarkTheme: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = colaborador.nombre.split(" ")
                        .map { it.first() }
                        .take(2)
                        .joinToString(""),
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = colaborador.nombre,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = colaborador.cargo,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = colaborador.departamento,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Seleccionar",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}