package com.pokechain.ui.components

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ScreenshotMonitor
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import coil.compose.AsyncImage
import com.pokechain.data.models.AppLanguage
import com.pokechain.data.models.Strings
import com.pokechain.ui.theme.poke

/** Iconos de la barra de estado legibles sobre una cabecera cuyo texto es [content]. */
@Composable
fun StatusBarIconsFor(content: Color) {
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = content.luminance() < 0.5f
    }
}

/** Cabecera a sangre de todas las pantallas: atrás, título, acciones y, debajo, [below]. */
@Composable
fun ScreenHeader(
    title: String,
    language: AppLanguage,
    onBack: () -> Unit,
    container: Color = MaterialTheme.poke.hero,
    content: Color = MaterialTheme.poke.onHero,
    actions: @Composable RowScope.() -> Unit = {},
    below: @Composable ColumnScope.() -> Unit = {}
) {
    StatusBarIconsFor(content)
    CompositionLocalProvider(LocalContentColor provides content) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(container)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
        ) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = 8.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = Strings.back(language))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                actions()
            }
            below()
        }
    }
}

/** Pestañas dentro de la cabecera. */
@Composable
fun HeaderTabs(titles: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp).selectableGroup()) {
        titles.forEachIndexed { index, title ->
            Column(
                Modifier
                    .weight(1f)
                    .selectable(selected = index == selected, role = Role.Tab, onClick = { onSelect(index) }),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (index == selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(if (index == selected) LocalContentColor.current else Color.Transparent)
                )
            }
        }
    }
}

/** El Pokémon de la pantalla (o su resultado en grande) junto a su sprite. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PokemonHero(
    overline: String,
    title: String,
    caption: String,
    spriteUrl: String,
    big: Boolean = false
) {
    // Con teclado o en horizontal la cabecera se encoge para no comerse el formulario
    val compact = WindowInsets.isImeVisible || LocalConfiguration.current.screenHeightDp < 480
    // Tamaño fijo: ampliar aún más la letra del sistema partiría la cifra
    val bigSize = with(LocalDensity.current) { 80.dp.toSp() }
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, bottom = if (compact) 8.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).semantics(mergeDescendants = true) { heading() }) {
            if (!compact) Text(overline, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(
                text = title,
                style = when {
                    compact -> MaterialTheme.typography.headlineMedium
                    big -> MaterialTheme.typography.displayLarge.copy(fontSize = bigSize, lineHeight = bigSize)
                    else -> MaterialTheme.typography.displaySmall
                },
                maxLines = if (compact || big) 1 else 3,
                overflow = TextOverflow.Ellipsis
            )
            if (!compact) Text(caption, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        }
        AsyncImage(
            model = spriteUrl,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(if (compact) 56.dp else 156.dp)
        )
    }
}

/** Buscador en forma de píldora para las cabeceras. */
@Composable
fun HeaderSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    language: AppLanguage,
    focusRequester: FocusRequester = remember { FocusRequester() }
) {
    val poke = MaterialTheme.poke
    TextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(Strings.searchAPokemon(language)) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = if (query.isEmpty()) null else {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Clear, contentDescription = Strings.clear(language))
                }
            }
        },
        singleLine = true,
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = poke.field,
            unfocusedContainerColor = poke.field,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedLeadingIconColor = poke.onField,
            unfocusedLeadingIconColor = poke.onField,
            focusedTrailingIconColor = poke.onField,
            unfocusedTrailingIconColor = poke.onField,
            focusedPlaceholderColor = poke.onField,
            unfocusedPlaceholderColor = poke.onField,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, bottom = 16.dp)
            .focusRequester(focusRequester)
    )
}

/** Volver a buscar cuando ya hay un Pokémon elegido. */
@Composable
fun ChangePokemonButton(language: AppLanguage, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(Icons.Default.Search, contentDescription = Strings.searchAnother(language))
    }
}

@Composable
fun ScanButton(language: AppLanguage, enabled: Boolean = true, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        border = BorderStroke(2.dp, LocalContentColor.current.copy(alpha = if (enabled) 1f else 0.4f)),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = LocalContentColor.current,
            disabledContentColor = LocalContentColor.current.copy(alpha = 0.6f)
        ),
        contentPadding = PaddingValues(horizontal = 14.dp)
    ) {
        Icon(Icons.Default.ScreenshotMonitor, contentDescription = null, Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(Strings.ivScanStartShowcase(language), maxLines = 1)
    }
}

/** Márgenes del cuerpo: barras del sistema y cámara, para que en apaisado siga alineado con la cabecera. */
val screenInsets: WindowInsets
    @Composable get() = WindowInsets.systemBars.union(WindowInsets.displayCutout)
