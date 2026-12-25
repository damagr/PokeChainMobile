package com.pokechain.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.pokechain.R
import com.pokechain.data.models.AppLanguage
import com.pokechain.data.models.Strings
import com.pokechain.ui.components.LanguageSelector
import com.pokechain.ui.components.StatusBarIconsFor
import com.pokechain.ui.theme.poke

@Composable
fun rememberVersionName(): String {
    val context = LocalContext.current
    return remember {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "?"
        } catch (_: Exception) {
            "?"
        }
    }
}

// Decorativos: Mega Mewtwo Y, Mega Rayquaza y Mega Mewtwo X; Mewtwo para la calculadora
private val rankingSprites = listOf(10044, 10079, 10043)
private val ivSprites = listOf(150)

@Composable
fun HomeScreen(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onChainClick: () -> Unit,
    onTypesClick: () -> Unit,
    onTypeRankingClick: () -> Unit,
    onMaxRankingClick: () -> Unit,
    onIvCalcClick: () -> Unit,
    onShowcaseClick: () -> Unit
) {
    var showSettings by remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            HomeHeader(language, onSettingsClick = { showSettings = true }, onTypesClick, onChainClick)
            Column(
                Modifier
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                    .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                HomeGroup(Strings.rankings(language)) {
                    HomeRow(
                        Strings.typeRankingSection(language),
                        Strings.typeRankingSubtitle(language),
                        rankingSprites,
                        onTypeRankingClick
                    )
                    HorizontalDivider()
                    HomeRow(Strings.maxRankingSection(language), Strings.maxRankingSubtitle(language), onClick = onMaxRankingClick)
                }
                HomeGroup(Strings.calculators(language)) {
                    HomeRow(Strings.ivPerfection(language), Strings.ivCheckStats(language), ivSprites, onIvCalcClick)
                    HorizontalDivider()
                    HomeRow(Strings.showcaseSection(language), Strings.showcaseSubtitle(language), onClick = onShowcaseClick)
                }
            }
        }
    }

    if (showSettings) {
        SettingsSheet(language, onLanguageChange, onDismiss = { showSettings = false })
    }
}

@Composable
private fun HomeHeader(
    language: AppLanguage,
    onSettingsClick: () -> Unit,
    onSearchClick: () -> Unit,
    onChainClick: () -> Unit
) {
    val poke = MaterialTheme.poke
    StatusBarIconsFor(poke.onHero)
    Column(
        Modifier
            .fillMaxWidth()
            .background(poke.hero)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "PokeChain",
                style = MaterialTheme.typography.headlineLarge,
                color = poke.onHero,
                modifier = Modifier.weight(1f).semantics { heading() }
            )
            IconButton(onClick = onSettingsClick) {
                Icon(Icons.Default.Tune, contentDescription = Strings.settings(language), tint = poke.onHero)
            }
        }
        Surface(onClick = onSearchClick, shape = CircleShape, color = poke.field, contentColor = poke.onField) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 54.dp).padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Default.Search, contentDescription = null)
                Text(Strings.searchAPokemon(language), style = MaterialTheme.typography.bodyLarge)
            }
        }
        Surface(
            onClick = onChainClick,
            shape = MaterialTheme.shapes.large,
            color = poke.accent,
            contentColor = poke.onAccent
        ) {
            Box(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                Image(
                    painter = painterResource(id = R.mipmap.ic_launcher),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.align(Alignment.BottomEnd).offset(x = 8.dp, y = 12.dp).size(164.dp)
                )
                Column(
                    Modifier.fillMaxWidth(0.56f).heightIn(min = 178.dp).padding(start = 20.dp, top = 18.dp, bottom = 18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(Strings.homeChain(language), style = MaterialTheme.typography.headlineLarge)
                    Text(
                        text = Strings.homeChainSubtitle(language),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeGroup(title: String, rows: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics { heading() }
        )
        rows()
    }
}

@Composable
private fun HomeRow(title: String, subtitle: String, sprites: List<Int> = emptyList(), onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = 74.dp).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        sprites.forEach { id ->
            AsyncImage(
                model = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/home/$id.png",
                contentDescription = null,
                modifier = Modifier.size(if (sprites.size == 1) 54.dp else 44.dp)
            )
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsSheet(language: AppLanguage, onLanguageChange: (AppLanguage) -> Unit, onDismiss: () -> Unit) {
    val versionName = rememberVersionName()
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(Strings.settings(language), style = MaterialTheme.typography.headlineMedium)
            Text(
                text = Strings.languageLabel(language),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(top = 8.dp)
            )
            LanguageSelector(selected = language, onSelect = onLanguageChange)
            Text(
                text = Strings.versionLabel(language, versionName),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
