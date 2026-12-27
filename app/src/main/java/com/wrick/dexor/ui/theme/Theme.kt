package com.wrick.dexor.ui.theme

import androidx.annotation.StringRes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.wrick.dexor.R

enum class ThemeMode(@StringRes val label: Int) {
    SYSTEM(R.string.theme_system),
    LIGHT(R.string.theme_light),
    DARK(R.string.theme_dark);

    fun isDark(systemDark: Boolean) = when (this) {
        SYSTEM -> systemDark
        LIGHT -> false
        DARK -> true
    }
}

val DarkColors = darkColorScheme(
    primary = Color(0xFF90CAF9),
    onPrimary = Color(0xFF003354),
    primaryContainer = Color(0xFF1E3A5F),
    onPrimaryContainer = Color(0xFFDCEEFF),
    secondary = Color(0xFFFFB87B),
    onSecondary = Color(0xFF482600),
    secondaryContainer = Color(0xFF402B19),
    onSecondaryContainer = Color(0xFFFFDEBC),
    tertiary = Color(0xFF92DBA5),
    background = Color(0xFF090A0C),
    onBackground = Color(0xFFECEFF1),
    surface = Color(0xFF0F1115),
    onSurface = Color(0xFFECEFF1),
    surfaceContainer = Color(0xFF131720),
    surfaceContainerHigh = Color(0xFF1A2130),
    surfaceVariant = Color(0xFF202937),
    onSurfaceVariant = Color(0xFFB1BFCA),
    outline = Color(0xFF8293A4),
    outlineVariant = Color(0xFF313B49)
)

val LightColors = lightColorScheme(
    primary = Color(0xFF005F9E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E9FF),
    onPrimaryContainer = Color(0xFF07365E),
    secondary = Color(0xFF904B00),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE6CD),
    onSecondaryContainer = Color(0xFF582D00),
    tertiary = Color(0xFF196735),
    background = Color(0xFFF3F6FB),
    onBackground = Color(0xFF17202C),
    surface = Color.White,
    onSurface = Color(0xFF17202C),
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFEBF1F9),
    surfaceVariant = Color(0xFFE3EAF3),
    onSurfaceVariant = Color(0xFF4A5A6C),
    outline = Color(0xFF718197),
    outlineVariant = Color(0xFFCED9E6)
)
