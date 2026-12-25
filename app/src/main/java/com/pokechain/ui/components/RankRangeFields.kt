package com.pokechain.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pokechain.data.models.AppLanguage
import com.pokechain.data.models.Strings

const val DEFAULT_RANK_COUNT = "50"
private const val MAX_RANK = 300
private val quickCounts = listOf("25", "50", "100")

/** Rango de puestos pedido, o null si lo escrito no es válido. Fuera del modo avanzado empieza en 1. */
fun parseRankRange(advanced: Boolean, from: String, to: String): IntRange? {
    val last = to.toIntOrNull() ?: return null
    if (last !in 1..MAX_RANK) return null
    if (!advanced) return 1..last
    val first = from.toIntOrNull() ?: return null
    return if (first in 1 until last) first..last else null
}

/** Cantidad de resultados (con accesos rápidos) o, en modo avanzado, rango desde/hasta. */
@Composable
fun RankRangeFields(
    advanced: Boolean,
    from: String,
    to: String,
    language: AppLanguage,
    onFromChange: (String) -> Unit,
    onToChange: (String) -> Unit,
    onDone: () -> Unit
) {
    val valid = parseRankRange(advanced, from, to) != null

    @Composable
    fun NumberField(value: String, label: String, last: Boolean, onChange: (String) -> Unit, modifier: Modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = { text -> onChange(text.filter { it in '0'..'9' }.take(3)) },
            label = { Text(label) },
            isError = !valid,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = if (last) ImeAction.Done else ImeAction.Next
            ),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            modifier = modifier
        )
    }

    Column {
        if (advanced) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(from, Strings.fromRank(language), false, onFromChange, Modifier.weight(1f))
                NumberField(to, Strings.toRank(language), true, onToChange, Modifier.weight(1f))
            }
        } else {
            NumberField(to, Strings.topCount(language), true, onToChange, Modifier.fillMaxWidth())
        }
        Text(
            text = when {
                valid -> Strings.maxCount(language)
                advanced -> Strings.enterPositiveRange(language)
                else -> Strings.enterPositiveCount(language)
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (valid) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(start = 16.dp, top = 4.dp)
        )
        if (!advanced) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                quickCounts.forEach { count ->
                    FilterChip(
                        selected = to == count,
                        onClick = { onToChange(count) },
                        label = { Text(count) }
                    )
                }
            }
        }
    }
}

/** Barra de progreso con la etapa actual y el porcentaje. */
@Composable
fun GenerationProgress(progress: Float, message: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(4.dp))
        Row {
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
