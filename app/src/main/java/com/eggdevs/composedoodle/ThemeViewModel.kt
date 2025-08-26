package com.eggdevs.composedoodle

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ThemeState(
    val isDarkTheme: Boolean = false,
    val isDynamicColorEnabled: Boolean = true
)

sealed interface ThemeAction {
    data object ToggleDarkMode : ThemeAction
    data object ToggleDynamicColor : ThemeAction
}

/**
 * ViewModel for managing app theme preferences.
 */
class ThemeViewModel : ViewModel() {

    private val _state = MutableStateFlow(ThemeState())
    val state = _state.asStateFlow()

    fun onAction(action: ThemeAction) {
        when (action) {
            ThemeAction.ToggleDarkMode -> toggleDarkMode()
            ThemeAction.ToggleDynamicColor -> toggleDynamicColor()
        }
    }

    private fun toggleDarkMode() {
        _state.update {
            it.copy(isDarkTheme = !it.isDarkTheme)
        }
    }

    private fun toggleDynamicColor() {
        _state.update {
            it.copy(isDynamicColorEnabled = !it.isDynamicColorEnabled)
        }
    }
}
