package com.example.a0219_servisin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class DialogType { SUCCESS, ERROR, INFO }

private val SuccessGreen = Color(0xFF2E7D32)

@Composable
private fun StatusBadge(color: Color, symbol: String) {
    Box(
        modifier = Modifier.size(48.dp).background(color, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(symbol, color = Color.White, style = MaterialTheme.typography.headlineSmall)
    }
}

/** Dialog hasil aksi: sukses / gagal / info. Satu tombol. */
@Composable
fun ResultDialog(
    type: DialogType,
    title: String,
    message: String,
    buttonText: String = "OK",
    onDismiss: () -> Unit
) {
    val color = when (type) {
        DialogType.SUCCESS -> SuccessGreen
        DialogType.ERROR -> MaterialTheme.colorScheme.error
        DialogType.INFO -> MaterialTheme.colorScheme.primary
    }
    val symbol = when (type) {
        DialogType.SUCCESS -> "✓"
        DialogType.ERROR -> "!"
        DialogType.INFO -> "i"
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { StatusBadge(color, symbol) },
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
        icon = { StatusBadge(MaterialTheme.colorScheme.primary, "?") },
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { Button(onClick = onConfirm) { Text(confirmText) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(dismissText) } }
    )
}