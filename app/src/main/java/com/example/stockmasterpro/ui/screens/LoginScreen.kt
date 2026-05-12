// ui/screens/LoginScreen.kt
package com.example.stockmasterpro.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.*
import com.example.stockmasterpro.R
import com.example.stockmasterpro.data.SessionManager
import com.example.stockmasterpro.data.UserProfile
import com.example.stockmasterpro.data.UserRole
import com.example.stockmasterpro.ui.theme.*
import com.example.stockmasterpro.ui.utils.ScreenSize
import com.example.stockmasterpro.ui.utils.rememberScreenSize
import com.example.stockmasterpro.ui.utils.getResponsiveValue
import com.example.stockmasterpro.ui.utils.getResponsiveSp

@Composable
fun LoginScreen(
    onLoginSuccess: (UserProfile) -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    onNavigateToRegister: () -> Unit,
    sessionManager: SessionManager
) {
    val screenSize = rememberScreenSize()

    // ✅ DETECTAR MODO OSCURO
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5

    // 📏 VALORES ADAPTABLES SEGÚN TAMAÑO DE PANTALLA
    val headerHeight = getResponsiveValue(
        small = 140.dp,
        normal = 160.dp,
        large = 180.dp,
        extraLarge = 200.dp
    )

    val logoContainerSize = getResponsiveValue(
        small = 70.dp,
        normal = 80.dp,
        large = 90.dp,
        extraLarge = 100.dp
    )

    val logoImageSize = getResponsiveValue(
        small = 55.dp,
        normal = 65.dp,
        large = 75.dp,
        extraLarge = 85.dp
    )

    val titleFontSize = getResponsiveSp(
        small = 24,
        normal = 28,
        large = 30,
        extraLarge = 32
    ).sp

    val subtitleFontSize = getResponsiveSp(
        small = 14,
        normal = 16,
        large = 17,
        extraLarge = 18
    ).sp

    val buttonHeight = getResponsiveValue(
        small = 42.dp,
        normal = 48.dp,
        large = 52.dp,
        extraLarge = 56.dp
    )

    val buttonFontSize = getResponsiveSp(
        small = 13,
        normal = 14,
        large = 15,
        extraLarge = 16
    ).sp

    val cardPadding = getResponsiveValue(
        small = 12.dp,
        normal = 16.dp,
        large = 18.dp,
        extraLarge = 20.dp
    )

    val offsetAmount = getResponsiveValue(
        small = (-50).dp,
        normal = (-60).dp,
        large = (-65).dp,
        extraLarge = (-70).dp
    )

    val horizontalPadding = getResponsiveValue(
        small = 12.dp,
        normal = 16.dp,
        large = 18.dp,
        extraLarge = 20.dp
    )

    val iconSize = getResponsiveValue(
        small = 16.dp,
        normal = 18.dp,
        large = 20.dp,
        extraLarge = 22.dp
    )

    val fieldFontSize = getResponsiveSp(
        small = 12,
        normal = 14,
        large = 15,
        extraLarge = 16
    ).sp

    val errorFontSize = getResponsiveSp(
        small = 10,
        normal = 11,
        large = 12,
        extraLarge = 13
    ).sp

    val footerFontSize = getResponsiveSp(
        small = 9,
        normal = 10,
        large = 11,
        extraLarge = 12
    ).sp

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }

    var usernameError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var loginError by remember { mutableStateOf<String?>(null) }

    fun validateFields(): Boolean {
        var isValid = true

        usernameError = when {
            username.isBlank() -> {
                isValid = false
                "El usuario o email es requerido"
            }
            else -> null
        }

        passwordError = when {
            password.isBlank() -> {
                isValid = false
                "La contraseña es requerida"
            }
            else -> null
        }

        return isValid
    }

    fun handleLogin() {
        loginError = null

        if (!validateFields()) {
            return
        }

        isLoading = true

        CoroutineScope(Dispatchers.Main).launch {
            delay(1500)

            val isValidCredentials = (username == "admin" || username == "test@test.com") && password == "123456"

            if (isValidCredentials) {
                val user = UserProfile(
                    id = "1",
                    nombre = if (username == "admin") "Administrador" else "Usuario Test",
                    email = username,
                    departamento = "Tecnología",
                    cargo = "Analista",
                    telefono = "+56 9 1234 5678",
                    fechaIngreso = "15/01/2026",
                    rol = UserRole.SUPERVISOR
                )

                isLoading = false
                onLoginSuccess(user)
            } else {
                isLoading = false
                loginError = "Usuario o contraseña incorrectos"
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 🎨 HEADER CON DEGRADADO - ADAPTATIVO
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
        )

        // 🖼️ LOGO Y TEXTOS
        Box(
            modifier = Modifier
                .offset(y = offsetAmount)
                .fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Logo con fondo blanco (siempre visible)
                Box(
                    modifier = Modifier
                        .size(logoContainerSize)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(2.dp, MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
                        .shadow(
                            elevation = 4.dp,
                            shape = RoundedCornerShape(20.dp),
                            clip = true
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ofimundo1),
                        contentDescription = "Logo Ofimundo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(logoImageSize)
                            .padding(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "OfiLab",
                    fontSize = titleFontSize,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "STOCKMASTER PRO",
                    fontSize = subtitleFontSize,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
            }
        }

        // 📦 CARD DEL FORMULARIO
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding)
                .offset(y = (-30).dp)
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(20.dp),
                    clip = true
                ),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(cardPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Iniciar Sesión",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Text(
                    text = "Accede a tu cuenta de StockMaster Pro",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // 👤 CAMPO DE USUARIO
                OutlinedTextField(
                    value = username,
                    onValueChange = {
                        username = it
                        usernameError = null
                        loginError = null
                    },
                    label = { Text("Usuario o Email") },
                    leadingIcon = {
                        Icon(
                            Icons.Filled.Person,
                            contentDescription = "Usuario",
                            tint = if (usernameError != null)
                                MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(iconSize)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    isError = usernameError != null,
                    supportingText = usernameError?.let {
                        { Text(it, color = MaterialTheme.colorScheme.error, fontSize = errorFontSize) }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = if (usernameError != null)
                            MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.outline,
                        errorBorderColor = MaterialTheme.colorScheme.error,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        cursorColor = MaterialTheme.colorScheme.primary,
                        errorCursorColor = MaterialTheme.colorScheme.error,
                        errorLabelColor = MaterialTheme.colorScheme.error,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = fieldFontSize)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 🔒 CAMPO DE CONTRASEÑA
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        passwordError = null
                        loginError = null
                    },
                    label = { Text("Contraseña") },
                    leadingIcon = {
                        Icon(
                            Icons.Filled.Lock,
                            contentDescription = "Contraseña",
                            tint = if (passwordError != null)
                                MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(iconSize)
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible)
                                    Icons.Filled.Visibility
                                else
                                    Icons.Filled.VisibilityOff,
                                contentDescription = if (passwordVisible) "Ocultar contraseña"
                                else "Mostrar contraseña",
                                tint = if (passwordError != null)
                                    MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(iconSize)
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None
                    else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    isError = passwordError != null,
                    supportingText = passwordError?.let {
                        { Text(it, color = MaterialTheme.colorScheme.error, fontSize = errorFontSize) }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = if (passwordError != null)
                            MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.outline,
                        errorBorderColor = MaterialTheme.colorScheme.error,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        cursorColor = MaterialTheme.colorScheme.primary,
                        errorCursorColor = MaterialTheme.colorScheme.error,
                        errorLabelColor = MaterialTheme.colorScheme.error,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = fieldFontSize)
                )

                // ❌ MENSAJE DE ERROR DE CREDENCIALES
                if (loginError != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = "Error",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(iconSize)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = loginError!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = errorFontSize,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // ✅ Recordar y olvidó contraseña
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Checkbox(
                            checked = rememberMe,
                            onCheckedChange = { rememberMe = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = MaterialTheme.colorScheme.primary,
                                uncheckedColor = MaterialTheme.colorScheme.outline,
                                checkmarkColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.size(iconSize)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Recordarme",
                            fontSize = errorFontSize,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 0.dp)
                        )
                    }

                    TextButton(
                        onClick = onNavigateToForgotPassword,
                        modifier = Modifier.padding(end = 0.dp)
                    ) {
                        Text(
                            text = "¿Olvidaste contraseña?",
                            fontSize = errorFontSize,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 🟦 BOTÓN PRIMARIO
                Button(
                    onClick = { handleLogin() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(buttonHeight),
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(iconSize),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Iniciar Sesión",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = buttonFontSize,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 📝 Link a registro
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "¿No tienes una cuenta? ",
                fontSize = errorFontSize,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(
                onClick = onNavigateToRegister,
                modifier = Modifier
                    .padding(start = 0.dp)
                    .defaultMinSize(minWidth = 1.dp, minHeight = 1.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = "Regístrate aquí",
                    fontSize = errorFontSize,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 📋 Footer
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 30.dp, bottom = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Versión 1.0.0",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                fontSize = footerFontSize,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = "© 2026 StockMaster Pro.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                fontSize = footerFontSize
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}