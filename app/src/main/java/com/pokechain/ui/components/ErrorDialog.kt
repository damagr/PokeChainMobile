package com.pokechain.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.pokechain.data.models.AppLanguage
import com.pokechain.data.models.Strings

/**
 * Error con mensaje legible y reintento. [details] (texto técnico) no se muestra:
 * solo se ofrece copiarlo para poder reportarlo.
 */
@Composable
fun ErrorDialog(
    title: String,
    message: String,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    details: String? = null
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                Text(message)
                if (details != null) {
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = {
                        clipboard.setText(AnnotatedString(details))
                        copied = true
                    }) {
                        Text(if (copied) Strings.copied(language) else Strings.copyError(language))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onDismiss(); onRetry() }) { Text(Strings.retry(language)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(Strings.close(language)) }
        }
    )
}

/** Aviso en línea de carga fallida, con botón para reintentar. */
@Composable
fun LoadErrorCard(message: String, language: AppLanguage, onRetry: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium
            )
            TextButton(onClick = onRetry) { Text(Strings.retry(language)) }
        }
    }
}
