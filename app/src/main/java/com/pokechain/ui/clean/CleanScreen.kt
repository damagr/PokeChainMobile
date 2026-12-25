package com.pokechain.ui.clean

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pokechain.data.models.AppLanguage
import com.pokechain.data.models.Strings
import com.pokechain.ui.components.SearchStringCard
import com.pokechain.ui.components.ToggleRow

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

@Composable
fun CleanScreen(language: AppLanguage = AppLanguage.ES) {
    var checked by rememberSaveable { mutableStateOf(List(cleanAttributes.size) { false }) }
    var showResult by rememberSaveable { mutableStateOf(false) }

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

    fun generate() {
        showResult = true
    }

    val allChecked = checked.all { it }

    fun selectAllLabel() = when (language) {
        AppLanguage.ES -> if (allChecked) "Deseleccionar todo" else "Seleccionar todo"
        AppLanguage.EN -> if (allChecked) "Deselect all" else "Select all"
    }
    fun editLabel() = when (language) { AppLanguage.ES -> "Editar"; AppLanguage.EN -> "Edit" }
    fun resetLabel() = when (language) { AppLanguage.ES -> "Reiniciar"; AppLanguage.EN -> "Reset" }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        if (!showResult) {
            val leftAttrs = cleanAttributes.take(6)
            val rightAttrs = cleanAttributes.drop(6)

            OutlinedButton(
                onClick = {
                    val newValue = !allChecked
                    checked = List(cleanAttributes.size) { newValue }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(selectAllLabel())
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf(leftAttrs to 0, rightAttrs to 6).forEach { (attrs, offset) ->
                    Column(modifier = Modifier.weight(1f)) {
                        attrs.forEachIndexed { i, attr ->
                            val globalIndex = offset + i
                            ToggleRow(
                                label = when (language) {
                                    AppLanguage.ES -> attr.labelEs
                                    AppLanguage.EN -> attr.labelEn
                                },
                                checked = checked[globalIndex],
                                onCheckedChange = { on ->
                                    checked = checked.mapIndexed { idx, old -> if (idx == globalIndex) on else old }
                                }
                            )
                            if (i < attrs.size - 1) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = { generate() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(Strings.generate(language))
            }
        }

        if (showResult && searchString.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            SearchStringCard(searchString = searchString, language = language)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { showResult = false },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(editLabel())
                }
                OutlinedButton(
                    onClick = {
                        checked = List(cleanAttributes.size) { false }
                        showResult = false
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(resetLabel())
                }
            }
        }
    }
}
