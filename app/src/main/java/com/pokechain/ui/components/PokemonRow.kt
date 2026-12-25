package com.pokechain.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.pokechain.ui.theme.poke

/** Fila de ranking: puesto, sprite, nombre, puntuación y barra proporcional ([fraction], 0..1). */
@Composable
fun PokemonRow(
    rank: Int,
    name: String,
    score: String,
    fraction: Float,
    subtitle: String,
    spriteUrl: String,
    tags: List<String> = emptyList(),
    barColor: Color = MaterialTheme.poke.bar,
    onClick: (() -> Unit)? = null
) {
    Column(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 78.dp).padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = rank.toString(),
                style = MaterialTheme.typography.headlineSmall,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.widthIn(min = 36.dp).padding(end = 6.dp)
            )
            AsyncImage(model = spriteUrl, contentDescription = null, modifier = Modifier.size(52.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = score,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (tags.isNotEmpty()) {
                    Text(
                        text = tags.joinToString("  "),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).fillMaxHeight().background(barColor, CircleShape))
                }
            }
        }
        HorizontalDivider()
    }
}
