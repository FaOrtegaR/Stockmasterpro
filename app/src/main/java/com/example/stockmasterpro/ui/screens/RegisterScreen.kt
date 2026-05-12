// ui/screens/RegisterScreen.kt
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
import com.example.stockmasterpro.ui.theme.*
import com.example.stockmasterpro.ui.utils.ScreenSize
import com.example.stockmasterpro.ui.utils.rememberScreenSize
import com.example.stockmasterpro.ui.utils.getResponsiveValue
import com.example.stockmasterpro.ui.utils.getResponsiveSp
import java.util.regex.Pattern

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onBackPressed: () -> Unit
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

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    // Estados para validaciones
    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }
    var registerError by remember { mutableStateOf<String?>(null) }

    // Validación de nombre
    fun validateName(): Boolean {
        nameError = when {
            fullName.isBlank() -> "El nombre completo es requerido"
            !fullName.contains(" ") -> "Ingresa nombre y apellido"
            fullName.split(" ").size < 2 -> "Ingresa nombre y apellido"
            fullName.matches(Regex(".*[0-9].*")) -> "El nombre no debe contener números"
            fullName.matches(Regex(".*[@#\$%^&+=!¡¿?.,;:/()\\[\\]{}<>].*")) -> "El nombre no debe contener caracteres especiales"
            else -> null
        }
        return nameError == null
    }

    // Validación de email
    fun validateEmail(): Boolean {
        val emailPattern = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
        )

        emailError = when {
            email.isBlank() -> "El correo electrónico es requerido"
            !emailPattern.matcher(email).matches() -> "Ingresa un correo electrónico válido"
            else -> null
        }
        return emailError == null
    }

    // Validación de contraseña
    fun validatePassword(): Boolean {
        val hasUpperCase = password.matches(Regex(".*[A-Z].*"))
        val hasLowerCase = password.matches(Regex(".*[a-z].*"))
        val hasNumber = password.matches(Regex(".*[0-9].*"))
        val hasSpecialChar = password.matches(Regex(".*[@#\$%^&+=!].*"))

        passwordError = when {
            password.isBlank() -> "La contraseña es requerida"
            password.length < 8 -> "La contraseña debe tener al menos 8 caracteres"
            !hasUpperCase -> "Debe contener al menos una mayúscula"
            !hasLowerCase -> "Debe contener al menos una minúscula"
            !hasNumber -> "Debe contener al menos un número"
            !hasSpecialChar -> "Debe contener al menos un carácter especial (@#\$%^&+=!)"
            else -> null
        }
        return passwordError == null
    }

    // Validación de confirmar contraseña
    fun validateConfirmPassword(): Boolean {
        confirmPasswordError = when {
            confirmPassword.isBlank() -> "Confirma tu contraseña"
            confirmPassword != password -> "Las contraseñas no coinciden"
            else -> null
        }
        return confirmPasswordError == null
    }

    // Validación del formulario
    fun validateForm(): Boolean {
        val isNameValid = validateName()
        val isEmailValid = validateEmail()
        val isPasswordValid = validatePassword()
        val isConfirmValid = validateConfirmPassword()
        return isNameValid && isEmailValid && isPasswordValid && isConfirmValid
    }

    // Simulación de registro
    fun handleRegister() {
        registerError = null

        if (!validateForm()) {
            return
        }

        isLoading = true

        CoroutineScope(Dispatchers.Main).launch {
            delay(1500)

            val emailExists = email == "test@test.com" || email == "admin@test.com"

            if (emailExists) {
                isLoading = false
                emailError = "Este correo electrónico ya está registrado"
                registerError = "No se pudo completar el registro"
            } else {
                isLoading = false
                onRegisterSuccess()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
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
                    // Logo
                    Box(
                        modifier = Modifier
                            .size(logoContainerSize)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(2.dp, MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
                            .shadow(4.dp, RoundedCornerShape(20.dp), clip = true),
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
                    // Título
                    Text(
                        text = "Crear Cuenta",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    // Subtítulo
                    Text(
                        text = "Regístrate en StockMaster Pro",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // 👤 NOMBRE COMPLETO
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            nameError = null
                            registerError = null
                        },
                        label = { Text("Nombre completo") },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Person,
                                contentDescription = "Nombre",
                                tint = if (nameError != null)
                                    MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(iconSize)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        isError = nameError != null,
                        supportingText = nameError?.let {
                            { Text(it, color = MaterialTheme.colorScheme.error, fontSize = errorFontSize) }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = if (nameError != null)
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

                    // 📧 EMAIL
                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            emailError = null
                            registerError = null
                        },
                        label = { Text("Correo electrónico") },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Email,
                                contentDescription = "Email",
                                tint = if (emailError != null)
                                    MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(iconSize)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        isError = emailError != null,
                        supportingText = emailError?.let {
                            { Text(it, color = MaterialTheme.colorScheme.error, fontSize = errorFontSize) }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = if (emailError != null)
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
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = fieldFontSize)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // 🔒 CONTRASEÑA
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            passwordError = null
                            if (confirmPassword.isNotBlank()) {
                                validateConfirmPassword()
                            }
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
                                    contentDescription = "Visibilidad",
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

                    Spacer(modifier = Modifier.height(12.dp))

                    // 🔒 CONFIRMAR CONTRASEÑA
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            confirmPasswordError = null
                        },
                        label = { Text("Confirmar contraseña") },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Lock,
                                contentDescription = "Confirmar",
                                tint = if (confirmPasswordError != null)
                                    MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(iconSize)
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                Icon(
                                    imageVector = if (confirmPasswordVisible)
                                        Icons.Filled.Visibility
                                    else
                                        Icons.Filled.VisibilityOff,
                                    contentDescription = "Visibilidad",
                                    tint = if (confirmPasswordError != null)
                                        MaterialTheme.colorScheme.error
                                    else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(iconSize)
                                )
                            }
                        },
                        visualTransformation = if (confirmPasswordVisible) VisualTransformation.None
                        else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                        isError = confirmPasswordError != null,
                        supportingText = confirmPasswordError?.let {
                            { Text(it, color = MaterialTheme.colorScheme.error, fontSize = errorFontSize) }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = if (confirmPasswordError != null)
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

                    // ❌ MENSAJE DE ERROR GENERAL
                    if (registerError != null) {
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
                                text = registerError!!,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = errorFontSize,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 🟦 BOTÓN REGISTRARSE
                    Button(
                        onClick = { handleRegister() },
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
                                text = "Registrarse",
                                fontSize = buttonFontSize,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // ⬅️ BOTÓN VOLVER
        IconButton(
            onClick = onBackPressed,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .size(iconSize * 2.5f)
                .background(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp)
                )
                .clip(RoundedCornerShape(12.dp))
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Volver",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}