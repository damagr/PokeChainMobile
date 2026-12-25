package com.pokechain.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pokechain.R
import com.pokechain.data.models.PokemonType

private val Coral = Color(0xFFC93320)
private val Yellow = Color(0xFFFFCB3D)

private val LightColors = lightColorScheme(
    primary = Color(0xFFB92A18),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFBDCD5),
    onPrimaryContainer = Color(0xFF410A02),
    secondary = Color(0xFF645D5F),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFBDCD5),
    onSecondaryContainer = Color(0xFF410A02),
    tertiary = Color(0xFF7F2F80),
    background = Color.White,
    onBackground = Color(0xFF1D1A1B),
    surface = Color.White,
    onSurface = Color(0xFF1D1A1B),
    surfaceVariant = Color(0xFFE4DFDD),
    onSurfaceVariant = Color(0xFF645D5F),
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF9F7F6),
    surfaceContainer = Color(0xFFF4F2F1),
    surfaceContainerHigh = Color(0xFFF4F2F1),
    surfaceContainerHighest = Color(0xFFF4F2F1),
    outline = Color(0xFF7D7577),
    outlineVariant = Color(0xFFDDD8D6),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF9C8A),
    onPrimary = Color(0xFF4A0E05),
    primaryContainer = Color(0xFF6B2116),
    onPrimaryContainer = Color(0xFFFFDAD3),
    secondary = Color(0xFFB9AFB1),
    onSecondary = Color(0xFF252022),
    secondaryContainer = Color(0xFF6B2116),
    onSecondaryContainer = Color(0xFFFFDAD3),
    tertiary = Color(0xFFE0A6E4),
    background = Color(0xFF171415),
    onBackground = Color(0xFFF6F1EF),
    surface = Color(0xFF171415),
    onSurface = Color(0xFFF6F1EF),
    surfaceVariant = Color(0xFF40383A),
    onSurfaceVariant = Color(0xFFB9AFB1),
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = Color(0xFF110F10),
    surfaceContainerLow = Color(0xFF1E1A1B),
    surfaceContainer = Color(0xFF252022),
    surfaceContainerHigh = Color(0xFF252022),
    surfaceContainerHighest = Color(0xFF252022),
    outline = Color(0xFF9A8F91),
    outlineVariant = Color(0xFF3D3638),
)

/** Colores de marca que Material no contempla. El morado de «oscuro» es `colorScheme.tertiary`. */
@Immutable
data class PokeColors(
    val dark: Boolean,
    /** Cabeceras sin Pokémon ni tipo elegido */
    val hero: Color,
    val onHero: Color = Color.White,
    /** Campo de búsqueda dentro de la cabecera */
    val field: Color,
    val onField: Color,
    /** Barras de comparación */
    val bar: Color,
    /** Botón principal */
    val action: Color = Coral,
    val onAction: Color = Color.White,
    /** Lo que el usuario viene a buscar: la cadena */
    val accent: Color = Yellow,
    val onAccent: Color = Color(0xFF1D1A1B),
)

private val LightPoke = PokeColors(
    dark = false,
    hero = Color(0xFFD93A26),
    field = Color.White,
    onField = Color(0xFF645D5F),
    bar = Color(0xFFD93A26),
)
private val DarkPoke = PokeColors(
    dark = true,
    hero = Color(0xFF8E2215),
    field = Color(0xFF2A1512),
    onField = Color(0xFFE9C9C3),
    bar = Color(0xFFF0624C),
)

private val LocalPokeColors = staticCompositionLocalOf { LightPoke }

val MaterialTheme.poke: PokeColors
    @Composable get() = LocalPokeColors.current

/** Fondo y texto de una cabecera teñida por el tipo; de noche, el mismo color apagado. */
fun PokemonType.headerColors(dark: Boolean): Pair<Color, Color> =
    if (dark) lerp(color, Color(0xFF0B0A12), 0.56f) to Color.White else color to onColor

private val Barlow = FontFamily(
    Font(R.font.barlow_regular, FontWeight.Normal),
    Font(R.font.barlow_medium, FontWeight.Medium),
    Font(R.font.barlow_semibold, FontWeight.SemiBold),
    Font(R.font.barlow_bold, FontWeight.Bold),
)

private val BarlowSemiCondensed = FontFamily(
    Font(R.font.barlow_semi_condensed_semibold, FontWeight.SemiBold),
    Font(R.font.barlow_semi_condensed_bold, FontWeight.Bold),
)

private fun title(size: Int, line: Int, weight: FontWeight = FontWeight.SemiBold) =
    TextStyle(fontFamily = BarlowSemiCondensed, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp)

private fun text(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(fontFamily = Barlow, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp)

/** Barlow Semi Condensed para títulos y cifras; Barlow para el resto. */
private val PokeTypography = Typography(
    displayLarge = title(80, 80, FontWeight.Bold),
    displayMedium = title(44, 48, FontWeight.Bold),
    displaySmall = title(40, 44, FontWeight.Bold),
    headlineLarge = title(34, 40, FontWeight.Bold),
    headlineMedium = title(28, 32, FontWeight.Bold),
    headlineSmall = title(24, 30),
    titleLarge = title(22, 28),
    titleMedium = title(20, 24),
    titleSmall = text(16, 22, FontWeight.SemiBold),
    bodyLarge = text(17, 24),
    bodyMedium = text(16, 22),
    bodySmall = text(15, 20),
    labelLarge = text(16, 20, FontWeight.SemiBold),
    labelMedium = text(14, 18, FontWeight.Medium),
    labelSmall = text(13, 16, FontWeight.Medium),
)

private val PokeShapes = Shapes(
    extraSmall = RoundedCornerShape(14.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun PokeChainTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalPokeColors provides if (darkTheme) DarkPoke else LightPoke) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = PokeTypography,
            shapes = PokeShapes,
            content = content
        )
    }
}
