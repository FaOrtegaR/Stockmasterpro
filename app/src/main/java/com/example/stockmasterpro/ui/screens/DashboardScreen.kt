// ui/screens/DashboardScreen.kt
package com.example.stockmasterpro.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.luminance
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.example.stockmasterpro.R
import com.example.stockmasterpro.data.EquipmentRepository
import com.example.stockmasterpro.data.EstadoEquipo
import com.example.stockmasterpro.ui.components.StockMasterTopAppBar
import com.example.stockmasterpro.ui.theme.*
import com.example.stockmasterpro.ui.utils.ScreenSize
import com.example.stockmasterpro.ui.utils.rememberScreenSize
import com.example.stockmasterpro.ui.utils.getResponsiveValue
import com.example.stockmasterpro.ui.utils.getResponsiveSp

// Data class para movimientos
data class MovementItemData(
    val productName: String,
    val user: String,
    val date: String,
    val type: String,
    val productId: String = "STK-2026-001"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    onNavigateToScanner: () -> Unit,
    onNavigateToProductDetail: (String) -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onLogout: () -> Unit
) {
    val screenSize = rememberScreenSize()
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5

    // 📏 VALORES ADAPTABLES
    val headerHeight = getResponsiveValue(
        small = 140.dp,
        normal = 160.dp,
        large = 180.dp,
        extraLarge = 200.dp
    )

    val logoSize = getResponsiveValue(
        small = 50.dp,
        normal = 60.dp,
        large = 70.dp,
        extraLarge = 80.dp
    )

    val titleFontSize = getResponsiveSp(
        small = 20,
        normal = 22,
        large = 24,
        extraLarge = 26
    ).sp

    val subtitleFontSize = getResponsiveSp(
        small = 12,
        normal = 13,
        large = 14,
        extraLarge = 15
    ).sp

    val smallFontSize = (subtitleFontSize.value - 2).sp
    val mediumFontSize = (subtitleFontSize.value - 1).sp
    val largeFontSize = (subtitleFontSize.value + 2).sp
    val extraLargeFontSize = (subtitleFontSize.value + 4).sp

    val cardHeight = getResponsiveValue(
        small = 100.dp,
        normal = 110.dp,
        large = 120.dp,
        extraLarge = 130.dp
    )

    val cardFontSize = getResponsiveSp(
        small = 12,
        normal = 13,
        large = 14,
        extraLarge = 15
    ).sp

    val cardValueFontSize = getResponsiveSp(
        small = 24,
        normal = 26,
        large = 28,
        extraLarge = 30
    ).sp

    val gridHeight = getResponsiveValue(
        small = 320.dp,
        normal = 350.dp,
        large = 380.dp,
        extraLarge = 400.dp
    )

    val movementHeight = getResponsiveValue(
        small = 200.dp,
        normal = 220.dp,
        large = 250.dp,
        extraLarge = 280.dp
    )

    val iconSize = getResponsiveValue(
        small = 16.dp,
        normal = 18.dp,
        large = 20.dp,
        extraLarge = 22.dp
    )

    val dialogIconSize = getResponsiveValue(
        small = 48.dp,
        normal = 56.dp,
        large = 60.dp,
        extraLarge = 64.dp
    )

    val movementIconSize = getResponsiveValue(
        small = 16.dp,
        normal = 18.dp,
        large = 20.dp,
        extraLarge = 22.dp
    )

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var showBackExitDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = true) {
        showBackExitDialog = true
    }

    // 📊 Datos de ejemplo (estadísticas)
    val totalProductos = 187
    val unidadesStock = 152
    val bajoStock = 12
    val usadosRecientes = 8
    val productosNuevos = 15
    val productosUsados = 35

    // ✅ NUEVO: Obtener equipos del repositorio (reactivo)
    val equipos by remember { mutableStateOf(EquipmentRepository.equipments) }

    // ✅ NUEVO: Generar movimientos dinámicamente basados en los equipos reales
    val movimientos = remember(equipos) {
        buildList {
            // Agregar todos los equipos reales
            addAll(equipos.map { equipo ->
                MovementItemData(
                    productName = equipo.nombre,
                    user = equipo.asignadoA ?: "-",
                    date = equipo.fechaAsignacion ?: equipo.fechaAdquisicion,
                    type = when (equipo.estado) {
                        EstadoEquipo.DISPONIBLE -> "Disponible"
                        EstadoEquipo.ASIGNADO -> "Asignado"
                        EstadoEquipo.EN_MANTENCION -> "Mantención"
                        EstadoEquipo.EN_REPARACION -> "Reparación"
                        EstadoEquipo.NO_DISPONIBLE -> "De Baja"
                    },
                    productId = equipo.codigoQR
                )
            })
            // Mantener el caso de ERROR (QR inválido) para pruebas
            add(
                MovementItemData(
                    productName = "Mouse Gaming RGB",
                    user = "Ana López",
                    date = "09/02/2026",
                    type = "ERROR",
                    productId = "QR-INVALIDO-001"
                )
            )
        }
    }

    // Diálogos
    if (showBackExitDialog) {
        LogoutConfirmationDialog(
            showDialog = showBackExitDialog,
            onDismiss = { showBackExitDialog = false },
            onConfirm = onLogout,
            title = "¿Cerrar sesión?",
            message = "¿Estás seguro que deseas salir de la aplicación?",
            icon = Icons.Default.Logout,
            isDarkTheme = isDarkTheme,
            dialogIconSize = dialogIconSize,
            titleFontSize = titleFontSize,
            mediumFontSize = mediumFontSize
        )
    }

    if (showLogoutDialog) {
        LogoutConfirmationDialog(
            showDialog = showLogoutDialog,
            onDismiss = { showLogoutDialog = false },
            onConfirm = onLogout,
            title = "¿Cerrar sesión?",
            message = "¿Estás seguro que deseas cerrar sesión?",
            icon = Icons.Default.Logout,
            isDarkTheme = isDarkTheme,
            dialogIconSize = dialogIconSize,
            titleFontSize = titleFontSize,
            mediumFontSize = mediumFontSize
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DashboardDrawer(
                isDarkTheme = isDarkTheme,
                headerHeight = headerHeight + 20.dp,
                logoSize = logoSize + 10.dp,
                titleFontSize = titleFontSize,
                subtitleFontSize = subtitleFontSize,
                iconSize = iconSize,
                onNavigateToScanner = onNavigateToScanner,
                onNavigateToProfile = onNavigateToProfile,
                onNavigateToAbout = onNavigateToAbout,
                onLogoutClick = { showLogoutDialog = true }
            )
        }
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            topBar = {
                StockMasterTopAppBar(
                    title = "Dashboard",
                    showLogo = true,
                    navigationIcon = Icons.Default.Menu,
                    onNavigationClick = {
                        scope.launch { drawerState.open() }
                    },
                    actions = {
                        IconButton(onClick = onNavigateToScanner) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Escanear QR",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(iconSize)
                            )
                        }
                        IconButton(onClick = onNavigateToProfile) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Mi Perfil",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(iconSize)
                            )
                        }
                        IconButton(onClick = { showLogoutDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Logout,
                                contentDescription = "Cerrar sesión",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(iconSize)
                            )
                        }
                    }
                )
            }
        ) { paddingValues ->
            DashboardContent(
                navController = navController,
                paddingValues = paddingValues,
                isDarkTheme = isDarkTheme,
                headerHeight = headerHeight,
                logoSize = logoSize,
                titleFontSize = titleFontSize,
                mediumFontSize = mediumFontSize,
                smallFontSize = smallFontSize,
                largeFontSize = largeFontSize,
                cardHeight = cardHeight,
                cardFontSize = cardFontSize,
                cardValueFontSize = cardValueFontSize,
                gridHeight = gridHeight,
                movementHeight = movementHeight,
                iconSize = iconSize,
                movementIconSize = movementIconSize,
                totalProductos = totalProductos,
                unidadesStock = unidadesStock,
                bajoStock = bajoStock,
                usadosRecientes = usadosRecientes,
                productosNuevos = productosNuevos,
                productosUsados = productosUsados,
                movimientos = movimientos,
                onNavigateToScanner = onNavigateToScanner,
                onNavigateToProductDetail = onNavigateToProductDetail
            )
        }
    }
}

