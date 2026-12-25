package com.pokechain.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pokechain.data.models.*

@Composable
fun ToggleRow(
    label: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = label, modifier = Modifier.weight(1f))
        Switch(checked = checked, enabled = enabled, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun LanguageSelector(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AppLanguage.entries.forEach { lang ->
            FilterChip(
                selected = selected == lang,
                onClick = { onSelect(lang) },
                label = {
                    Text(
                        when (lang) {
                            AppLanguage.EN -> "EN"
                            AppLanguage.ES -> "ES"
                        }
                    )
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeagueDropdown(
    selected: PvPLeague,
    language: AppLanguage,
    onSelect: (PvPLeague) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val standardLeagues = PvPLeague.entries.filter { it.cup == null }
    val cups = PvPLeague.entries.filter { it.cup != null }.sortedBy { Strings.leagueName(it, language) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = Strings.leagueName(selected, language),
            onValueChange = {},
            readOnly = true,
            label = { Text(when (language) { AppLanguage.EN -> "Leagues & Cups"; AppLanguage.ES -> "Ligas y copas" }) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = {
                    Text(
                        when (language) { AppLanguage.EN -> "Standard Leagues"; AppLanguage.ES -> "Ligas estándar" },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                onClick = {},
                enabled = false
            )
            standardLeagues.forEach { league ->
                DropdownMenuItem(
                    text = { Text(Strings.leagueName(league, language)) },
                    onClick = { onSelect(league); expanded = false },
                    leadingIcon = if (selected == league) {
                        { Icon(Icons.Default.Check, contentDescription = null) }
                    } else null
                )
            }
            HorizontalDivider()
            DropdownMenuItem(
                text = {
                    Text(
                        when (language) { AppLanguage.EN -> "Cups"; AppLanguage.ES -> "Copas" },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                onClick = {},
                enabled = false
            )
            cups.forEach { league ->
                DropdownMenuItem(
                    text = { Text(Strings.leagueName(league, language)) },
                    onClick = { onSelect(league); expanded = false },
                    leadingIcon = if (selected == league) {
                        { Icon(Icons.Default.Check, contentDescription = null) }
                    } else null
                )
            }
        }
    }
}

/** Filtros PvP siempre a la vista: un chip por filtro. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PvPFilterChips(
    filters: PvPFilterParams,
    language: AppLanguage,
    onApply: (PvPFilterParams) -> Unit
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ToggleChip(Strings.xlCandy(language), filters.xlCandy) {
            onApply(filters.copy(xlCandy = !filters.xlCandy))
        }
        ToggleChip(Strings.shadowOnly(language), filters.includeShadow) {
            onApply(filters.copy(includeShadow = !filters.includeShadow))
        }
        ToggleChip(Strings.eliteMove(language), filters.includeElite) {
            onApply(filters.copy(includeElite = !filters.includeElite))
        }
    }
}

/** Filtros PvE. Oscuro, oscuro casual y mega se excluyen entre sí. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PvEFilterChips(
    filters: PvEFilterParams,
    language: AppLanguage,
    onApply: (PvEFilterParams) -> Unit
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ToggleChip(Strings.legendary(language), filters.legendary) {
            onApply(filters.copy(legendary = !filters.legendary))
        }
        ToggleChip(Strings.megaPrimal(language), filters.mega) {
            val on = !filters.mega
            onApply(filters.copy(
                mega = on,
                includeShadow = filters.includeShadow && !on,
                casualShadow = filters.casualShadow && !on
            ))
        }
        ToggleChip(Strings.shadowOnly(language), filters.includeShadow) {
            val on = !filters.includeShadow
            onApply(filters.copy(
                includeShadow = on,
                mega = filters.mega && !on,
                casualShadow = filters.casualShadow && !on
            ))
        }
        ToggleChip(Strings.casualShadow(language), filters.casualShadow) {
            val on = !filters.casualShadow
            onApply(filters.copy(
                casualShadow = on,
                includeShadow = filters.includeShadow && !on,
                mega = filters.mega && !on
            ))
        }
        ToggleChip(Strings.unreleased(language), filters.unreleased) {
            onApply(filters.copy(unreleased = !filters.unreleased))
        }
    }
}

@Composable
private fun ToggleChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = if (selected) {
            { Icon(Icons.Default.Check, contentDescription = null, Modifier.size(FilterChipDefaults.IconSize)) }
        } else null
    )
}
