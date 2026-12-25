package com.pokechain.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pokechain.data.models.AppLanguage
import com.pokechain.data.models.Strings
import com.pokechain.ui.theme.poke
import kotlinx.coroutines.delay

/** Botón principal: uno por pantalla. */
@Composable
fun PrimaryButton(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.poke.action,
            contentColor = MaterialTheme.poke.onAction
        ),
        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = MaterialTheme.typography.labelLarge.fontWeight),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Copia [text] y lo confirma en el propio botón durante un par de segundos. */
@Composable
fun CopyButton(label: String, text: String, language: AppLanguage) {
    val clipboard = LocalClipboardManager.current
    var copied by remember(text) { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(2000)
            copied = false
        }
    }

    PrimaryButton(
        label = if (copied) Strings.copied(language) else label,
        icon = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
        onClick = {
            clipboard.setText(AnnotatedString(text))
            copied = true
        }
    )
}

/** Barra fija al pie con el botón de copiar la cadena. */
@Composable
fun CopyBar(searchString: String, language: AppLanguage) {
    Column(Modifier.background(MaterialTheme.colorScheme.background)) {
        HorizontalDivider()
        Box(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            CopyButton(Strings.copyChain(language), searchString, language)
        }
    }
}
