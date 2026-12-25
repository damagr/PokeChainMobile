package com.pokechain.ui.clean

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pokechain.data.models.AppLanguage
import com.pokechain.data.models.Strings
import com.pokechain.ui.components.CopyBar
import com.pokechain.ui.components.SearchStringCard
import com.pokechain.ui.components.ToggleChip

private data class CleanAttribute(
    val labelEs: String,
    val labelEn: String,
    val searchEs: String,
    val searchEn: String,
)

private val cleanAttributes = listOf(
    CleanAttribute("4★", "4★", "4*", "4*"),
    CleanAttribute("3★", "3★", "3*", "3*"),
    CleanAttribute("Variocolor", "Shiny", "variocolor", "shiny"),
    CleanAttribute("Suerte", "Lucky", "suerte", "lucky"),
    CleanAttribute("Favoritos", "Favorite", "favoritos", "favorite"),
    CleanAttribute("Disfraz", "Costume", "disfraz", "costume"),
    CleanAttribute("Fondo Lugar", "Location background", "fondodelugar", "locationbackground"),
    CleanAttribute("Legendario", "Legendary", "legendario", "legendary"),
    CleanAttribute("Singular", "Mythical", "singular", "mythical"),
    CleanAttribute("Ultraente", "Ultra Beast", "ultraente", "ultrabeast"),
    CleanAttribute("Gigamax", "Gigantamax", "gigamax", "gigantamax"),
    CleanAttribute("XXL", "XXL", "xxl", "xxl"),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CleanScreen(language: AppLanguage = AppLanguage.ES) {
    var checked by rememberSaveable { mutableStateOf(List(cleanAttributes.size) { false }) }

    val searchString = remember(checked, language) {
        val terms = mutableListOf<String>()
        cleanAttributes.forEachIndexed { index, attr ->
            if (checked[index]) {
                terms.add(
                    when (language) {
                        AppLanguage.ES -> attr.searchEs
                        AppLanguage.EN -> attr.searchEn
                    }
                )
            }
        }
        // Siempre incluir !# (filtro etiqueta) como base
        if (terms.isNotEmpty()) terms.joinToString("&") { "!$it" } + "&!#" else "&!#"
    }

    Column(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SearchStringCard(Strings.cleanTitle(language), searchString, language)
            Text(
                text = Strings.cleanSubtitle(language),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                cleanAttributes.forEachIndexed { index, attr ->
                    ToggleChip(
                        label = when (language) {
                            AppLanguage.ES -> attr.labelEs
                            AppLanguage.EN -> attr.labelEn
                        },
                        selected = checked[index],
                        onClick = { checked = checked.mapIndexed { i, old -> if (i == index) !old else old } }
                    )
                }
            }
            val allChecked = checked.all { it }
            OutlinedButton(onClick = { checked = List(cleanAttributes.size) { !allChecked } }) {
                Text(if (allChecked) Strings.selectNone(language) else Strings.selectAll(language))
            }
        }
        CopyBar(searchString, language)
    }
}
