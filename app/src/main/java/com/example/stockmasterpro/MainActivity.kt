// MainActivity.kt
package com.example.stockmasterpro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

import com.example.stockmasterpro.data.EquipmentRepository
import com.example.stockmasterpro.data.SessionManager
import com.example.stockmasterpro.data.ThemeManager
import com.example.stockmasterpro.data.UserProfile
import com.example.stockmasterpro.data.ProductData
import com.example.stockmasterpro.ui.screens.*
import com.example.stockmasterpro.ui.theme.*
import com.example.stockmasterpro.ui.viewmodels.ThemeViewModel

class ThemeViewModelFactory(
    private val themeManager: ThemeManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ThemeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ThemeViewModel(themeManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class MainActivity : ComponentActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var themeManager: ThemeManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)
        themeManager = ThemeManager(this)

        setContent {
            val themeViewModel: ThemeViewModel = viewModel(
                factory = ThemeViewModelFactory(themeManager)
            )

            val systemDarkTheme = isSystemInDarkTheme()
            var followSystem by remember { mutableStateOf(true) }

            LaunchedEffect(Unit) {
                followSystem = themeManager.isFollowingSystem.first()
            }

            val isDarkTheme = if (followSystem) {
                systemDarkTheme
            } else {
                themeViewModel.isDarkTheme
            }

            LaunchedEffect(systemDarkTheme) {
                if (followSystem) {
                    themeViewModel.updateTheme(systemDarkTheme)
                }
            }

            StockMasterProTheme(darkTheme = isDarkTheme) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        AppNavigationWithSession(
                            sessionManager = sessionManager,
                            themeManager = themeManager,
                            themeViewModel = themeViewModel
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppNavigationWithSession(
    sessionManager: SessionManager,
    themeManager: ThemeManager,
    themeViewModel: ThemeViewModel
) {
    val navController = rememberNavController()
    val lifecycleOwner = LocalLifecycleOwner.current

    var startDestination by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(2000)
        val hasSession = sessionManager.hasActiveSession()
        startDestination = if (hasSession) "dashboard" else "login"
        isLoading = false
    }

    if (isLoading) {
        SplashScreen(onSplashComplete = {})
    } else {
        NavHost(
            navController = navController,
            startDestination = startDestination ?: "login"
        ) {
            // 🔐 LOGIN
            composable("login") {
                LoginScreen(
                    onLoginSuccess = { user ->
                        lifecycleOwner.lifecycleScope.launch {
                            sessionManager.saveSession(user)
                            navController.navigate("dashboard") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    },
                    onNavigateToForgotPassword = {
                        navController.navigate("forgotPassword")
                    },
                    onNavigateToRegister = {
                        navController.navigate("register")
                    },
                    sessionManager = sessionManager
                )
            }

            // 📝 REGISTRO
            composable("register") {
                RegisterScreen(
                    onRegisterSuccess = {
                        navController.navigate("login") {
                            popUpTo("register") { inclusive = true }
                        }
                    },
                    onBackPressed = {
                        navController.navigate("login") {
                            popUpTo("register") { inclusive = true }
                        }
                    }
                )
            }

            // 🔑 OLVIDÉ CONTRASEÑA
            composable("forgotPassword") {
                ForgotPasswordScreen(
                    onResetSuccess = {
                        navController.navigate("login") {
                            popUpTo("forgotPassword") { inclusive = true }
                        }
                    },
                    onBackPressed = {
                        navController.navigate("login") {
                            popUpTo("forgotPassword") { inclusive = true }
                        }
                    }
                )
            }

            // 📊 DASHBOARD - AHORA CON NAVCONTROLLER
            composable("dashboard") {
                DashboardScreen(
                    navController = navController,
                    onNavigateToScanner = {
                        navController.navigate("scanner")
                    },
                    onNavigateToProductDetail = { productId ->
                        navController.navigate("product_detail/$productId")
                    },
                    onNavigateToProfile = {
                        navController.navigate("profile")
                    },
                    onNavigateToAbout = {
                        navController.navigate("about")
                    },
                    onLogout = {
                        lifecycleOwner.lifecycleScope.launch {
                            sessionManager.logout()
                            navController.navigate("login") {
                                popUpTo("dashboard") { inclusive = true }
                            }
                        }
                    }
                )
            }

            // 📷 ESCÁNER QR
            composable("scanner") {
                ScannerScreen(
                    onQrScanned = { qrCode ->
                        navController.navigate("product_detail/$qrCode") {
                            popUpTo("scanner") { inclusive = true }
                        }
                    },
                    onBackPressed = {
                        navController.popBackStack()
                    }
                )
            }

            // ℹ️ DETALLE DEL PRODUCTO
            composable(
                route = "product_detail/{qrCode}?responsibleUser={responsibleUser}",
                arguments = listOf(
                    androidx.navigation.navArgument("qrCode") { type = androidx.navigation.NavType.StringType },
                    androidx.navigation.navArgument("responsibleUser") {
                        type = androidx.navigation.NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val qrCode = backStackEntry.arguments?.getString("qrCode") ?: ""
                val responsibleUser = backStackEntry.arguments?.getString("responsibleUser")
                val product = EquipmentRepository.getEquipmentByQR(qrCode)

                if (product != null) {
                    ProductDetailScreen(
                        product = product,
                        responsibleUser = responsibleUser,
                        onBackPressed = { navController.popBackStack() },
                        onBackToDashboard = {
                            navController.navigate("dashboard") {
                                popUpTo("product_detail") { inclusive = true }
                                popUpTo("scanner") { inclusive = true }
                            }
                        },
                        onAssign = { productId ->
                            println("Asignar producto: $productId")
                        },
                        onMaintenance = { productId ->
                            println("Mantención producto: $productId")
                        },
                        onRepair = { productId ->
                            println("Reparación producto: $productId")
                        },
                        onFinalizeMaintenance = { productId ->
                            println("Finalizar mantención: $productId")
                        },
                        onFinalizeRepair = { productId ->
                            println("Finalizar reparación: $productId")
                        },
                        onProductUpdated = { productoActualizado ->
                            // 👇 ESTA LÍNEA EN AMBOS ARCHIVOS
                            EquipmentRepository.updateEquipment(productoActualizado)
                            println("✅ Producto actualizado en repositorio global: ${productoActualizado.nombre} - Estado: ${productoActualizado.estado}")
                        }
                    )
                } else {
                    // ❌ QR NO VÁLIDO
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(White),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(40.dp))
                                    .background(OfimundoRed.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Error,
                                    contentDescription = "Error",
                                    tint = OfimundoRed,
                                    modifier = Modifier.size(48.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "QR No Válido",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = OfimundoDarkBlue
                            )

                            Text(
                                text = "El código escaneado no corresponde",
                                fontSize = 16.sp,
                                color = DarkGray,
                                modifier = Modifier.padding(top = 8.dp)
                            )

                            Text(
                                text = "a ningún equipo registrado",
                                fontSize = 16.sp,
                                color = DarkGray
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        navController.navigate("scanner") {
                                            popUpTo("product_detail") { inclusive = true }
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = OfimundoPurple
                                    ),
                                    border = BorderStroke(1.dp, OfimundoPurple)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Reintentar",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Reintentar")
                                }

                                Button(
                                    onClick = {
                                        navController.navigate("dashboard") {
                                            popUpTo("product_detail") { inclusive = true }
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = OfimundoDarkBlue
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Home,
                                        contentDescription = "Dashboard",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Dashboard")
                                }
                            }
                        }
                    }
                }
            }

            // 👤 PERFIL
            composable("profile") {
                ProfileScreen(
                    onBackPressed = {
                        navController.popBackStack()
                    },
                    onEditProfile = { navController.navigate("edit_profile") },
                    onChangePassword = { navController.navigate("change_password") },
                    onLogout = {
                        lifecycleOwner.lifecycleScope.launch {
                            sessionManager.logout()
                            navController.navigate("login") {
                                popUpTo("dashboard") { inclusive = true }
                            }
                        }
                    },
                    onTermsClick = { navController.navigate("terms") },
                    onPrivacyClick = { navController.navigate("privacy") },
                    themeManager = themeManager,
                    themeViewModel = themeViewModel
                )
            }

            // ✏️ EDITAR PERFIL
            composable("edit_profile") {
                EditProfileScreen(
                    onBackPressed = { navController.popBackStack() },
                    onSaveProfile = { navController.popBackStack() }
                )
            }

            // 📄 TÉRMINOS
            composable("terms") {
                TermsScreen(onBackPressed = { navController.popBackStack() })
            }

            // 🔏 PRIVACIDAD
            composable("privacy") {
                PrivacyScreen(onBackPressed = { navController.popBackStack() })
            }

            // ℹ️ ACERCA DE
            composable("about") {
                AboutScreen(
                    onBackPressed = {
                        navController.popBackStack()
                    }
                )
            }

            // 🔐 CAMBIAR CONTRASEÑA
            composable("change_password") {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Cambiar Contraseña - En construcción")
                }
            }
        }
    }
}