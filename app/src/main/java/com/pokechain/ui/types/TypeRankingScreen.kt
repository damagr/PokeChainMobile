package com.pokechain.ui.types

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pokechain.data.dialgadex.NameTranslator
import com.pokechain.data.dialgadex.PokemonTypeEntry
import com.pokechain.data.dialgadex.PokemonTypeProvider
import com.pokechain.data.dialgadex.PvEScrapingEngine
import com.pokechain.data.models.AppLanguage
import com.pokechain.data.models.PvERankingEntry
import com.pokechain.data.models.PokemonType
import com.pokechain.data.models.Strings
import com.pokechain.ui.components.screenInsets
import com.pokechain.ui.components.HeaderToggle
import com.pokechain.ui.components.LoadErrorCard
import com.pokechain.ui.components.LoadingMessage
import com.pokechain.ui.components.PokemonRow
import com.pokechain.ui.components.ScreenHeader
import com.pokechain.ui.components.TypePicker
import com.pokechain.ui.theme.headerColors
import com.pokechain.ui.theme.poke
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TypeRankingScreen(
    language: AppLanguage,
    onBack: () -> Unit,
    engine: PvEScrapingEngine,
    typeProvider: PokemonTypeProvider,
    onPokemonClick: (PvERankingEntry) -> Unit = {}
) {
    val context = LocalContext.current
    val translator = remember { NameTranslator(context) }

    var selectedType by rememberSaveable { mutableStateOf<PokemonType?>(null) }
    var isGlobal by rememberSaveable { mutableStateOf(true) }
    var showMega by rememberSaveable { mutableStateOf(true) }
    var rawResults by remember { mutableStateOf<List<PvERankingEntry>>(emptyList()) }
    var lastFetchKey by rememberSaveable { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var refreshKey by remember { mutableStateOf(0) }
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) { typeProvider.ensureLoaded() }

    LaunchedEffect(selectedType, isGlobal, refreshKey) {
        isLoading = true
        failed = false
        try {
            val typeKey = selectedType?.nameEn ?: "Any"
            val count = if (isGlobal) 200 else 50
            rawResults = engine.computeByType(typeKey, count)
            // El motor devuelve vacío si dialgadex falla o no responde a tiempo
            failed = rawResults.isEmpty()
            // Scroll solo si cambió la consulta (un refetch de reentrada con cache la conserva)
            if (lastFetchKey != typeKey) {
                listState.scrollToItem(0)
                lastFetchKey = typeKey
            }
        } catch (e: Exception) {
            // Cambiar de tipo cancela esta carga: no es un error ni debe tocar la nueva
            currentCoroutineContext().ensureActive()
            failed = true
            rawResults = emptyList()
        }
        isLoading = false
    }

    // Filtrado derivado en cliente: alternar Mega no relanza el scrape ni resetea el scroll
    val results = remember(rawResults, showMega) {
        val filtered = if (showMega) rawResults else rawResults.filter { !it.form.startsWith("Mega") }
        filtered.mapIndexed { index, entry -> entry.copy(originalRank = index + 1) }
    }

    val best = results.maxOfOrNull { it.rat } ?: 1.0
    val poke = MaterialTheme.poke
    val (container, content) = selectedType?.headerColors(poke.dark) ?: (poke.hero to poke.onHero)

    Scaffold(
        contentWindowInsets = screenInsets,
        topBar = {
            ScreenHeader(
                title = Strings.typeRankingSection(language),
                language = language,
                onBack = onBack,
                container = container,
                content = content,
                actions = {
                    HeaderToggle(Strings.tagMega(language), showMega, container) { showMega = it }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            TypePicker(
                selected = selectedType,
                language = language,
                withGlobal = true,
                onSelect = {
                    selectedType = it
                    isGlobal = it == null
                }
            )

            when {
                isLoading -> LoadingMessage(Strings.pveLoading(language))

                failed -> Box(Modifier.padding(20.dp)) {
                    LoadErrorCard(Strings.loadFailed(language), language, onRetry = { refreshKey++ })
                }

                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp)
                    ) {
                        items(results, key = { "${it.id}-${it.form}-${it.shadow}" }) { entry ->
                            val moveset = buildString {
                                append(entry.fm?.let { translator.getMoveName(it, language) } ?: "-")
                                if (entry.fmIsElite) append("*")
                                append(" / ")
                                append(entry.cm?.let { translator.getMoveName(it, language) } ?: "-")
                                if (entry.cmIsElite) append("*")
                            }
                            PokemonRow(
                                rank = entry.originalRank,
                                name = cleanName(entry, language),
                                score = "%.2f eDPS".format(entry.rat),
                                fraction = (entry.rat / best).toFloat(),
                                subtitle = entry.tier?.let { "${Strings.typeRankingTier(language, it)} — $moveset" } ?: moveset,
                                tags = listOfNotNull(if (entry.shadow) Strings.tagShadow(language) else null),
                                barColor = selectedType?.color ?: poke.bar,
                                spriteUrl = typeProvider.resolveSpriteUrl(entry.id, entry.name, entry.form, entry.shadow),
                                onClick = { onPokemonClick(entry) }
                            )
                        }
                    }
                }
            }
        }
    }
}

internal fun cleanName(entry: PvERankingEntry, language: AppLanguage): String {
    val name = entry.name
    // dialgadex devuelve form en formatos mixtos: CamelCase ("MegaY", "MegaZ", "Mega") y
    // speciesId suffix ("primal", "crowned_sword", "gmax", "dynamax", etc.)
    // Nota: dialgadex da form='Mega' también para Primal, pero el name ya incluye "Primal ".
    val normalizedForm = when (entry.form.lowercase()) {
        "mega_x", "megax" -> "Mega X"
        "mega_y", "megay" -> "Mega Y"
        "megaz" -> "Mega Z"
        "mega" -> "Mega"
        "primal" -> "Primal"
        "gmax" -> "Gigantamax"
        "dynamax" -> "Dynamax"
        "crowned_sword" -> "Crowned Sword"
        "crowned_shield" -> "Crowned Shield"
        "eternamax" -> "Eternamax"
        else -> entry.form
    }
    return when {
        normalizedForm == "Normal" -> name
        // El name de dialgadex ya trae el nombre completo para Megas/Primal
        name.startsWith("Mega ") || name.startsWith("Primal ") -> name
        normalizedForm.startsWith("Mega") -> "${PokemonTypeEntry.translateForm(normalizedForm, language) ?: normalizedForm} $name"
        normalizedForm == "Primal" -> "${PokemonTypeEntry.translateForm(normalizedForm, language) ?: "Primal"} $name"
        else -> {
            val translated = PokemonTypeEntry.translateForm(normalizedForm, language) ?: normalizedForm
            "$name ($translated)"
        }
    }
}