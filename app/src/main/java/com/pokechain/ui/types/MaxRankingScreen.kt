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
import com.pokechain.data.dialgadex.MaxBattleLoader
import com.pokechain.data.dialgadex.MaxBattleScrapingEngine
import com.pokechain.data.dialgadex.MaxBattleSnapshot
import com.pokechain.data.dialgadex.NameTranslator
import com.pokechain.data.dialgadex.PokemonTypeProvider
import com.pokechain.data.models.AppLanguage
import com.pokechain.data.models.PvERankingEntry
import com.pokechain.data.models.PokemonType
import com.pokechain.data.models.Strings
import com.pokechain.ui.components.screenInsets
import com.pokechain.ui.components.LoadingMessage
import com.pokechain.ui.components.PokemonRow
import com.pokechain.ui.components.ScreenHeader
import com.pokechain.ui.components.TypePicker
import com.pokechain.ui.theme.headerColors
import com.pokechain.ui.theme.poke
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaxRankingScreen(
    language: AppLanguage,
    onBack: () -> Unit,
    engine: MaxBattleScrapingEngine,
    typeProvider: PokemonTypeProvider,
    onPokemonClick: (PvERankingEntry) -> Unit = {}
) {
    val context = LocalContext.current
    val translator = remember { NameTranslator(context) }
    val scope = rememberCoroutineScope()

    var selectedType by rememberSaveable { mutableStateOf<PokemonType?>(null) }
    var results by remember { mutableStateOf<List<PvERankingEntry>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var refreshKey by remember { mutableIntStateOf(0) }
    var cancelled by remember { mutableStateOf(false) }
    var loadJob by remember { mutableStateOf<Job?>(null) }
    val listState = rememberLazyListState()

    // Respaldo local de los rankings (por si dittobase no es accesible)
    val snapshot = remember { MaxBattleSnapshot.load(context) }
    val loader = remember(engine, snapshot) {
        MaxBattleLoader({ type, count -> engine.computeMaxByType(type, count) }, snapshot)
    }

    LaunchedEffect(Unit) {
        typeProvider.ensureLoaded()
    }

    LaunchedEffect(selectedType, refreshKey) {
        val type = selectedType ?: return@LaunchedEffect
        val slug = type.nameEn.lowercase()

        error = null
        cancelled = false

        // 1) Datos guardados: al instante y sin red. Si existen, la pantalla
        //    nunca puede quedarse en blanco ni con el spinner girando.
        val local = loader.localEntries(slug, 10)
        if (local.isNotEmpty()) {
            results = local
            isLoading = false
        } else {
            results = emptyList()
            isLoading = true
        }

        // 2) Actualización desde la fuente en segundo plano: si responde, la
        //    lista se refresca; si no, se conserva la local.
        loadJob = launch {
            try {
                when (val result = loader.refresh(slug, 10)) {
                    is MaxBattleLoader.Result.Live -> {
                        results = result.entries
                    }
                    is MaxBattleLoader.Result.Failed -> {
                        // Sin datos guardados y sin red: solo queda el error
                        if (results.isEmpty()) {
                            error = if (result.isNetwork) {
                                Strings.maxRankingNoConnection(language)
                            } else {
                                Strings.maxRankingNoData(language)
                            }
                        }
                    }
                }
                if (results.isNotEmpty()) listState.scrollToItem(0)
            } catch (e: CancellationException) {
                // Botón Cancelar o salir de la pantalla: no es un error
                cancelled = true
                throw e
            } finally {
                isLoading = false
            }
        }
        loadJob?.invokeOnCompletion { loadJob = null }
    }

    val best = results.maxOfOrNull { it.rat } ?: 1.0
    val poke = MaterialTheme.poke
    val (container, content) = selectedType?.headerColors(poke.dark) ?: (poke.hero to poke.onHero)

    Scaffold(
        contentWindowInsets = screenInsets,
        topBar = {
            ScreenHeader(
                title = Strings.maxRankingSection(language),
                language = language,
                onBack = onBack,
                container = container,
                content = content
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            TypePicker(
                selected = selectedType,
                language = language,
                withGlobal = false,
                onSelect = { selectedType = it }
            )

            when {
                isLoading -> LoadingMessage(Strings.maxRankingLoading(language)) {
                    TextButton(onClick = { loadJob?.cancel() }) { Text(Strings.maxRankingCancel(language)) }
                }

                error != null -> {
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = error!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(Modifier.height(6.dp))
                        TextButton(onClick = { refreshKey++ }) {
                            Text(Strings.retry(language))
                        }
                    }
                }

                selectedType != null && !isLoading && error == null && results.isEmpty() && !cancelled -> {
                    // La fuente puede cambiar de estructura o fallar sin
                    // excepción: nunca dejar la lista en blanco silencioso
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = Strings.maxRankingNoData(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                        TextButton(onClick = { refreshKey++ }) {
                            Text(Strings.retry(language))
                        }
                    }
                }

                selectedType != null -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp)
                    ) {
                        items(results, key = { it.originalRank to it.name to it.form }) { entry ->
                            // Dittobase no muestra el fast move: subtitle = solo el Max Move
                            val moveset = entry.cm?.let { translator.getMoveName(it, language) } ?: "-"
                            PokemonRow(
                                rank = entry.originalRank,
                                name = cleanMaxName(entry),
                                score = "%.1f".format(entry.rat),
                                fraction = (entry.rat / best).toFloat(),
                                subtitle = "$moveset, ${Strings.maxDamage(language)}",
                                barColor = selectedType?.color ?: poke.bar,
                                spriteUrl = entry.spriteUrl
                                    ?: typeProvider.resolveSpriteUrlForMax(entry.id, entry.name, entry.form),
                                onClick = { onPokemonClick(entry) }
                            )
                        }
                    }
                }

                else -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = Strings.maxRankingPickType(language),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

/**
 * Helpers de la pantalla del Top por Max.
 */
private fun cleanMaxName(entry: PvERankingEntry): String {
    return when (entry.form) {
        "Dynamax" -> "Dynamax ${entry.name}"
        "Gigantamax" -> "Gigantamax ${entry.name}"
        "Crowned Sword", "Crowned Shield" -> "${entry.name} (${entry.form})"
        "Eternamax" -> "Eternamax ${entry.name}"
        else -> entry.name
    }
}