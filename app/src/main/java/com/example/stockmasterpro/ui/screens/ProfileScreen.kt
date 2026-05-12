// ui/screens/ProfileScreen.kt
package com.example.stockmasterpro.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.lifecycleScope
import com.example.stockmasterpro.R
import com.example.stockmasterpro.data.MockUser
import com.example.stockmasterpro.data.ThemeManager
import com.example.stockmasterpro.data.UserProfile
import com.example.stockmasterpro.data.UserRole
import com.example.stockmasterpro.ui.theme.*
import com.example.stockmasterpro.ui.viewmodels.ThemeViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.compose.material3.MaterialTheme

// Definir SettingType fuera del composable
enum class SettingType {
    SWITCH,
    CLICKABLE,
    INFO
}

// Definir SettingItem como data class
data class SettingItem(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val type: SettingType,
    val switchState: Boolean = false,
    val onSwitchChange: ((Boolean) -> Unit)? = null,
    val onClick: (() -> Unit)? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBackPressed: () -> Unit,
    onEditProfile: () -> Unit,
    onChangePassword: () -> Unit,
    onLogout: () -> Unit,
    onTermsClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    themeManager: ThemeManager,
    themeViewModel: ThemeViewModel
) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    val user = MockUser.currentUser

    // Estados de configuración
    var darkModeEnabled by remember { mutableStateOf(false) }
    var followSystem by remember { mutableStateOf(true) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    // Cargar preferencias del tema
    LaunchedEffect(Unit) {
        followSystem = themeManager.isFollowingSystem.first()
        if (!followSystem) {
            darkModeEnabled = themeManager.isDarkMode.first()
        }
    }

    // ✅ DIÁLOGO DE CONFIRMACIÓN PARA CERRAR SESIÓN
    if (showLogoutDialog) {
        Dialog(onDismissRequest = { showLogoutDialog = false }) {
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
                            .size(60.dp)
                            .clip(RoundedCornerShape(30.dp))
                            .background(OfimundoRed.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = "Salir",
                            tint = OfimundoRed,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Text(
                        text = "¿Cerrar sesión?",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "¿Estás seguro que deseas cerrar sesión?",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showLogoutDialog = false },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Text("Cancelar")
                        }

                        Button(
                            onClick = {
                                showLogoutDialog = false
                                onLogout()
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OfimundoRed,
                                contentColor = White
                            )
                        ) {
                            Text("Salir")
                        }
                    }
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Mi Perfil",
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
                    IconButton(onClick = onEditProfile) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar perfil",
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 👤 HEADER DE PERFIL
            item {
                ProfileHeader(user = user)
            }

            // 📊 ESTADÍSTICAS DEL USUARIO
            item {
                ProfileStats()
            }

            // ⚙️ CONFIGURACIÓN DE LA APP - SOLO MODO OSCURO
            item {
                SettingsSection(
                    title = "Configuración",
                    items = listOf(
                        SettingItem(
                            icon = Icons.Outlined.DarkMode,
                            title = "Modo Oscuro",
                            subtitle = if (followSystem) "Siguiendo al sistema" else
                                if (darkModeEnabled) "Activado" else "Desactivado",
                            type = SettingType.CLICKABLE,
                            onClick = {
                                lifecycleOwner.lifecycleScope.launch {
                                    if (followSystem) {
                                        // Cambiar de "Seguir sistema" a "Modo oscuro activado"
                                        followSystem = false
                                        darkModeEnabled = true
                                        themeManager.setFollowSystem(false)
                                        themeManager.setDarkMode(true)
                                        themeViewModel.updateTheme(true)
                                    } else {
                                        if (darkModeEnabled) {
                                            // Cambiar de "Activado" a "Desactivado"
                                            darkModeEnabled = false
                                            themeManager.setDarkMode(false)
                                            themeViewModel.updateTheme(false)
                                        } else {
                                            // Cambiar de "Desactivado" a "Seguir sistema"
                                            followSystem = true
                                            themeManager.setFollowSystem(true)
                                        }
                                    }
                                }
                            }
                        )
                    )
                )
            }

            // 🔐 SEGURIDAD - SIN HUELLA DIGITAL
            item {
                SettingsSection(
                    title = "Seguridad",
                    items = listOf(
                        SettingItem(
                            icon = Icons.Outlined.Lock,
                            title = "Cambiar contraseña",
                            subtitle = "Actualiza tu contraseña periódicamente",
                            type = SettingType.CLICKABLE,
                            onClick = onChangePassword
                        )
                    )
                )
            }

            // ℹ️ ACERCA DE
            item {
                SettingsSection(
                    title = "Acerca de",
                    items = listOf(
                        SettingItem(
                            icon = Icons.Outlined.Info,
                            title = "Versión",
                            subtitle = "1.0.0 (Build 2026.02)",
                            type = SettingType.INFO
                        ),
                        SettingItem(
                            icon = Icons.Outlined.Description,
                            title = "Términos y condiciones",
                            subtitle = "Leer términos de uso",
                            type = SettingType.CLICKABLE,
                            onClick = onTermsClick
                        ),
                        SettingItem(
                            icon = Icons.Outlined.PrivacyTip,
                            title = "Política de privacidad",
                            subtitle = "Conoce cómo protegemos tus datos",
                            type = SettingType.CLICKABLE,
                            onClick = onPrivacyClick
                        )
                    )
                )
            }

            // 🚪 CERRAR SESIÓN
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = OfimundoRed.copy(alpha = 0.05f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showLogoutDialog = true }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = "Cerrar sesión",
                            tint = OfimundoRed
                        )
                        Text(
                            text = "Cerrar sesión",
                            color = OfimundoRed,
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            // 📋 FOOTER
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "© 2026 StockMaster Pro",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "Todos los derechos reservados",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

// 👇 Los siguientes componentes se mantienen IGUAL que antes
// (ProfileHeader, ProfileStats, SettingsSection, SettingItemRow, StatItem)

@Composable
fun ProfileHeader(user: UserProfile) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = user.nombre.split(" ").map { it.first() }.take(2).joinToString(""),
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Información
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.nombre,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = user.email,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )

                // Badge de rol
                Surface(
                    modifier = Modifier.padding(top = 8.dp),
                    color = when (user.rol) {
                        UserRole.ADMINISTRADOR -> MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
                        UserRole.SUPERVISOR -> MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                        UserRole.OPERADOR -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                        UserRole.INVITADO -> MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    },
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = user.rol.name,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = when (user.rol) {
                            UserRole.ADMINISTRADOR -> MaterialTheme.colorScheme.error
                            UserRole.SUPERVISOR -> MaterialTheme.colorScheme.primary
                            UserRole.OPERADOR -> MaterialTheme.colorScheme.secondary
                            UserRole.INVITADO -> MaterialTheme.colorScheme.outline
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileStats() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(
                icon = Icons.Outlined.QrCodeScanner,
                value = "147",
                label = "Escaneos"
            )
            StatItem(
                icon = Icons.Outlined.Inventory,
                value = "23",
                label = "Asignaciones"
            )
            StatItem(
                icon = Icons.Outlined.Build,
                value = "12",
                label = "Mantenciones"
            )
        }
    }
}

@Composable
fun StatItem(
    icon: ImageVector,
    value: String,
    label: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 4.dp)
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
fun SettingsSection(
    title: String,
    items: List<SettingItem>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            // Título de la sección
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )

            Divider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )

            // Items de configuración
            items.forEachIndexed { index, item ->
                SettingItemRow(item = item)

                if (index < items.size - 1) {
                    Divider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SettingItemRow(item: SettingItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (item.type == SettingType.CLICKABLE) {
                    Modifier.clickable { item.onClick?.invoke() }
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icono
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }

        // Texto
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp)
        ) {
            Text(
                text = item.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = item.subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        // Control según tipo
        when (item.type) {
            SettingType.SWITCH -> {
                Switch(
                    checked = item.switchState,
                    onCheckedChange = item.onSwitchChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        uncheckedThumbColor = MaterialTheme.colorScheme.onSurface,
                        uncheckedTrackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                )
            }
            SettingType.CLICKABLE -> {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Ver más",
                    tint = MaterialTheme.colorScheme.outline
                )
            }
            SettingType.INFO -> {
                // Sin control adicional
            }
        }
    }
}