@Composable
fun DashboardHeader(
    isDarkTheme: Boolean,
    headerHeight: Dp,
    logoSize: Dp,
    titleFontSize: TextUnit,
    mediumFontSize: TextUnit,
    smallFontSize: TextUnit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(headerHeight)
            .background(
                brush = Brush.horizontalGradient(
                    colors = if (isDarkTheme) {
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    } else {
                        OfimundoGradientHeader
                    }
                )
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(logoSize)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(2.dp, MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                        .shadow(4.dp, RoundedCornerShape(12.dp), clip = true),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ofimundo1),
                        contentDescription = "Logo Ofimundo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(logoSize - 10.dp)
                            .padding(8.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = "¡Bienvenido!",
                        fontSize = titleFontSize,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "Panel de Control de Inventario",
                        fontSize = mediumFontSize,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Text(
                text = "v1.0.0",
                fontSize = smallFontSize,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun DashboardContent(
    navController: NavController,
    paddingValues: PaddingValues,
    isDarkTheme: Boolean,
    headerHeight: Dp,
    logoSize: Dp,
    titleFontSize: TextUnit,
    mediumFontSize: TextUnit,
    smallFontSize: TextUnit,
    largeFontSize: TextUnit,
    cardHeight: Dp,
    cardFontSize: TextUnit,
    cardValueFontSize: TextUnit,
    gridHeight: Dp,
    movementHeight: Dp,
    iconSize: Dp,
    movementIconSize: Dp,
    totalProductos: Int,
    unidadesStock: Int,
    bajoStock: Int,
    usadosRecientes: Int,
    productosNuevos: Int,
    productosUsados: Int,
    movimientos: List<MovementItemData>,
    onNavigateToScanner: () -> Unit,
    onNavigateToProductDetail: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        DashboardHeader(
            isDarkTheme = isDarkTheme,
            headerHeight = headerHeight,
            logoSize = logoSize,
            titleFontSize = titleFontSize,
            mediumFontSize = mediumFontSize,
            smallFontSize = smallFontSize
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Resumen de Inventario",
            fontSize = largeFontSize,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(horizontal = 20.dp, vertical = 8.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxWidth()
                .height(gridHeight)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                DashboardCard(
                    title = "Total Productos",
                    value = totalProductos.toString(),
                    icon = Icons.Default.Inventory,
                    color = MaterialTheme.colorScheme.primary,
                    cardHeight = cardHeight,
                    valueFontSize = cardValueFontSize,
                    titleFontSize = cardFontSize,
                    iconSize = iconSize
                )
            }
            item {
                DashboardCard(
                    title = "Unidades en Stock",
                    value = unidadesStock.toString(),
                    icon = Icons.Default.Storage,
                    color = MaterialTheme.colorScheme.secondary,
                    cardHeight = cardHeight,
                    valueFontSize = cardValueFontSize,
                    titleFontSize = cardFontSize,
                    iconSize = iconSize
                )
            }
            item {
                DashboardCard(
                    title = "Bajo Stock",
                    value = bajoStock.toString(),
                    icon = Icons.Default.Warning,
                    color = MaterialTheme.colorScheme.error,
                    cardHeight = cardHeight,
                    valueFontSize = cardValueFontSize,
                    titleFontSize = cardFontSize,
                    iconSize = iconSize
                )
            }
            item {
                DashboardCard(
                    title = "Usados Recientes",
                    value = usadosRecientes.toString(),
                    icon = Icons.Default.History,
                    color = MaterialTheme.colorScheme.tertiary,
                    cardHeight = cardHeight,
                    valueFontSize = cardValueFontSize,
                    titleFontSize = cardFontSize,
                    iconSize = iconSize
                )
            }
            item {
                DashboardCard(
                    title = "Productos Nuevos",
                    value = productosNuevos.toString(),
                    icon = Icons.Default.FiberNew,
                    color = MaterialTheme.colorScheme.secondary,
                    cardHeight = cardHeight,
                    valueFontSize = cardValueFontSize,
                    titleFontSize = cardFontSize,
                    iconSize = iconSize
                )
            }
            item {
                DashboardCard(
                    title = "Productos Usados",
                    value = productosUsados.toString(),
                    icon = Icons.Default.Refresh,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    cardHeight = cardHeight,
                    valueFontSize = cardValueFontSize,
                    titleFontSize = cardFontSize,
                    iconSize = iconSize
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        QrScannerSection(
            onNavigateToScanner = onNavigateToScanner,
            largeFontSize = largeFontSize,
            mediumFontSize = mediumFontSize,
            iconSize = iconSize
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Últimos Movimientos",
            fontSize = largeFontSize,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(horizontal = 20.dp, vertical = 8.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(movementHeight)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(movimientos) { movimiento ->
                MovementItem(
                    productName = movimiento.productName,
                    user = movimiento.user,
                    date = movimiento.date,
                    type = movimiento.type,
                    iconSize = movementIconSize,
                    titleFontSize = mediumFontSize,
                    subtitleFontSize = smallFontSize,
                    typeFontSize = smallFontSize,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val route = if (movimiento.type == "ERROR") {
                                "product_detail/${movimiento.productId}"
                            } else {
                                "product_detail/${movimiento.productId}?responsibleUser=${movimiento.user}"
                            }
                            navController.navigate(route)
                        }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "© 2026 StockMaster Pro. v1.0.0",
            fontSize = smallFontSize,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.padding(bottom = 24.dp)
        )
    }
}

@Composable
fun DashboardCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    cardHeight: Dp,
    valueFontSize: TextUnit,
    titleFontSize: TextUnit,
    iconSize: Dp,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5

    Card(
        modifier = modifier
            .height(cardHeight)
            .shadow(2.dp, RoundedCornerShape(16.dp), clip = true)
            .clickable { /* Podría navegar a lista de productos por categoría */ },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = value,
                    fontSize = valueFontSize,
                    fontWeight = FontWeight.ExtraBold,
                    color = color
                )
                Box(
                    modifier = Modifier
                        .size(iconSize * 1.5f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isDarkTheme) {
                                color.copy(alpha = 0.2f)
                            } else {
                                color.copy(alpha = 0.1f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = color,
                        modifier = Modifier.size(iconSize)
                    )
                }
            }
            Text(
                text = title,
                fontSize = titleFontSize,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }
    }
}

@Composable
fun QrScannerSection(
    onNavigateToScanner: () -> Unit,
    largeFontSize: TextUnit,
    mediumFontSize: TextUnit,
    iconSize: Dp
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clickable { onNavigateToScanner() }
            .shadow(4.dp, RoundedCornerShape(16.dp), clip = true),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Escanear QR",
                    fontSize = largeFontSize,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Toca para escanear el código QR del equipo",
                    fontSize = mediumFontSize,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(iconSize * 3)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = "Escanear",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(iconSize * 1.5f)
                )
            }
        }
    }
}

@Composable
fun DashboardDrawer(
    isDarkTheme: Boolean,
    headerHeight: Dp,
    logoSize: Dp,
    titleFontSize: TextUnit,
    subtitleFontSize: TextUnit,
    iconSize: Dp,
    onNavigateToScanner: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onLogoutClick: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.width(300.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(headerHeight)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = if (isDarkTheme) {
                            listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary
                            )
                        } else {
                            OfimundoGradientHeader
                        }
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(logoSize)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ofimundo1),
                        contentDescription = "Logo",
                        modifier = Modifier.size(logoSize - 16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "OfiLab",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = titleFontSize
                )
                Text(
                    text = "STOCKMASTER PRO",
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                    fontSize = subtitleFontSize
                )
            }
        }

        NavigationDrawerItem(
            label = {
                Text(
                    text = "Dashboard",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium,
                    fontSize = subtitleFontSize
                )
            },
            selected = true,
            onClick = { /* Ya estamos en dashboard */ },
            icon = {
                Icon(
                    Icons.Default.Dashboard,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(iconSize)
                )
            },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )

        NavigationDrawerItem(
            label = {
                Text(
                    text = "Escanear QR",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium,
                    fontSize = subtitleFontSize
                )
            },
            selected = false,
            onClick = onNavigateToScanner,
            icon = {
                Icon(
                    Icons.Default.QrCodeScanner,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(iconSize)
                )
            },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )

        NavigationDrawerItem(
            label = {
                Text(
                    text = "Mi Perfil",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium,
                    fontSize = subtitleFontSize
                )
            },
            selected = false,
            onClick = onNavigateToProfile,
            icon = {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(iconSize)
                )
            },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )

        Divider(modifier = Modifier.padding(vertical = 8.dp))

        NavigationDrawerItem(
            label = {
                Text(
                    text = "Acerca de",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium,
                    fontSize = subtitleFontSize
                )
            },
            selected = false,
            onClick = onNavigateToAbout,
            icon = {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(iconSize)
                )
            },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )

        NavigationDrawerItem(
            label = {
                Text(
                    text = "Cerrar Sesión",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Medium,
                    fontSize = subtitleFontSize
                )
            },
            selected = false,
            onClick = onLogoutClick,
            icon = {
                Icon(
                    Icons.Default.Logout,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(iconSize)
                )
            },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
    }
}

