// ui/utils/ScreenUtils.kt
package com.example.stockmasterpro.ui.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun rememberScreenSize(): ScreenSize {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val screenHeight = configuration.screenHeightDp.dp

    return when {
        screenWidth < 360.dp -> ScreenSize.Small  // Teléfonos pequeños
        screenWidth < 400.dp -> ScreenSize.Normal // Teléfonos normales
        screenWidth < 600.dp -> ScreenSize.Large  // Teléfonos grandes
        else -> ScreenSize.ExtraLarge              // Tablets
    }
}

enum class ScreenSize {
    Small,
    Normal,
    Large,
    ExtraLarge
}

@Composable
fun getResponsiveValue(
    small: Dp,
    normal: Dp,
    large: Dp,
    extraLarge: Dp
): Dp {
    val screenSize = rememberScreenSize()
    return when (screenSize) {
        ScreenSize.Small -> small
        ScreenSize.Normal -> normal
        ScreenSize.Large -> large
        ScreenSize.ExtraLarge -> extraLarge
    }
}

@Composable
fun getResponsiveSp(
    small: Int,
    normal: Int,
    large: Int,
    extraLarge: Int
): Int {
    val screenSize = rememberScreenSize()
    return when (screenSize) {
        ScreenSize.Small -> small
        ScreenSize.Normal -> normal
        ScreenSize.Large -> large
        ScreenSize.ExtraLarge -> extraLarge
    }
}