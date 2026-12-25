package com.pokechain.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pokechain.data.models.AppLanguage
import com.pokechain.data.models.Strings
import com.pokechain.ui.theme.poke

/** La cadena, en amarillo: [title], el texto (tocar lo despliega) y su longitud. */
@Composable
fun SearchStringCard(title: String, searchString: String, language: AppLanguage) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Surface(
        color = MaterialTheme.poke.accent,
        contentColor = MaterialTheme.poke.onAccent,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier
                .clickable(
                    onClickLabel = if (expanded) Strings.collapse(language) else Strings.expand(language)
                ) { expanded = !expanded }
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.headlineMedium)
            Text(
                text = searchString,
                style = MaterialTheme.typography.bodySmall,
                maxLines = if (expanded) Int.MAX_VALUE else 3,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = Strings.characters(language, searchString.length),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/** Cabecera de una cadena generada: con qué filtros, botón para cambiarlos y la cadena (o aviso si no hay nada). */
@Composable
fun GeneratedChain(
    summary: String,
    count: Int,
    searchString: String,
    language: AppLanguage,
    onEdit: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(onClick = onEdit) { Text(Strings.filters(language)) }
        }
        if (count == 0) {
            // Sin Pokémon la cadena quedaría mal formada: no ofrecerla
            Text(
                text = Strings.chainNoMatches(language),
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            SearchStringCard(Strings.chainCount(language, count), searchString, language)
        }
    }
}
