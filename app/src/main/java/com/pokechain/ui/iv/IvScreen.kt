package com.pokechain.ui.iv

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pokechain.data.dialgadex.NameTranslator
import com.pokechain.data.dialgadex.PokemonTypeEntry
import com.pokechain.data.dialgadex.PokemonTypeProvider
import com.pokechain.data.iv.IvCalculator
import com.pokechain.data.iv.IvFormat
import com.pokechain.data.iv.IvResult
import com.pokechain.data.models.AppLanguage
import com.pokechain.data.models.BaseStats
import com.pokechain.data.models.Strings
import com.pokechain.data.scanner.ScannerMode
import com.pokechain.ui.components.*
import com.pokechain.ui.scanner.rememberScannerLauncher
import com.pokechain.ui.theme.headerColors
import com.pokechain.ui.theme.poke
import kotlin.math.roundToInt

@Composable
fun IvScreen(
    language: AppLanguage,
    typeProvider: PokemonTypeProvider,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val translator = remember { NameTranslator(context) }
    val keyboard = LocalSoftwareKeyboardController.current
    val cpFocus = remember { FocusRequester() }
    val atkFocus = remember { FocusRequester() }
    val defFocus = remember { FocusRequester() }
    val staFocus = remember { FocusRequester() }

    // ── Pokémon search state ──────────────────────────────────────
    var query by rememberSaveable { mutableStateOf("") }
    var selectedEntry by rememberSaveable { mutableStateOf<PokemonTypeEntry?>(null) }
    var isLoadingTypes by remember { mutableStateOf(true) }
    var typeLoadFailed by remember { mutableStateOf(false) }
    var loadAttempt by remember { mutableStateOf(0) }

    // ── IV input state ────────────────────────────────────────────
    var cpText by rememberSaveable { mutableStateOf("") }
    var atkIvText by rememberSaveable { mutableStateOf("") }
    var defIvText by rememberSaveable { mutableStateOf("") }
    var staIvText by rememberSaveable { mutableStateOf("") }

    // ── Results state ─────────────────────────────────────────────
    var results by rememberSaveable { mutableStateOf<List<IvResult>>(emptyList()) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var hasCalculated by rememberSaveable { mutableStateOf(false) }

    // ── Escáner en vivo (lectura de pantalla de Pokémon GO) ───────
    val startScanner = rememberScannerLauncher(ScannerMode.IV, language)

    LaunchedEffect(loadAttempt) {
        isLoadingTypes = true
        typeProvider.ensureLoaded() // no lanza: si falla, isLoaded sigue en false
        typeLoadFailed = !typeProvider.isLoaded
        isLoadingTypes = false
    }

    fun selectEntry(entry: PokemonTypeEntry?) {
        query = ""
        selectedEntry = entry
        cpText = ""
        atkIvText = ""
        defIvText = ""
        staIvText = ""
        results = emptyList()
        hasCalculated = false
        errorMessage = null
    }

    fun performCalculation() {
        errorMessage = null
        results = emptyList()

        val entry = selectedEntry
        if (entry == null) {
            errorMessage = Strings.ivSelectFirst(language)
            return
        }

        val baseStats = entry.baseStats
        if (baseStats == null) {
            errorMessage = when (language) {
                AppLanguage.EN -> "Base stats not available for this Pokémon"
                AppLanguage.ES -> "Estadísticas base no disponibles para este Pokémon"
            }
            return
        }

        val cp = cpText.toIntOrNull()
        val atk = atkIvText.toIntOrNull()
        val def = defIvText.toIntOrNull()
        val sta = staIvText.toIntOrNull()

        if (cp == null || atk == null || def == null || sta == null ||
            atk !in 0..15 || def !in 0..15 || sta !in 0..15 || cp < 10
        ) {
            errorMessage = Strings.ivInsertValid(language)
            return
        }

        results = IvCalculator.findLevel(
            baseAtk = baseStats.atk,
            baseDef = baseStats.def,
            baseSta = baseStats.hp,
            atkIv = atk,
            defIv = def,
            staIv = sta,
            targetCp = cp
        )
        hasCalculated = true
    }

    val entry = selectedEntry
    val poke = MaterialTheme.poke
    val (container, content) = entry?.types?.firstOrNull()?.headerColors(poke.dark) ?: (poke.hero to poke.onHero)
    val showResult = hasCalculated && results.isNotEmpty()

    Scaffold(
        contentWindowInsets = screenInsets,
        topBar = {
            ScreenHeader(
                title = Strings.ivCalculator(language),
                language = language,
                onBack = onBack,
                container = container,
                content = content,
                actions = {
                    // Escáner en vivo: lee PC e IVs de la pantalla de Pokémon GO
                    ScanButton(language, enabled = !isLoadingTypes, onClick = startScanner)
                    if (entry != null) ChangePokemonButton(language) { selectEntry(null) }
                }
            ) {
                if (entry == null) {
                    HeaderSearchField(query, { query = it }, language)
                } else {
                    val name = entry.displayName(language, translator)
                    val spriteUrl = typeProvider.spriteUrlFor(entry.speciesId, entry.dex)
                    if (showResult) {
                        PokemonHero(
                            overline = Strings.withCp(language, name, cpText),
                            title = Strings.percent(language, results.first().perfection.roundToInt()),
                            caption = results.singleOrNull()
                                ?.let { Strings.levelAndHp(language, formatLevel(it.level), it.hp) }
                                ?: Strings.severalLevels(language, results.joinToString { formatLevel(it.level) }),
                            spriteUrl = spriteUrl,
                            big = true
                        )
                    } else {
                        PokemonHero(
                            overline = "#${entry.dex}",
                            title = name,
                            caption = entry.types.joinToString(" / ") { it.displayName(language) },
                            spriteUrl = spriteUrl
                        )
                    }
                }
            }
        }
    ) { padding ->
        val body = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding()
        if (entry == null) {
            Box(body) {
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
                        selectEntry(it)
                    }
                )
            }
        } else Column(
            modifier = body.verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (showResult) {
                val atk = atkIvText.toIntOrNull() ?: 0
                val def = defIvText.toIntOrNull() ?: 0
                val sta = staIvText.toIntOrNull() ?: 0
                val typeColor = entry.types.firstOrNull()?.color ?: poke.bar
                Column {
                    IvBar(Strings.attack(language), atk, typeColor)
                    IvBar(Strings.defense(language), def, typeColor)
                    IvBar(Strings.stamina(language), sta, typeColor)
                }
                results.forEach { result ->
                    ProjectionCard(
                        result = result,
                        showLevel = results.size > 1,
                        baseStats = entry.baseStats,
                        atkIv = atk,
                        defIv = def,
                        staIv = sta,
                        language = language,
                        dex = entry.dex
                    )
                }
                val goName = buildGoName(entry.displayName(language, translator), results.first().perfection.roundToInt())
                CopyButton(Strings.copyValue(language, goName), goName, language)
                TextButton(
                    onClick = { hasCalculated = false },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(Strings.editData(language)) }
            } else {
                // ── CP input ──────────────────────────────────────────
                OutlinedTextField(
                    value = cpText,
                    onValueChange = {
                        cpText = it.filter { c -> c in '0'..'9' }.take(5)
                        hasCalculated = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(cpFocus),
                    label = { Text(Strings.ivCpLabel(language)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(onNext = { atkFocus.requestFocus() })
                )

                // ── IV inputs ─────────────────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = atkIvText,
                        onValueChange = { newValue ->
                            if (newValue.isEmpty() || (newValue.all { it.isDigit() } && newValue.toIntOrNull() in 0..15)) {
                                atkIvText = newValue
                                hasCalculated = false
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(atkFocus),
                        label = { Text(Strings.ivAtkLabel(language)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(onNext = { defFocus.requestFocus() })
                    )
                    OutlinedTextField(
                        value = defIvText,
                        onValueChange = { newValue ->
                            if (newValue.isEmpty() || (newValue.all { it.isDigit() } && newValue.toIntOrNull() in 0..15)) {
                                defIvText = newValue
                                hasCalculated = false
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(defFocus),
                        label = { Text(Strings.ivDefLabel(language)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(onNext = { staFocus.requestFocus() })
                    )
                    OutlinedTextField(
                        value = staIvText,
                        onValueChange = { newValue ->
                            if (newValue.isEmpty() || (newValue.all { it.isDigit() } && newValue.toIntOrNull() in 0..15)) {
                                staIvText = newValue
                                hasCalculated = false
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(staFocus),
                        label = { Text(Strings.ivHpLabel(language)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = {
                            performCalculation()
                            keyboard?.hide()
                        })
                    )
                }

                PrimaryButton(
                    label = Strings.ivCalculate(language),
                    onClick = {
                        performCalculation()
                        keyboard?.hide()
                    },
                    enabled = !isLoadingTypes
                )
                errorMessage?.let { ErrorMessage(it) }
                if (hasCalculated && errorMessage == null) {
                    Text(Strings.ivNoResults(language), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

/** Hasta dónde llega (PC y PS) y cuánto cuesta subirlo desde su nivel actual. */
@Composable
private fun ProjectionCard(
    result: IvResult,
    showLevel: Boolean,
    baseStats: BaseStats?,
    atkIv: Int,
    defIv: Int,
    staIv: Int,
    language: AppLanguage,
    dex: Int
) {
    // Máx de la tabla CPM (51.0 = best buddy); evita minLevel > maxLevel
    // cuando findLevel devuelve niveles 50.5/51.0 (crash de rango invertido)
    val maxLevel = 51.0
    val minLevel = result.level
    var targetLevel by rememberSaveable(minLevel) {
        mutableStateOf(defaultTargetLevel(minLevel))
    }
    var isShadow by rememberSaveable { mutableStateOf(false) }

    val projection = remember(targetLevel, baseStats) {
        if (baseStats == null) null
        else IvCalculator.calculateAtLevel(baseStats.atk, baseStats.def, baseStats.hp, atkIv, defIv, staIv, targetLevel)
    }
    val cost = remember(result.level, targetLevel, isShadow, dex) {
        IvCalculator.getPowerUpCost(result.level, targetLevel, isShadow, dex)
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (showLevel) {
                Text(
                    text = Strings.levelAndHp(language, formatLevel(result.level), result.hp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = Strings.raiseToLevel(language, formatLevel(targetLevel)),
                style = MaterialTheme.typography.titleLarge
            )
            if (maxLevel > minLevel) {
                Slider(
                    value = targetLevel.toFloat(),
                    onValueChange = {
                        // Step by 0.5: round to nearest 0.5
                        targetLevel = ((it * 2).roundToInt() / 2.0).coerceIn(minLevel, maxLevel)
                    },
                    valueRange = minLevel.toFloat()..maxLevel.toFloat()
                )
            }
            if (projection != null) {
                Row {
                    BigFigure(projection.first.toString(), Strings.ivProjectedCp(language), Modifier.weight(1f))
                    BigFigure(projection.second.toString(), Strings.ivProjectedHp(language), Modifier.weight(1f))
                }
            }
            HorizontalDivider()
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SmallFigure(formatNumber(cost.dust), Strings.ivDust(language), Modifier.weight(1f))
                SmallFigure(cost.candy.toString(), Strings.ivCandyLabel(language), Modifier.weight(1f))
                SmallFigure(cost.xlCandy.toString(), Strings.ivXlCandyLabel(language), Modifier.weight(1f))
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .toggleable(value = isShadow, role = Role.Checkbox, onValueChange = { isShadow = it })
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Strings.ivShadowCostTitle(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
                Checkbox(checked = isShadow, onCheckedChange = null)
            }
        }
    }
}

/** Objetivo de partida: el siguiente tope habitual (40, 50) o, si ya está arriba, su propio nivel. */
internal fun defaultTargetLevel(level: Double): Double = listOf(40.0, 50.0).firstOrNull { it > level } ?: level

/**
 * Formats level for display: integer levels show as "20", half-levels as "20.5".
 */
private fun formatLevel(level: Double): String {
    return if (level == level.toLong().toDouble()) {
        level.toLong().toString()
    } else {
        String.format("%.1f", level)
    }
}

/**
 * Builds a Pokémon GO–style name string: PokémonName + superíndice %.
 * Truncates the Pokémon name by 2 chars if the result exceeds 12 characters.
 *
 * Example: "Mewtwo" + 93% → "Mewtwo⁹³"
 *          "Fletchinder" + 93% → "Fletchind⁹³" (13→11, truncated)
 */
private fun buildGoName(pokemonName: String, perfection: Int): String {
    val superScript = IvFormat.superscript(perfection)
    val maxLen = 12
    var name = pokemonName
    while (name.length + superScript.length > maxLen && name.length > 1) name = name.dropLast(1)
    return name + superScript
}

/**
 * Formats an integer with locale-aware grouping (e.g. 58000 → "58,000" / "58.000").
 */
private fun formatNumber(value: Int): String {
    return String.format("%,d", value)
}
