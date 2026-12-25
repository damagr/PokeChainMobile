package com.pokechain.ui.scanner

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.pokechain.data.models.AppLanguage
import com.pokechain.data.models.Strings
import com.pokechain.data.scanner.ScannerMode
import com.pokechain.data.scanner.ScannerState
import com.pokechain.data.scanner.ScreenScannerService

/**
 * Arranque del escáner en vivo. Si falta el permiso de superposición, explica para
 * qué sirve antes de abrir Ajustes. Devuelve la acción para el botón de escanear.
 */
@Composable
fun rememberScannerLauncher(mode: ScannerMode, language: AppLanguage): () -> Unit {
    val context = LocalContext.current
    val projectionManager = context.getSystemService(MediaProjectionManager::class.java)
    var showExplanation by remember { mutableStateOf(false) }

    LaunchedEffect(mode) { ScannerState.mode = mode }

    val overlaySettingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { /* el usuario vuelve de Ajustes: reintento manual con el icono */ }

    val projectionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode == Activity.RESULT_OK && data != null) {
            ScannerState.language = language
            ScannerState.mode = mode
            ScannerState.reset()
            ScreenScannerService.start(context, result.resultCode, data)
        }
    }

    if (showExplanation) {
        AlertDialog(
            onDismissRequest = { showExplanation = false },
            title = { Text(Strings.scannerTitle(language)) },
            text = { Text(Strings.scannerExplanation(language)) },
            confirmButton = {
                TextButton(onClick = {
                    showExplanation = false
                    overlaySettingsLauncher.launch(
                        Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        )
                    )
                }) { Text(Strings.continueLabel(language)) }
            },
            dismissButton = {
                TextButton(onClick = { showExplanation = false }) { Text(Strings.cancel(language)) }
            }
        )
    }

    return {
        if (Settings.canDrawOverlays(context)) {
            projectionLauncher.launch(projectionManager.createScreenCaptureIntent())
        } else {
            showExplanation = true
        }
    }
}
