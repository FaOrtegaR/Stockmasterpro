// ui/theme/Color.kt
package com.example.stockmasterpro.ui.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// ============================================
// PALETA CORPORATIVA OFIMUNDO
// ============================================

// COLOR 1 - Base (PANTONE 7457 C)
// HEX #CAF4FF | RGB 202/244/255
val OfimundoBlueLight = Color(0xFFCAF4FF)

// COLOR 2 - Principal (PANTONE 282 C)
// HEX #0E0C3C | RGB 14/12/60
val OfimundoDarkBlue = Color(0xFF0E0C3C)

// COLOR 3 - Énfasis 1 (PANTONE 192 C)
// HEX #E3314F | RGB 227/49/79
val OfimundoRed = Color(0xFFE3314F)

// COLOR 4 - Énfasis 2 (PANTONE 2746 C)
// HEX #2E2096 | RGB 46/32/150
val OfimundoPurple = Color(0xFF2E2096)

// ============================================
// DEGRADADO CORPORATIVO - CORREGIDO
// ============================================

// ✅ DEGRADADO CORRECTO: Color 4 (Púrpura) -> Color 3 (Rojo)
// Siempre horizontal en 180 grados, modo Luz Suave
val OfimundoGradientHeader = listOf(
    OfimundoPurple,  // #2E2096 - Púrpura (Color 4) - INICIO
    OfimundoRed      // #E3314F - Rojo (Color 3) - FIN
)

// Degradado inverso (si se necesita)
val OfimundoGradientHeaderInverse = listOf(
    OfimundoRed,     // #E3314F - Rojo
    OfimundoPurple   // #2E2096 - Púrpura
)

// ============================================
// COLORES DE APOYO
// ============================================

val White = Color(0xFFFFFFFF)
val LightGray = Color(0xFFF8F9FA)
val Gray = Color(0xFFE0E0E0)
val DarkGray = Color(0xFF4A4A4A)
val Black = Color(0xFF000000)

// Versiones con transparencia
val OfimundoPurpleAlpha = OfimundoPurple.copy(alpha = 0.1f)
val OfimundoRedAlpha = OfimundoRed.copy(alpha = 0.1f)
val OfimundoDarkBlueAlpha = OfimundoDarkBlue.copy(alpha = 0.1f)

// ============================================
// ESQUEMA DE COLORES MATERIAL 3
// ============================================

val StockMasterLightColorScheme = lightColorScheme(
    primary = OfimundoDarkBlue,
    onPrimary = White,
    primaryContainer = OfimundoDarkBlue.copy(alpha = 0.1f),
    onPrimaryContainer = OfimundoDarkBlue,

    secondary = OfimundoPurple,
    onSecondary = White,
    secondaryContainer = OfimundoPurple.copy(alpha = 0.1f),
    onSecondaryContainer = OfimundoPurple,

    tertiary = OfimundoRed,
    onTertiary = White,
    tertiaryContainer = OfimundoRed.copy(alpha = 0.1f),
    onTertiaryContainer = OfimundoRed,

    background = White,
    onBackground = OfimundoDarkBlue,

    surface = White,
    onSurface = OfimundoDarkBlue,
    surfaceVariant = LightGray,
    onSurfaceVariant = DarkGray,

    outline = Gray,
    outlineVariant = Gray.copy(alpha = 0.5f),

    error = OfimundoRed,
    onError = White,
    errorContainer = OfimundoRed.copy(alpha = 0.1f),
    onErrorContainer = OfimundoRed,

    inverseSurface = OfimundoDarkBlue,
    inverseOnSurface = White,
    inversePrimary = OfimundoPurple,

    surfaceTint = OfimundoDarkBlue
)