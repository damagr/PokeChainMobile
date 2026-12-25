package com.pokechain.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.pokechain.data.dialgadex.NameTranslator
import com.pokechain.data.dialgadex.PokemonTypeEntry
import com.pokechain.data.dialgadex.PokemonTypeProvider
import com.pokechain.data.models.AppLanguage
import com.pokechain.data.models.Strings

/** Cuerpo de las pantallas que empiezan eligiendo Pokémon: carga, error o lista filtrada por [query]. */
@Composable
fun PokemonPicker(
    query: String,
    loading: Boolean,
    failed: Boolean,
    onRetry: () -> Unit,
    typeProvider: PokemonTypeProvider,
    translator: NameTranslator,
    language: AppLanguage,
    onPick: (PokemonTypeEntry) -> Unit
) {
    val entries = remember(query, loading, language) {
        if (!typeProvider.isLoaded) emptyList()
        else typeProvider.searchAll(query.trim().trimStart('#'), translator, language)
    }
    when {
        failed -> Box(Modifier.padding(20.dp)) {
            LoadErrorCard(Strings.loadFailed(language), language, onRetry)
        }
        loading -> LoadingMessage(Strings.loadingPokemon(language))
        entries.isEmpty() -> Text(
            text = Strings.noPokemonFound(language, query),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(20.dp)
        )
        else -> LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp)) {
            items(entries, key = { it.speciesId }) { entry ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onPick(entry) }
                        .heightIn(min = 64.dp)
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AsyncImage(
                        model = typeProvider.spriteUrlFor(entry.speciesId, entry.dex),
                        contentDescription = null,
                        modifier = Modifier.size(48.dp)
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = entry.displayName(language, translator),
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "#${entry.dex}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    entry.types.forEach { TypeBadge(it, language, small = true) }
                }
                HorizontalDivider()
            }
        }
    }
}

@Composable
fun LoadingMessage(message: String, action: @Composable () -> Unit = {}) {
    Column(
        Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CircularProgressIndicator()
        Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        action()
    }
}