@Composable
fun LogoutConfirmationDialog(
    showDialog: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    title: String,
    message: String,
    icon: ImageVector,
    isDarkTheme: Boolean,
    dialogIconSize: Dp,
    titleFontSize: TextUnit,
    mediumFontSize: TextUnit
) {
    if (showDialog) {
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
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(dialogIconSize)
                            .clip(RoundedCornerShape(30.dp))
                            .background(
                                if (isDarkTheme) {
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
                                } else {
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = "Salir",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(dialogIconSize / 2)
                        )
                    }

                    Text(
                        text = title,
                        fontSize = titleFontSize,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = message,
                        fontSize = mediumFontSize,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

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
                            Text("Cancelar", fontSize = mediumFontSize)
                        }

                        Button(
                            onClick = {
                                onDismiss()
                                onConfirm()
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            )
                        ) {
                            Text("Salir", fontSize = mediumFontSize)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MovementItem(
    productName: String,
    user: String,
    date: String,
    type: String,
    iconSize: Dp,
    titleFontSize: TextUnit,
    subtitleFontSize: TextUnit,
    typeFontSize: TextUnit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(iconSize * 2)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        when (type) {
                            "ERROR" -> MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                            "Asignado" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                            "Mantención" -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)
                            "Reparación" -> MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                            "Disponible" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (type) {
                        "ERROR" -> Icons.Default.Error
                        "Asignado" -> Icons.Default.Person
                        "Mantención" -> Icons.Default.Construction
                        "Reparación" -> Icons.Default.Build
                        "Disponible" -> Icons.Default.CheckCircle
                        else -> Icons.Default.History
                    },
                    contentDescription = type,
                    tint = when (type) {
                        "ERROR" -> MaterialTheme.colorScheme.error
                        "Asignado" -> MaterialTheme.colorScheme.primary
                        "Mantención" -> MaterialTheme.colorScheme.secondary
                        "Reparación" -> MaterialTheme.colorScheme.error
                        "Disponible" -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(iconSize)
                )
            }

            Column(
                modifier = Modifier.padding(start = 12.dp)
            ) {
                Text(
                    text = productName,
                    fontSize = titleFontSize,
                    fontWeight = FontWeight.Medium,
                    color = if (type == "ERROR")
                        MaterialTheme.colorScheme.error
                    else
                        MaterialTheme.colorScheme.onSurface
                )
                val displayUser = when {
                    type == "ERROR" -> "⚠️ QR no válido"
                    user == "-" -> "Sin responsable"
                    else -> user
                }
                Text(
                    text = "$displayUser • $date",
                    fontSize = subtitleFontSize,
                    color = if (type == "ERROR")
                        MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .border(
                    width = 1.dp,
                    color = when (type) {
                        "ERROR" -> MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                        "Asignado" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                        "Mantención" -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)
                        "Reparación" -> MaterialTheme.colorScheme.error.copy(alpha = 0.3f)
                        "Disponible" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    },
                    shape = RoundedCornerShape(20.dp)
                ),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp)
        ) {
            Text(
                text = when (type) {
                    "ERROR" -> "NO REGISTRADO"
                    else -> type
                },
                fontSize = typeFontSize,
                fontWeight = FontWeight.Medium,
                color = when (type) {
                    "ERROR" -> MaterialTheme.colorScheme.error
                    "Asignado" -> MaterialTheme.colorScheme.primary
                    "Mantención" -> MaterialTheme.colorScheme.secondary
                    "Reparación" -> MaterialTheme.colorScheme.error
                    "Disponible" -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}