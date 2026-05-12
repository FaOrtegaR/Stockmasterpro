// ui/navigation/AppNavigation.kt
package com.example.stockmasterpro.ui.navigation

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.stockmasterpro.data.EquipmentRepository
import com.example.stockmasterpro.data.SessionManager
import com.example.stockmasterpro.data.ThemeManager
import com.example.stockmasterpro.data.ProductData
import com.example.stockmasterpro.ui.screens.*
import com.example.stockmasterpro.ui.theme.*
import com.example.stockmasterpro.ui.viewmodels.ThemeViewModel
import kotlinx.coroutines.launch

@Composable
fun AppNavigation(
    sessionManager: SessionManager,
    themeManager: ThemeManager,
    themeViewModel: ThemeViewModel
) {
    val navController = rememberNavController()
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        // 🎬 SPLASH
        composable("splash") {
            SplashScreen {
                navController.navigate("login") {
                    popUpTo("splash") { inclusive = true }
                }
            }
        }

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

        // 📊 DASHBOARD - CON NAVCONTROLLER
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
                androidx.navigation.navArgument("qrCode") {
                    type = androidx.navigation.NavType.StringType
                },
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
                    onBackPressed = {
                        navController.popBackStack()
                    },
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
                // ❌ QR NO RECONOCIDO
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        // Icono de error
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(40.dp))
                                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Error,
                                contentDescription = "Error",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(48.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "QR No Válido",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = "El código escaneado no corresponde",
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp)
                        )

                        Text(
                            text = "a ningún equipo registrado",
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Botones de acción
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
                                    contentColor = MaterialTheme.colorScheme.primary
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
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
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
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
                Text(
                    text = "Cambiar Contraseña - En construcción",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}