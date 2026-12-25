package com.pokechain.ui.showcase

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pokechain.data.dialgadex.NameTranslator
import com.pokechain.data.dialgadex.PokemonTypeEntry
import com.pokechain.data.dialgadex.PokemonTypeProvider
import com.pokechain.data.models.AppLanguage
import com.pokechain.data.models.Strings
import com.pokechain.data.scanner.ScannerMode
import com.pokechain.ui.components.*
import com.pokechain.ui.scanner.rememberScannerLauncher
import com.pokechain.ui.theme.headerColors
import com.pokechain.ui.theme.poke
import com.pokechain.data.showcase.ShowcaseCalculator
import com.pokechain.data.showcase.ShowcaseDataProvider
import com.pokechain.data.showcase.ShowcaseResult
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShowcaseScreen(
    language: AppLanguage,
    typeProvider: PokemonTypeProvider,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val translator = remember { NameTranslator(context) }
    val showcaseProvider = remember { ShowcaseDataProvider(context) }
    val keyboard = LocalSoftwareKeyboardController.current
    val heightFocus = remember { FocusRequester() }
    val weightFocus = remember { FocusRequester() }
    val atkFocus = remember { FocusRequester() }
    val defFocus = remember { FocusRequester() }
    val hpFocus = remember { FocusRequester() }

    // ── Pokémon search state ──────────────────────────────────────
    var query by rememberSaveable { mutableStateOf("") }
    var selectedEntry by rememberSaveable { mutableStateOf<PokemonTypeEntry?>(null) }
    var selectedFormKey by rememberSaveable { mutableStateOf("") }
    var isLoadingTypes by remember { mutableStateOf(true) }
    var typeLoadFailed by remember { mutableStateOf(false) }
    var loadAttempt by remember { mutableStateOf(0) }

    // ── Input state ───────────────────────────────────────────────
    var heightText by rememberSaveable { mutableStateOf("") }
    var weightText by rememberSaveable { mutableStateOf("") }
    var atkIvText by rememberSaveable { mutableStateOf("") }
    var defIvText by rememberSaveable { mutableStateOf("") }
    var hpIvText by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(loadAttempt) {
        isLoadingTypes = true
        typeProvider.ensureLoaded() // no lanza: si falla, isLoaded sigue en false
        typeLoadFailed = !typeProvider.isLoaded
        isLoadingTypes = false
    }

    val forms = selectedEntry?.let { showcaseProvider.getForms(it.dex) }.orEmpty()
    val sizeEntry = selectedEntry?.let { showcaseProvider.getSize(it.dex, selectedFormKey) }

    fun resetInputs() {
        heightText = ""
        weightText = ""
        atkIvText = ""
        defIvText = ""
        hpIvText = ""
    }

    // ── Escáner en vivo (lectura de pantalla de Pokémon GO) ───────
    val startScanner = rememberScannerLauncher(ScannerMode.SHOWCASE, language)

    // ── Live calculation — same rules as pokexperience.com/showcase ──
    val height = heightText.replace(',', '.').toDoubleOrNull()
    val weight = weightText.replace(',', '.').toDoubleOrNull()
    val atkIv = atkIvText.toIntOrNull()
    val defIv = defIvText.toIntOrNull()
    val hpIv = hpIvText.toIntOrNull()
    val haveAllIvs = atkIv != null && defIv != null && hpIv != null
    val liveResult: ShowcaseResult? = if (
        sizeEntry != null && height != null && weight != null && height > 0 && weight > 0
    ) {
        ShowcaseCalculator.calculate(
            size = sizeEntry.size,
            inputHeight = height,
            inputWeight = weight,
            atkIv = if (haveAllIvs) atkIv else null,
            defIv = if (haveAllIvs) defIv else null,
            hpIv = if (haveAllIvs) hpIv else null
        )
    } else null

    fun selectEntry(entry: PokemonTypeEntry?) {
        query = ""
        selectedEntry = entry
        val available = entry?.let { showcaseProvider.getForms(it.dex) }.orEmpty()
        val suffix = entry?.speciesId?.substringAfter('_', "").orEmpty()
        selectedFormKey = if (suffix.isNotEmpty() && suffix in available) suffix
            else available.firstOrNull() ?: ""
        resetInputs()
    }

    val entry = selectedEntry
    val poke = MaterialTheme.poke
    val (container, content) = entry?.types?.firstOrNull()?.headerColors(poke.dark) ?: (poke.hero to poke.onHero)

    Scaffold(
        contentWindowInsets = screenInsets,
        topBar = {
            ScreenHeader(
                title = Strings.showcaseSection(language),
                language = language,
                onBack = onBack,
                container = container,
                content = content,
                actions = {
                    // Escáner en vivo: lee la ficha + Valoración de Pokémon GO
                    ScanButton(language, onClick = startScanner)
                    if (entry != null) ChangePokemonButton(language) { selectEntry(null) }
                }
            ) {
                if (entry == null) {
                    HeaderSearchField(query, { query = it }, language)
                } else {
                    val name = entry.displayName(language, translator)
                    PokemonHero(
                        overline = if (liveResult != null) name else "#${entry.dex}",
                        title = liveResult?.total?.toString() ?: name,
                        caption = liveResult?.let { tierLabel(it, language) }
                            ?: entry.types.joinToString(" / ") { it.displayName(language) },
                        spriteUrl = typeProvider.resolveSpriteUrl(entry.dex, entry.name, spriteFormName(selectedFormKey), false),
                        big = liveResult != null
                    )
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
            if (forms.size > 1) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    forms.forEach { key ->
                        ToggleChip(Strings.showcaseFormName(language, key), key == selectedFormKey) { selectedFormKey = key }
                    }
                }
            }
            if (sizeEntry != null) {
                val size = sizeEntry.size
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SmallFigure(
                        "%.2f m, %.1f kg".format(size.baseHeight, size.baseWeight),
                        Strings.showcaseBase(language),
                        Modifier.weight(1f)
                    )
                    SmallFigure(
                        "%.2f m, %.1f kg".format(size.maxHeight, size.maxWeight),
                        Strings.showcaseMaxSize(language),
                        Modifier.weight(1f)
                    )
                }
                Text(
                    text = when {
                        size.isSizeLocked && size.isSuperSize -> Strings.showcaseAlwaysXxl(language)
                        size.isSizeLocked -> Strings.showcaseSizeLocked(language)
                        else -> "${Strings.showcaseXxlFrom(language)} %.2f m".format(size.baseHeight * 1.5)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else if (forms.isEmpty()) {
                ErrorMessage(Strings.showcaseNoData(language))
            }

            // ── Height input ──────────────────────────────────────
            OutlinedTextField(
                value = heightText,
                onValueChange = { heightText = it.replace(',', '.') },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(heightFocus),
                label = { Text(Strings.showcaseHeight(language)) },
                placeholder = { Text(Strings.example(language, "2.10")) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(onNext = { weightFocus.requestFocus() })
            )

            // ── Weight input ──────────────────────────────────────
            OutlinedTextField(
                value = weightText,
                onValueChange = { weightText = it.replace(',', '.') },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(weightFocus),
                label = { Text(Strings.showcaseWeight(language)) },
                placeholder = { Text(Strings.example(language, "120.5")) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(onNext = { atkFocus.requestFocus() })
            )

            // ── IV inputs (optional) ──────────────────────────────
            Text(
                text = Strings.showcaseIvsOptional(language),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = atkIvText,
                    onValueChange = { newValue ->
                        if (newValue.isEmpty() || (newValue.all { it.isDigit() } && newValue.toIntOrNull() in 0..15)) {
                            atkIvText = newValue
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
                    keyboardActions = KeyboardActions(onNext = { hpFocus.requestFocus() })
                )
                OutlinedTextField(
                    value = hpIvText,
                    onValueChange = { newValue ->
                        if (newValue.isEmpty() || (newValue.all { it.isDigit() } && newValue.toIntOrNull() in 0..15)) {
                            hpIvText = newValue
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(hpFocus),
                    label = { Text(Strings.ivHpLabel(language)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = {
                        keyboard?.hide()
                    })
                )
            }

            // ── Result (live) ─────────────────────────────────────
            if (liveResult != null) {
                ShowcaseBreakdown(liveResult, language)
                val score = "${liveResult.total}/1178"
                CopyButton(Strings.copyValue(language, score), score, language)
            } else {
                Text(
                    text = Strings.showcasePrompt(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun spriteFormName(formKey: String): String = when (formKey) {
    "", "small", "average", "large", "super" -> "Normal"
    "alolan" -> "Alolan"
    "galarian" -> "Galarian"
    "hisuian" -> "Hisuian"
    "paldean" -> "Paldean"
    "mega" -> "Mega"
    "mega-x", "mega_x" -> "Mega X"
    "mega-y", "mega_y" -> "Mega Y"
    else -> formKey.split('-', '_').joinToString(" ") { part ->
        part.replaceFirstChar { c -> c.uppercaseChar().toString() }
    }
}

private fun tierLabel(result: ShowcaseResult, language: AppLanguage): String = when {
    result.total >= 1100 -> Strings.showcaseTrophy(language)
    result.total >= 1000 -> Strings.showcaseExcellent(language)
    result.total >= 850 -> Strings.showcaseGood(language)
    else -> Strings.showcaseBelow(language)
}

/** De dónde salen los puntos. */
@Composable
private fun ShowcaseBreakdown(result: ShowcaseResult, language: AppLanguage) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "${Strings.showcaseBreakdown(language)} (${result.total} ${Strings.showcaseMax(language)})",
                style = MaterialTheme.typography.titleLarge
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SmallFigure(
                    result.heightPts.roundToInt().toString(),
                    when (language) { AppLanguage.EN -> "Height"; AppLanguage.ES -> "Altura" },
                    Modifier.weight(1f)
                )
                SmallFigure(
                    result.weightPts.roundToInt().toString(),
                    when (language) { AppLanguage.EN -> "Weight"; AppLanguage.ES -> "Peso" },
                    Modifier.weight(1f)
                )
                SmallFigure(
                    if (result.haveIvs) result.ivPts.roundToInt().toString() else "–",
                    Strings.showcaseIvLabel(language),
                    Modifier.weight(1f)
                )
                SmallFigure(
                    if (result.xxlPts > 0) result.xxlPts.toString() else "–",
                    Strings.showcaseXxlBonus(language),
                    Modifier.weight(1f)
                )
            }
            Text(
                text = "%.2f ".format(result.ratio) + Strings.showcaseRatio(language) + when {
                    result.isXXL -> ", XXL"
                    result.isXXS -> ", XXS"
                    else -> ""
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (result.capped) {
                Text(
                    text = Strings.showcaseCapped(language, result.maxH, result.maxW),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
