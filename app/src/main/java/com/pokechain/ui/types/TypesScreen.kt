package com.pokechain.ui.types

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pokechain.data.dialgadex.NameTranslator
import com.pokechain.data.dialgadex.PokemonTypeEntry
import com.pokechain.data.dialgadex.PokemonTypeProvider
import com.pokechain.data.dialgadex.PvEScrapingEngine
import com.pokechain.data.models.AppLanguage
import com.pokechain.data.models.PokemonType
import com.pokechain.data.models.PvERankingEntry
import com.pokechain.data.models.PvPLeague
import com.pokechain.data.models.Strings
import com.pokechain.data.models.TypeChart
import com.pokechain.data.pvpoke.PvPokeApi
import com.pokechain.data.pvpoke.GameMasterResponse
import com.pokechain.data.pvpoke.PvPRawEntry
import com.pokechain.ui.components.*
import com.pokechain.ui.theme.headerColors
import com.pokechain.ui.theme.poke
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.math.RoundingMode
import java.text.DecimalFormat
import kotlin.math.abs
import kotlin.math.ln

@Composable
fun TypesScreen(
    language: AppLanguage,
    onBack: () -> Unit,
    engine: PvEScrapingEngine,
    typeProvider: PokemonTypeProvider,
    initialRankingEntry: PvERankingEntry? = null
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val context = LocalContext.current
    val translator = remember { NameTranslator(context) }

    var query by rememberSaveable { mutableStateOf("") }
    var tab by rememberSaveable { mutableStateOf(0) }
    val searchFocus = remember { FocusRequester() }
    var selectedEntry by rememberSaveable { mutableStateOf<PokemonTypeEntry?>(null) }
    var isLoadingTypes by remember { mutableStateOf(true) }
    var typeLoadFailed by remember { mutableStateOf(false) }
    var loadAttempt by remember { mutableStateOf(0) }

    // ── PvE state: engine + cache shared across Pokémon lookups ─────
    val pveEngine = engine
    var pveAttempt by remember { mutableStateOf(0) }
    var pveRankingCache by remember { mutableStateOf<List<PvERankingEntry>>(emptyList()) }
    var isPveLoading by remember { mutableStateOf(true) }
    var pveError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(loadAttempt) {
        isLoadingTypes = true
        typeProvider.ensureLoaded() // no lanza: si falla, isLoaded sigue en false
        typeLoadFailed = !typeProvider.isLoaded
        isLoadingTypes = false
    }

    // ── Pre-calentar motor PvE en segundo plano ───────────────────
    LaunchedEffect(Unit) {
        pveEngine.warmUp()
    }

    // ── Resolver la entrada inicial (llegada desde un ranking) ────
    // Polling: independiente de la recomposición — espera a que el GameMaster cargue
    LaunchedEffect(initialRankingEntry) {
        val req = initialRankingEntry ?: return@LaunchedEffect
        var waited = 0
        while (!typeProvider.isLoaded && waited < 300) { // 300 × 200ms = 60s máx
            kotlinx.coroutines.delay(200)
            waited++
        }
        if (!typeProvider.isLoaded) return@LaunchedEffect
        val resolved = typeProvider.resolveEntryForRanking(req.id, req.name, req.form, req.shadow)
        // Guard de carrera: si el usuario ya seleccionó otro Pokémon durante la espera, no pisar
        if (resolved != null && selectedEntry == null) {
            selectedEntry = resolved
        }
    }

    // ── Auto-fetch PvE al seleccionar Pokémon ────────────────────
    LaunchedEffect(selectedEntry, pveAttempt) {
        if (selectedEntry == null) return@LaunchedEffect
        isPveLoading = true
        pveError = null
        try {
            pveRankingCache = pveEngine.compute(300).mapIndexed { index, entry ->
                entry.copy(originalRank = index + 1)
            }
            // El motor devuelve vacío si dialgadex falla: no es "fuera del ranking"
            if (pveRankingCache.isEmpty()) pveError = Strings.loadFailed(language)
        } catch (e: Exception) {
            // Cambiar de Pokémon cancela esta carga: no es un error
            currentCoroutineContext().ensureActive()
            pveError = Strings.loadFailed(language)
        }
        isPveLoading = false
    }

    val entry = selectedEntry
    val poke = MaterialTheme.poke
    val (container, content) = entry?.types?.firstOrNull()?.headerColors(poke.dark) ?: (poke.hero to poke.onHero)

    // Sin Pokémon elegido se viene a buscar: teclado listo
    LaunchedEffect(entry == null) {
        if (entry == null && initialRankingEntry == null) searchFocus.requestFocus()
    }

    Scaffold(
        contentWindowInsets = screenInsets,
        topBar = {
            ScreenHeader(
                title = Strings.typesSection(language),
                language = language,
                onBack = onBack,
                container = container,
                content = content,
                actions = {
                    if (entry != null) ChangePokemonButton(language) {
                        query = ""
                        selectedEntry = null
                    }
                }
            ) {
                if (entry == null) {
                    HeaderSearchField(query, { query = it }, language, searchFocus)
                } else {
                    PokemonHero(
                        overline = "#${entry.dex}",
                        title = entry.displayName(language, translator),
                        caption = entry.types.joinToString(" / ") { it.displayName(language) },
                        spriteUrl = typeProvider.spriteUrlFor(entry.speciesId, entry.dex)
                    )
                    HeaderTabs(listOf(Strings.typesTab(language), "PvP", "PvE"), tab, onSelect = { tab = it })
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding()) {
            if (entry == null) {
                PokemonPicker(
                    query = query,
                    loading = isLoadingTypes,
                    failed = typeLoadFailed,
                    onRetry = { loadAttempt++ },
                    typeProvider = typeProvider,
                    translator = translator,
                    language = language,
                    onPick = {
                        keyboard?.hide()
                        selectedEntry = it
                    }
                )
            } else {
                PokemonTypeDetail(
                    entry = entry,
                    tab = tab,
                    language = language,
                    translator = translator,
                    pveRankingCache = pveRankingCache,
                    isPveLoading = isPveLoading,
                    pveError = pveError,
                    onFetchPvE = { pveAttempt++ },
                    pveEngine = pveEngine,
                    typeProvider = typeProvider
                )
            }
        }
    }
}

@Composable
private fun PokemonTypeDetail(
    entry: PokemonTypeEntry,
    tab: Int,
    language: AppLanguage,
    translator: NameTranslator,
    pveRankingCache: List<PvERankingEntry>,
    isPveLoading: Boolean,
    pveError: String?,
    onFetchPvE: () -> Unit,
    pveEngine: PvEScrapingEngine,
    typeProvider: PokemonTypeProvider
) {
    // ── PvP rankings state ──────────────────────────────────────
    var pvpRanks by remember { mutableStateOf<List<PvpLeagueRank>>(emptyList()) }
    var isPvpLoading by remember { mutableStateOf(false) }
    var pvpError by remember { mutableStateOf<String?>(null) }

    // ── Type ranking state ─────────────────────────────────────
    val typeRankingCache = remember { mutableStateMapOf<String, List<PvERankingEntry>>() }
    // Sub-cache con movimientos subóptimos (para extraer el mejor ataque elegible sin "+")
    val typeSubCache = remember { mutableStateMapOf<String, List<PvERankingEntry>>() }
    val typeLoadingMap = remember { mutableStateMapOf<String, Boolean>() }
    val typeErrorMap = remember { mutableStateMapOf<String, String?>() }

    // ── Fetch PvP: all 32 leagues, dual normal + shadow ─────────
    LaunchedEffect(entry.speciesId) {
        isPvpLoading = true
        pvpError = null
        try {
            // Reutilizar el GameMaster del provider compartido si ya está descargado
            val gm = typeProvider.gameMasterResponse ?: PvPokeApi.fetchGameMaster()
            if (gm == null) {
                // Sin red no hay datos de PvP: avisar y no romper la pantalla
                pvpError = Strings.noConnection(language)
                isPvpLoading = false
                return@LaunchedEffect
            }
            val targetDex = entry.dex
            val allLeagues = PvPLeague.entries

            // Phase 1: 3 main leagues in parallel
            val mainLeagues = listOf(PvPLeague.GREAT, PvPLeague.ULTRA, PvPLeague.MASTER)
            val mainRanks = coroutineScope {
                mainLeagues.map { league ->
                    async { fetchLeagueRank(league, gm, targetDex, language) }
                }.awaitAll()
            }

            // Phase 2: remaining 29 cups in parallel
            val cupLeagues = allLeagues.filter { it !in mainLeagues }
            val cupRanks = coroutineScope {
                cupLeagues.map { league ->
                    async { fetchLeagueRank(league, gm, targetDex, language) }
                }.awaitAll()
            }

            pvpRanks = (mainRanks + cupRanks)
                .filter { it.ranks.isNotEmpty() }
                .sortedBy { it.league.ordinal }
        } catch (e: Exception) {
            currentCoroutineContext().ensureActive()
            pvpError = Strings.loadFailed(language)
        }
        isPvpLoading = false
    }

    // ── Auto-fetch type rankings ───────────────────────────────
    LaunchedEffect(entry.speciesId) {
        entry.types.forEach { type ->
            val typeKey = type.nameEn
            typeLoadingMap[typeKey] = true
            typeErrorMap.remove(typeKey)
            try {
                val results = pveEngine.computeByType(typeKey, 25)
                typeRankingCache[typeKey] = results
                if (results.isEmpty()) {
                    typeErrorMap[typeKey] = Strings.loadFailed(language)
                    typeLoadingMap[typeKey] = false
                    return@forEach
                }
                // Búsqueda subóptima para extraer el mejor ataque elegible (sin "+")
                val subResults = pveEngine.computeByType(typeKey, 25, suboptimal = true)
                typeSubCache[typeKey] = subResults
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                // Con el ranking ya cargado solo falló el ataque elegible: no taparlo
                if (typeRankingCache[typeKey].isNullOrEmpty()) {
                    typeErrorMap[typeKey] = Strings.loadFailed(language)
                }
            }
            typeLoadingMap[typeKey] = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            // Cada pestaña empieza arriba
            .verticalScroll(remember(tab) { ScrollState(0) })
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        when (tab) {
            0 -> {
                EffectivenessSection(Strings.weakTo(language), entry.types, language) { it > 1.0 }
                EffectivenessSection(Strings.resistantTo(language), entry.types, language) { it < 1.0 }
            }

            1 -> PvpRankings(pvpRanks, isPvpLoading, pvpError, language)

            else -> {
                PveSection(
                    header = { Text(Strings.pveGlobal(language), style = MaterialTheme.typography.titleLarge) },
                    entries = pveRankingCache.filter { it.id == entry.dex },
                    choosable = bestChoosableMoveset(
                        entry.types.mapNotNull { typeSubCache[it.nameEn] }.flatten(),
                        entry.dex
                    ),
                    loading = isPveLoading,
                    error = pveError,
                    onRetry = onFetchPvE,
                    emptyMessage = Strings.pveOutOfClass(language),
                    language = language,
                    translator = translator
                )
                entry.types.forEach { type ->
                    val ranking = typeRankingCache[type.nameEn].orEmpty()
                    val error = typeErrorMap[type.nameEn]
                    HorizontalDivider()
                    PveSection(
                        header = { TypeBadge(type, language) },
                        entries = ranking.filter { it.id == entry.dex },
                        choosable = bestChoosableMoveset(typeSubCache[type.nameEn].orEmpty(), entry.dex),
                        loading = typeLoadingMap[type.nameEn] == true || (ranking.isEmpty() && error == null),
                        error = error,
                        onRetry = null,
                        emptyMessage = Strings.pveTypeOutOfRanking(language),
                        language = language,
                        translator = translator
                    )
                }
            }
        }
    }
}

/** Tipos atacantes agrupados por multiplicador, del efecto más fuerte al más leve. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EffectivenessSection(
    title: String,
    defending: List<PokemonType>,
    language: AppLanguage,
    include: (Double) -> Boolean
) {
    val groups = remember(defending) {
        PokemonType.entries
            .groupBy { TypeChart.goMultiplier(it, defending) }
            .filterKeys { include(it) && abs(it - 1.0) > 0.001 }
            .toList()
            .sortedByDescending { (multiplier, _) -> abs(ln(multiplier)) }
    }
    Column {
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
        if (groups.isEmpty()) {
            Text(
                text = Strings.none(language),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        groups.forEachIndexed { index, (multiplier, types) ->
            if (index > 0) HorizontalDivider()
            Row(Modifier.padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "×" + formatMultiplier(multiplier),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.widthIn(min = 86.dp).padding(end = 12.dp)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    types.forEach { TypeBadge(it, language) }
                }
            }
        }
    }
}

/** 2,56 · 1,6 · 0,63 · 0,39: dos decimales como mucho, sin ceros de relleno. */
internal fun formatMultiplier(value: Double): String =
    DecimalFormat("0.##").apply { roundingMode = RoundingMode.HALF_UP }.format(value)

// ── PvP Rankings Card ───────────────────────────────────────────────

data class PvpFormRank(
    val speciesId: String,
    val formLabel: String,
    val isShadow: Boolean,
    val rank: Int,           // 1..100
)

data class PvpLeagueRank(
    val league: PvPLeague,
    val ranks: List<PvpFormRank>,   // one entry per form found in top 100
)

/** Puesto de una misma forma en una liga, en versión normal y oscura. */
internal data class PvpTableRow(val league: PvPLeague, val form: String?, val normal: Int?, val shadow: Int?)

/** Una fila por liga y forma; la forma base no lleva nombre. */
internal fun pvpTableRows(ranks: List<PvpLeagueRank>, language: AppLanguage): List<PvpTableRow> =
    ranks.flatMap { (league, forms) ->
        forms.groupBy { it.speciesId.removeSuffix("_shadow") }.map { (_, group) ->
            val label = group.first().formLabel
            val form = (if (group.first().isShadow) label.removeSuffix(Strings.pveShadow(language)) else label).trim()
            PvpTableRow(
                league = league,
                form = form.takeIf { it.isNotEmpty() && it != Strings.pveNormal(language) },
                normal = group.firstOrNull { !it.isShadow }?.rank,
                shadow = group.firstOrNull { it.isShadow }?.rank
            )
        }
    }

@Composable
private fun PvpRankings(
    ranks: List<PvpLeagueRank>,
    isLoading: Boolean,
    error: String?,
    language: AppLanguage
) {
    when {
        isLoading -> LoadingMessage(Strings.pvpLoading(language))
        error != null -> Text(error, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error)
        ranks.isEmpty() -> Text(
            text = Strings.pvpOutOfTop(language),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        else -> Column {
            Row(Modifier.padding(bottom = 6.dp)) {
                val style = MaterialTheme.typography.bodySmall
                val color = MaterialTheme.colorScheme.onSurfaceVariant
                Text(Strings.leagueOrCup(language), style = style, color = color, modifier = Modifier.weight(2f))
                Text(Strings.pveNormal(language), style = style, color = color, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                Text(Strings.pveShadow(language), style = style, color = color, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
            }
            pvpTableRows(ranks, language).forEach { row ->
                HorizontalDivider()
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 9.dp).semantics(mergeDescendants = true) {},
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(2f)) {
                        Text(
                            text = Strings.leagueName(row.league, language),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        row.form?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    RankCell(row.normal, row.normal != null && row.normal <= (row.shadow ?: Int.MAX_VALUE), MaterialTheme.colorScheme.onSurface)
                    RankCell(row.shadow, row.shadow != null && row.shadow < (row.normal ?: Int.MAX_VALUE), MaterialTheme.colorScheme.tertiary)
                }
            }
        }
    }
}

/** El mejor de los dos puestos va destacado. */
@Composable
private fun RowScope.RankCell(rank: Int?, best: Boolean, bestColor: Color) {
    Text(
        text = rank?.toString() ?: "–",
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = if (best) FontWeight.Bold else FontWeight.Normal,
        color = if (best) bestColor else MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.End,
        modifier = Modifier.weight(1f)
    )
}

// ── Helper: best choosable moveset (pure, testable) ────────────────

/**
 * Devuelve el mejor moveset elegible para un Pokémon: el de mejor posición
 * cuyo ataque cargado NO termina en "+" (el supermega predefinido no es
 * elegible por el jugador). Pensado para resultados con movimientos
 * subóptimos activados. Pure, testable.
 */
internal fun bestChoosableMoveset(
    suboptimal: List<PvERankingEntry>,
    targetDex: Int
): PvERankingEntry? =
    suboptimal
        .filter { it.id == targetDex && !(it.cm?.endsWith("+") ?: true) }
        .minByOrNull { it.originalRank }

// ── Helper: build form ranks from raw ranking entries (pure, testable) ──

internal fun buildFormRanks(
    raw: List<PvPRawEntry>,
    targetDex: Int,
    gm: GameMasterResponse,
    language: AppLanguage
): List<PvpFormRank> {
    val shadowTag = Strings.pveShadow(language)
    val normalTag = Strings.pveNormal(language)
    return raw.mapIndexedNotNull { idx, entry ->
        val dex = resolveDex(entry.speciesId, gm) ?: return@mapIndexedNotNull null
        if (dex != targetDex) return@mapIndexedNotNull null
        val rank = idx + 1
        if (rank > 100) return@mapIndexedNotNull null

        val isShadow = entry.speciesId.endsWith("_shadow")
        val base = entry.speciesId.removeSuffix("_shadow")
        val formBase = if (!base.contains("_")) {
            normalTag
        } else {
            val suffix = base.substringAfter("_")
            // ponytail: capitalize fallback suffix for EN (translateForm returns null in EN)
            PokemonTypeEntry.translateForm(suffix, language) ?: suffix.replaceFirstChar { it.uppercase() }
        }
        val formLabel = when {
            isShadow && formBase != normalTag -> "$formBase $shadowTag"
            isShadow -> shadowTag
            else -> formBase
        }
        PvpFormRank(entry.speciesId, formLabel, isShadow, rank)
    }
}

// ── Helper: fetch rank for a single league (network wrapper) ───────

private suspend fun fetchLeagueRank(
    league: PvPLeague,
    gm: GameMasterResponse,
    targetDex: Int,
    language: AppLanguage
): PvpLeagueRank {
    return try {
        val raw = PvPokeApi.fetchRankings(league.cp, league.cup)
        PvpLeagueRank(league, buildFormRanks(raw.orEmpty(), targetDex, gm, language))
    } catch (_: Exception) {
        PvpLeagueRank(league, emptyList())
    }
}

// ── Helper: resolve dex from a ranking entry speciesId ────────────

private fun resolveDex(speciesId: String, gm: GameMasterResponse): Int? {
    val cleanId = speciesId.removeSuffix("_shadow")
    return gm.pokemon.find { it.speciesId == cleanId }?.dex
}

// ── PvE: puesto de cada forma del Pokémon en un ranking ───────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PveSection(
    header: @Composable () -> Unit,
    entries: List<PvERankingEntry>,
    choosable: PvERankingEntry?,
    loading: Boolean,
    error: String?,
    onRetry: (() -> Unit)?,
    emptyMessage: String,
    language: AppLanguage,
    translator: NameTranslator
) {
    fun moveset(entry: PvERankingEntry): String {
        val fast = entry.fm?.let { translator.getMoveName(it, language) } ?: "-"
        val charged = entry.cm?.let { translator.getMoveName(it, language) } ?: "-"
        return "$fast${if (entry.fmIsElite) "*" else ""} / $charged${if (entry.cmIsElite) "*" else ""}"
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        header()
        when {
            loading -> Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                Text(
                    text = Strings.pveLoading(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            error != null -> {
                Text(error, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                if (onRetry != null) TextButton(onClick = onRetry) { Text(Strings.retry(language)) }
            }

            entries.isEmpty() -> Text(
                text = emptyMessage,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            else -> {
                val best = entries.minBy { it.originalRank }
                // Un supermega "+" es el ataque predefinido de la mega (nivel 4): arriba va
                // el mejor que el jugador puede elegir y, aparte, el de la mega
                val isSupermega = best.cm?.endsWith("+") == true
                (if (isSupermega) choosable else best)?.let {
                    Text(moveset(it), style = MaterialTheme.typography.bodyMedium)
                }
                if (isSupermega) {
                    Text(
                        text = "${Strings.pveMega4(language)}: ${moveset(best)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                    entries.sortedBy { it.originalRank }.forEach { entry ->
                        BigFigure(
                            value = "#${entry.originalRank}",
                            label = when {
                                entry.shadow -> Strings.pveShadow(language)
                                entry.form == "Normal" -> Strings.pveNormal(language)
                                // dialgadex da form='Mega' también para Primal → distinguir por nombre
                                entry.name.startsWith("Primal", ignoreCase = true) -> Strings.tagPrimal(language)
                                else -> PokemonTypeEntry.translateForm(entry.form, language) ?: entry.form
                            },
                            color = if (entry.shadow) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
