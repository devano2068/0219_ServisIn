package com.example.a0219_servisin.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a0219_servisin.ui.theme.ErrorRed
import com.example.a0219_servisin.ui.theme.SuccessGreen
import kotlinx.coroutines.delay

data class ToastData(val type: DialogType, val title: String, val message: String)

/** Notifikasi melayang gaya chat. Hilang otomatis, bisa ditekan untuk menutup. */
@Composable
fun ToastHost(
    toast: ToastData?,
    durationMs: Long = 2500,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var last by remember { mutableStateOf<ToastData?>(null) }
    if (toast != null) last = toast

    LaunchedEffect(toast) {
        if (toast != null) {
            delay(durationMs)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = toast != null,
        modifier = modifier,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
    ) {
        last?.let { ToastCard(it, onDismiss) }
    }
}

@Composable
private fun ToastCard(data: ToastData, onClick: () -> Unit) {
    val color = when (data.type) {
        DialogType.SUCCESS -> SuccessGreen
        DialogType.ERROR -> ErrorRed
        DialogType.INFO -> MaterialTheme.colorScheme.primary
    }
    val symbol = when (data.type) {
        DialogType.SUCCESS -> "✓"
        DialogType.ERROR -> "!"
        DialogType.INFO -> "i"
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(38.dp).background(color, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(symbol, color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    data.title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF111827)
                )
                Text(
                    data.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF4B5563)
                )
            }
        }
    }
}