package com.pokechain.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.pokechain.data.models.AppLanguage
import com.pokechain.data.models.PokemonType
import com.pokechain.data.models.Strings

@Composable
fun TypeBadge(type: PokemonType, language: AppLanguage, small: Boolean = false) {
    Surface(color = type.color, contentColor = type.onColor, shape = CircleShape) {
        Text(
            text = type.displayName(language),
            style = if (small) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge,
            maxLines = 1,
            modifier = if (small) Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
            else Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        )
    }
}

/** Tira de tipos deslizable. Con [withGlobal], null significa «todos». */
@Composable
fun TypePicker(
    selected: PokemonType?,
    language: AppLanguage,
    withGlobal: Boolean,
    onSelect: (PokemonType?) -> Unit
) {
    val options: List<PokemonType?> = (if (withGlobal) listOf(null) else emptyList()) + PokemonType.entries
    // Al volver o girar, que el tipo elegido siga a la vista
    val state = rememberLazyListState((options.indexOf(selected) - 1).coerceAtLeast(0))
    LazyRow(
        state = state,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().selectableGroup()
    ) {
        items(options) { type ->
            val isSelected = type == selected && (type != null || withGlobal)
            Surface(
                color = type?.color ?: MaterialTheme.colorScheme.surfaceContainer,
                contentColor = type?.onColor ?: MaterialTheme.colorScheme.onSurface,
                border = if (isSelected) BorderStroke(3.dp, MaterialTheme.colorScheme.onSurface) else null,
                shape = CircleShape,
                modifier = Modifier
                    .clip(CircleShape)
                    .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onSelect(type) })
            ) {
                Row(
                    Modifier.heightIn(min = 44.dp).padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isSelected) {
                        Icon(Icons.Default.Check, contentDescription = null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = type?.displayName(language) ?: Strings.typeRankingGlobal(language),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

/** Interruptor en forma de píldora para las cabeceras. */
@Composable
fun HeaderToggle(label: String, checked: Boolean, container: Color, onCheckedChange: (Boolean) -> Unit) {
    val content = LocalContentColor.current
    FilterChip(
        selected = checked,
        onClick = { onCheckedChange(!checked) },
        label = { Text(label) },
        shape = CircleShape,
        leadingIcon = if (checked) {
            { Icon(Icons.Default.Check, contentDescription = null, Modifier.size(18.dp)) }
        } else null,
        border = BorderStroke(2.dp, content),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Color.Transparent,
            labelColor = content,
            selectedContainerColor = content,
            selectedLabelColor = container,
            selectedLeadingIconColor = container
        )
    )
}
