package com.pokechain.ui.showcase

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ScreenshotMonitor
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.pokechain.data.dialgadex.NameTranslator
import com.pokechain.data.dialgadex.PokemonTypeEntry
import com.pokechain.data.dialgadex.PokemonTypeProvider
import com.pokechain.data.models.AppLanguage
import com.pokechain.data.models.Strings
import com.pokechain.data.scanner.ScannerMode
import com.pokechain.data.scanner.ScannerState
import com.pokechain.data.scanner.ScreenScannerService
import com.pokechain.data.showcase.ShowcaseCalculator
import com.pokechain.data.showcase.ShowcaseDataProvider
import com.pokechain.data.showcase.ShowcaseResult
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowcaseScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val translator = remember { NameTranslator(context) }
    val typeProvider = remember { PokemonTypeProvider() }
    val showcaseProvider = remember { ShowcaseDataProvider(context) }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val heightFocus = remember { FocusRequester() }
    val weightFocus = remember { FocusRequester() }
    val atkFocus = remember { FocusRequester() }
    val defFocus = remember { FocusRequester() }
    val hpFocus = remember { FocusRequester() }

    // ── Pokémon search state ──────────────────────────────────────
    var searchText by remember { mutableStateOf(TextFieldValue("")) }
    var showDropdown by remember { mutableStateOf(false) }
    var selectedEntry by remember { mutableStateOf<PokemonTypeEntry?>(null) }
    var selectedFormKey by remember { mutableStateOf("") }
    var formMenuExpanded by remember { mutableStateOf(false) }
    var isLoadingTypes by remember { mutableStateOf(true) }
    var typeLoadError by remember { mutableStateOf<String?>(null) }

    // ── Input state ───────────────────────────────────────────────
    var heightText by remember { mutableStateOf("") }
    var weightText by remember { mutableStateOf("") }
    var atkIvText by remember { mutableStateOf("") }
    var defIvText by remember { mutableStateOf("") }
    var hpIvText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        try {
            typeProvider.ensureLoaded()
        } catch (e: Exception) {
            typeLoadError = when (language) {
                AppLanguage.EN -> "Failed to load Pokémon data: ${e.message}"
                AppLanguage.ES -> "Error al cargar datos Pokémon: ${e.message}"
            }
        } finally {
            isLoadingTypes = false
        }
    }

    val normalizedQuery = searchText.text.trim().trimStart('#')
    val suggestions = remember(normalizedQuery, typeProvider.isLoaded, language) {
        if (!typeProvider.isLoaded) emptyList()
        else typeProvider.searchAll(normalizedQuery, translator, language).take(30)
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
    LaunchedEffect(Unit) { ScannerState.mode = ScannerMode.SHOWCASE }

    val projectionManager = context.getSystemService(MediaProjectionManager::class.java)

    val overlaySettingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { /* vuelve de Ajustes: retry manual con el icono */ }

    val projectionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            ScannerState.language = language
            ScannerState.mode = ScannerMode.SHOWCASE
            ScannerState.reset()
            ScreenScannerService.start(context, result.resultCode, result.data!!)
        }
    }

    fun startScannerFlow() {
        if (!Settings.canDrawOverlays(context)) {
            overlaySettingsLauncher.launch(
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}")
                )
            )
        } else {
            projectionLauncher.launch(projectionManager.createScreenCaptureIntent())
        }
    }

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

    fun selectEntry(entry: PokemonTypeEntry) {
        val name = entry.displayName(language, translator)
        searchText = TextFieldValue(name, selection = TextRange(name.length))
        selectedEntry = entry
        val available = showcaseProvider.getForms(entry.dex)
        val suffix = entry.speciesId.substringAfter('_', "")
        selectedFormKey = if (suffix.isNotEmpty() && suffix in available) suffix
            else available.firstOrNull() ?: ""
        formMenuExpanded = false
        showDropdown = false
        resetInputs()
    }

    fun clearSelection() {
        searchText = TextFieldValue("")
        selectedEntry = null
        selectedFormKey = ""
        formMenuExpanded = false
        resetInputs()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = Strings.back(language)
                        )
                    }
                },
                title = { Text(Strings.showcaseCalculator(language)) },
                actions = {
                    // Escáner en vivo: lee la ficha + Valoración de Pokémon GO
                    IconButton(
                        onClick = { startScannerFlow() },
                        enabled = true
                    ) {
                        Icon(
                            imageVector = Icons.Default.ScreenshotMonitor,
                            contentDescription = Strings.ivScanStartShowcase(language)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── Pokémon selector ──────────────────────────────────
            ExposedDropdownMenuBox(
                expanded = showDropdown && suggestions.isNotEmpty() && selectedEntry == null,
                onExpandedChange = { showDropdown = it }
            ) {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { newValue ->
                        searchText = newValue
                        showDropdown = true
                        selectedEntry = null
                        selectedFormKey = ""
                        resetInputs()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryEditable),
                    placeholder = { Text(Strings.showcaseSelectPokemon(language)) },
                    singleLine = true,
                    trailingIcon = {
                        if (searchText.text.isNotEmpty()) {
                            IconButton(onClick = { clearSelection() }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    }
                )

                ExposedDropdownMenu(
                    expanded = showDropdown && suggestions.isNotEmpty() && selectedEntry == null,
                    onDismissRequest = { showDropdown = false }
                ) {
                    suggestions.forEach { entry ->
                        DropdownMenuItem(
                            text = {
                                val displayName = entry.displayName(language, translator)
                                Text(
                                    text = "$displayName  #${entry.dex}",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            onClick = { selectEntry(entry) }
                        )
                    }
                }
            }

            if (isLoadingTypes) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            typeLoadError?.let { err ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = err,
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // ── Species card: sprite, form, base/max size ─────────
            if (selectedEntry != null && sizeEntry != null) {
                val size = sizeEntry.size
                val displayName = selectedEntry!!.displayName(language, translator)
                val form = selectedFormKey
                val spriteUrl = typeProvider.resolveSpriteUrl(
                    selectedEntry!!.dex,
                    selectedEntry!!.name,
                    spriteFormName(form),
                    false
                )
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(context).data(spriteUrl).crossfade(true).build(),
                            contentDescription = displayName,
                            modifier = Modifier.size(64.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$displayName  #${selectedEntry!!.dex}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (forms.size > 1) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = Strings.showcaseForm(language),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Box {
                                        OutlinedButton(onClick = { formMenuExpanded = true }) {
                                            Text(
                                                Strings.showcaseFormName(language, form),
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                        DropdownMenu(
                                            expanded = formMenuExpanded,
                                            onDismissRequest = { formMenuExpanded = false }
                                        ) {
                                            forms.forEach { key ->
                                                DropdownMenuItem(
                                                    text = { Text(Strings.showcaseFormName(language, key)) },
                                                    onClick = {
                                                        selectedFormKey = key
                                                        formMenuExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${Strings.showcaseBase(language)} %.2f m · %.1f kg".format(
                                    size.baseHeight, size.baseWeight
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${Strings.showcaseMaxSize(language)} %.2f m · %.1f kg".format(
                                    size.maxHeight, size.maxWeight
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (size.isSizeLocked) {
                                Text(
                                    text = if (size.isSuperSize) Strings.showcaseAlwaysXxl(language)
                                           else Strings.showcaseSizeLocked(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Text(
                                    text = "${Strings.showcaseXxlFrom(language)} %.2f m".format(
                                        size.baseHeight * 1.5
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else if (selectedEntry != null && forms.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = Strings.showcaseNoData(language),
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // ── Height input ──────────────────────────────────────
            OutlinedTextField(
                value = heightText,
                onValueChange = { heightText = it.replace(',', '.') },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(heightFocus),
                label = { Text(Strings.showcaseHeight(language)) },
                placeholder = { Text("e.g. 2.10") },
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
                placeholder = { Text("e.g. 120.5") },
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
                        focusManager.clearFocus()
                    })
                )
            }

            // ── Result (live) ─────────────────────────────────────
            if (liveResult != null && sizeEntry != null) {
                ShowcaseResultCard(
                    result = liveResult,
                    speciesName = selectedEntry?.displayName(language, translator) ?: sizeEntry.name,
                    language = language
                )
            } else {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = Strings.showcasePrompt(language),
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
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

@Composable
private fun ShowcaseResultCard(
    result: ShowcaseResult,
    speciesName: String,
    language: AppLanguage
) {
    val tier = when {
        result.total >= 1100 -> Pair(
            Strings.showcaseTrophy(language),
            Color(0xFF34D399) // emerald-400
        )
        result.total >= 1000 -> Pair(
            Strings.showcaseExcellent(language),
            Color(0xFF34D399)
        )
        result.total >= 850 -> Pair(
            Strings.showcaseGood(language),
            MaterialTheme.colorScheme.primary
        )
        else -> Pair(
            Strings.showcaseBelow(language),
            MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            // ── Header: species name + total score ─────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = speciesName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = result.total.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = Strings.showcaseMax(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // ── Badges row ────────────────────────────────────────
            Row(
                modifier = Modifier.padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (result.isXXL) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = "XXL",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                if (result.isXXS) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = "XXS",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // ── Tier label ────────────────────────────────────────
            Text(
                text = tier.first,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = tier.second
            )

            Spacer(Modifier.height(8.dp))

            // ── Breakdown ─────────────────────────────────────────
            Text(
                text = Strings.showcaseBreakdown(language),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))

            BreakdownRow(
                label = when (language) { AppLanguage.EN -> "Height"; AppLanguage.ES -> "Altura" },
                value = result.heightPts.roundToInt().toString(),
                modifier = Modifier.fillMaxWidth()
            )
            BreakdownRow(
                label = when (language) { AppLanguage.EN -> "Weight"; AppLanguage.ES -> "Peso" },
                value = result.weightPts.roundToInt().toString(),
                modifier = Modifier.fillMaxWidth()
            )
            BreakdownRow(
                label = Strings.showcaseIvLabel(language),
                value = if (result.haveIvs) result.ivPts.roundToInt().toString() else "—",
                modifier = Modifier.fillMaxWidth()
            )
            BreakdownRow(
                label = Strings.showcaseXxlBonus(language),
                value = if (result.xxlPts > 0) result.xxlPts.toString() else "—",
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))

            Text(
                text = "${"%.2f".format(result.ratio)} ${Strings.showcaseRatio(language)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (result.capped) {
                Text(
                    text = Strings.showcaseCapped(language, result.maxH, result.maxW),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFFBBF24) // amber-400
                )
            }

            // ── Copy score (GO name) ────────────────────────────────
            val goName = "${result.total}/1178"
            val clipboardManager = LocalClipboardManager.current

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = goName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(goName))
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BreakdownRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium
        )
    }
}
