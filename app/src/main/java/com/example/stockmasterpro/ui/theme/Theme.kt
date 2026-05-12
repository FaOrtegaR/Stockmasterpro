// ui/theme/Theme.kt
package com.example.stockmasterpro.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import com.google.accompanist.systemuicontroller.rememberSystemUiController

// Light Color Scheme
private val LightColorScheme = lightColorScheme(
    primary = OfimundoDarkBlue,
    onPrimary = White,
    primaryContainer = OfimundoDarkBlue.copy(alpha = 0.1f),
    onPrimaryContainer = OfimundoDarkBlue,

    secondary = OfimundoPurple,
    onSecondary = White,
    secondaryContainer = OfimundoPurple.copy(alpha = 0.1f),
    onSecondaryContainer = OfimundoPurple,

    tertiary = OfimundoBlueLight,
    onTertiary = OfimundoDarkBlue,
    tertiaryContainer = OfimundoBlueLight.copy(alpha = 0.1f),
    onTertiaryContainer = OfimundoDarkBlue,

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

// Dark Color Scheme
private val DarkColorScheme = darkColorScheme(
    primary = OfimundoPurple,
    onPrimary = White,
    primaryContainer = OfimundoPurple.copy(alpha = 0.2f),
    onPrimaryContainer = White,

    secondary = OfimundoBlueLight,
    onSecondary = OfimundoDarkBlue,
    secondaryContainer = OfimundoBlueLight.copy(alpha = 0.2f),
    onSecondaryContainer = White,

    tertiary = OfimundoRed,
    onTertiary = White,
    tertiaryContainer = OfimundoRed.copy(alpha = 0.2f),
    onTertiaryContainer = White,

    background = Color(0xFF121212),
    onBackground = White,
    surface = Color(0xFF1E1E1E),
    onSurface = White,
    surfaceVariant = Color(0xFF2C2C2C),
    onSurfaceVariant = Color(0xFFCCCCCC),
    outline = Color(0xFF444444),
    outlineVariant = Color(0xFF333333),
    error = OfimundoRed,
    onError = White,
    errorContainer = OfimundoRed.copy(alpha = 0.2f),
    onErrorContainer = White,
    inverseSurface = White,
    inverseOnSurface = OfimundoDarkBlue,
    inversePrimary = OfimundoPurple,
    surfaceTint = OfimundoPurple
)

@Composable
fun StockMasterProTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    // Configurar colores de la barra de estado
    val systemUiController = rememberSystemUiController()
    SideEffect {
        systemUiController.setStatusBarColor(
            color = colorScheme.primary,
            darkIcons = !darkTheme
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = StockMasterTypography,
        content = content
    )
}