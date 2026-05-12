// ui/viewmodels/ThemeViewModel.kt
package com.example.stockmasterpro.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockmasterpro.data.ThemeManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ThemeViewModel(
    private val themeManager: ThemeManager
) : ViewModel() {

    var isDarkTheme by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            loadTheme()
        }
    }

    suspend fun loadTheme() {
        val followSystem = themeManager.isFollowingSystem.first()
        isDarkTheme = if (followSystem) {
            // No podemos acceder a isSystemInDarkTheme aquí
            // Este valor se pasará desde la UI
            false
        } else {
            themeManager.isDarkMode.first()
        }
    }

    fun updateTheme(dark: Boolean) {
        isDarkTheme = dark
    }

    fun setThemePreference(dark: Boolean, followSystem: Boolean) {
        viewModelScope.launch {
            themeManager.setFollowSystem(followSystem)
            if (!followSystem) {
                themeManager.setDarkMode(dark)
            }
            loadTheme()
        }
    }
}