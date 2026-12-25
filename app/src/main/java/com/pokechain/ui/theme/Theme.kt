package com.pokechain.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF1A73E8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD3E3FD),
    secondary = Color(0xFF5F6368),
    surface = Color(0xFFFAFAFA),
    background = Color(0xFFF5F5F5),
    // Sin definir, Material usa sus lilas por defecto y desentonan con el azul
    onPrimaryContainer = Color(0xFF041E49),
    secondaryContainer = Color(0xFFD3E3FD),
    onSecondaryContainer = Color(0xFF041E49),
    surfaceVariant = Color(0xFFE1E5EA),
    onSurfaceVariant = Color(0xFF444746),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFF0F4F9),
    surfaceContainerHigh = Color(0xFFF0F4F9),
    surfaceContainerHighest = Color(0xFFE6EBF2),
    outline = Color(0xFF747775),
    outlineVariant = Color(0xFFC4C7C5),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8AB4F8),
    onPrimary = Color(0xFF003B8F),
    primaryContainer = Color(0xFF004BA0),
    secondary = Color(0xFF9AA0A6),
    surface = Color(0xFF1E1E1E),
    background = Color(0xFF121212),
    onPrimaryContainer = Color(0xFFD3E3FD),
    secondaryContainer = Color(0xFF17406F),
    onSecondaryContainer = Color(0xFFD3E3FD),
    surfaceVariant = Color(0xFF3C4043),
    onSurfaceVariant = Color(0xFFC4C7C5),
    surfaceContainerLow = Color(0xFF1E2023),
    surfaceContainer = Color(0xFF23262A),
    surfaceContainerHigh = Color(0xFF2A2D31),
    surfaceContainerHighest = Color(0xFF2F3338),
    outline = Color(0xFF8E918F),
    outlineVariant = Color(0xFF444746),
)

@Composable
fun PokeChainTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
