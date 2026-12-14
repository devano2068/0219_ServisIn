package com.example.a0219_servisin.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Locale

fun bookingStatusStyle(status: String): Triple<String, Color, Color> = when (status) {
    "PENDING" -> Triple("Menunggu", Color(0xFFFEF3C7), Color(0xFF92400E))
    "CONFIRMED" -> Triple("Dikonfirmasi", Color(0xFFCCFBF1), Color(0xFF0F766E))
    "IN_PROGRESS" -> Triple("Dikerjakan", Color(0xFFE0E7FF), Color(0xFF3730A3))
    "COMPLETED" -> Triple("Selesai", Color(0xFFDCFCE7), Color(0xFF166534))
    "CANCELLED" -> Triple("Dibatalkan", Color(0xFFFEE2E2), Color(0xFF991B1B))
    else -> Triple(status, Color(0xFFE5E7EB), Color(0xFF374151))
}

fun paymentLabel(status: String?): String = when (status) {
    "UNPAID" -> "Belum dibayar"
    "WAITING_VERIFICATION" -> "Menunggu verifikasi"
    "PAID" -> "Lunas"
    "FAILED" -> "Pembayaran ditolak"
    else -> "Belum ada pembayaran"
}

fun tanggalIndo(iso: String): String = try {
    val d = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso)
    SimpleDateFormat("d MMM yyyy", Locale("id", "ID")).format(d!!)
} catch (e: Exception) {
    iso
}

@Composable
fun StatusChip(text: String, background: Color, foreground: Color) {
    Surface(shape = RoundedCornerShape(50), color = background) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            color = foreground,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelMedium
        )
    }
}