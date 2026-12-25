package com.pokechain.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.pokechain.R
import com.pokechain.data.dialgadex.PokemonTypeProvider
import com.pokechain.data.dialgadex.PvEScrapingEngine
import com.pokechain.ui.components.screenInsets
import com.pokechain.ui.components.HeaderTabs
import com.pokechain.ui.components.ScreenHeader
import com.pokechain.ui.pve.PvEScreen
import com.pokechain.ui.pvp.PvPScreen
import com.pokechain.ui.clean.CleanScreen
import com.pokechain.data.models.AppLanguage
import com.pokechain.data.models.Strings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ChainScreen(
    language: AppLanguage,
    engine: PvEScrapingEngine,
    typeProvider: PokemonTypeProvider,
    onBack: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableStateOf(0) }
    val tabs = listOf("PvP", "PvE", Strings.cleanTab(language))

    var advancedMode by rememberSaveable { mutableStateOf(false) }
    var tapCount by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()
    // Cada pestaña conserva su formulario y su resultado al cambiar a otra
    val tabStateHolder = rememberSaveableStateHolder()
    val snackbarHostState = remember { SnackbarHostState() }

    // Los sprites de los resultados necesitan el GameMaster para las formas
    LaunchedEffect(Unit) { typeProvider.ensureLoaded() }

    LaunchedEffect(tapCount) {
        if (tapCount > 0) {
            delay(1500)
            tapCount = 0
        }
    }

    Scaffold(
        contentWindowInsets = screenInsets,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ScreenHeader(
                title = if (advancedMode) {
                    "${Strings.advancedChainPrefix(language)} ${Strings.advancedChainSuffix(language)}"
                } else Strings.chainSection(language),
                language = language,
                onBack = onBack,
                actions = {
                    Image(
                        painter = painterResource(id = R.mipmap.ic_launcher),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(36.dp)
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                tapCount++
                                if (tapCount >= 5) {
                                    tapCount = 0
                                    advancedMode = !advancedMode
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (advancedMode) Strings.advancedModeOn(language)
                                            else Strings.advancedModeOff(language)
                                        )
                                    }
                                }
                            }
                    )
                },
                below = { HeaderTabs(tabs, selectedTab, onSelect = { selectedTab = it }) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding()
        ) {
            tabStateHolder.SaveableStateProvider(selectedTab) {
                when (selectedTab) {
                    0 -> PvPScreen(typeProvider = typeProvider, language = language, advancedMode = advancedMode)
                    1 -> PvEScreen(engine = engine, typeProvider = typeProvider, language = language, advancedMode = advancedMode)
                    2 -> CleanScreen(language = language)
                }
            }
        }
    }
}
