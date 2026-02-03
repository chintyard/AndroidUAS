package com.example.uasplanner.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ================= LIGHT THEME =================
private val LightCustomColorScheme = lightColorScheme(
    primary = BrownPrimary,
    onPrimary = White,
    primaryContainer = BeigeSecondary,
    onPrimaryContainer = Black,

    secondary = BeigeSecondary,
    onSecondary = Black,
    secondaryContainer = CreamBackground,
    onSecondaryContainer = Black,

    tertiary = BrownPrimary,
    onTertiary = White,

    background = CreamBackground,
    onBackground = Black,

    surface = White,
    onSurface = Black,
    surfaceVariant = BeigeSecondary,
    onSurfaceVariant = Black,

    error = ErrorRed,
    onError = White,

    outline = OutlineColor,
    outlineVariant = DividerColor,

    scrim = Black.copy(alpha = 0.3f),
    surfaceTint = BrownPrimary
)

// ================= DARK THEME =================
private val DarkCustomColorScheme = darkColorScheme(
    primary = BeigeSecondary,
    onPrimary = Black,

    secondary = BrownPrimary,
    onSecondary = White,

    background = Color(0xFF1C1C1C),
    onBackground = White,

    surface = Color(0xFF2A2A2A),
    onSurface = White,

    error = ErrorRed,
    onError = White,

    outline = BeigeSecondary
)

@Composable
fun UASPlannerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkCustomColorScheme
    } else {
        LightCustomColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
