package com.example.a0219_servisin.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class DialogType { SUCCESS, ERROR, INFO }

private val SuccessGreen = Color(0xFF2E7D32)

/** Dialog hasil aksi: sukses / gagal / info. Satu tombol OK. */
@Composable
fun ResultDialog(
    type: DialogType,
    title: String,
    message: String,
    buttonText: String = "OK",
    onDismiss: () -> Unit
) {
    val icon = when (type) {
        DialogType.SUCCESS -> Icons.Filled.CheckCircle
        DialogType.ERROR -> Icons.Filled.Warning
        DialogType.INFO -> Icons.Filled.Info
    }
    val tint = when (type) {
        DialogType.SUCCESS -> SuccessGreen
        DialogType.ERROR -> MaterialTheme.colorScheme.error
        DialogType.INFO -> MaterialTheme.colorScheme.primary
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(icon, contentDescription = null, tint = tint) },
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { Button(onClick = onDismiss) { Text(buttonText) } }
    )
}

/** Dialog konfirmasi untuk aksi yang tidak bisa dibatalkan (logout, batalkan pesanan, hapus). */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String = "Ya",
    dismissText: String = "Batal",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { Button(onClick = onConfirm) { Text(confirmText) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(dismissText) } }
    )
}