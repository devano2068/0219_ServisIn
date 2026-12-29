package com.example.a0219_servisin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a0219_servisin.ui.theme.BrandTeal
import com.example.a0219_servisin.ui.theme.BrandTealDark

private val AvatarPalette = listOf(
    Color(0xFF0F766E), Color(0xFFD97706), Color(0xFF4F46E5), Color(0xFFBE185D), Color(0xFF0369A1)
)

fun avatarColor(index: Int): Color = AvatarPalette[Math.floorMod(index, AvatarPalette.size)]

/** Pasangan (latar, teks) untuk chip status pembayaran. */
fun paymentStyle(status: String?): Pair<Color, Color> = when (status) {
    "PAID" -> Color(0xFFDCFCE7) to Color(0xFF166534)
    "WAITING_VERIFICATION" -> Color(0xFFFEF3C7) to Color(0xFF92400E)
    "FAILED" -> Color(0xFFFEE2E2) to Color(0xFF991B1B)
    else -> Color(0xFFF3F4F6) to Color(0xFF4B5563)
}

@Composable
private fun HeaderPill(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = if (enabled) 0.18f else 0.10f))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

/** Header gradasi: Logout di kiri atas, Muat Ulang di kanan atas, logo dan judul di bawahnya. */
@Composable
fun BrandHeader(
    title: String,
    subtitle: String,
    refreshing: Boolean,
    onLogout: () -> Unit,
    onRefresh: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(Brush.verticalGradient(listOf(BrandTeal, BrandTealDark)))
    ) {
        Box(
            Modifier
                .size(150.dp)
                .align(Alignment.TopEnd)
                .offset(x = 50.dp, y = (-40).dp)
                .background(Color.White.copy(alpha = 0.07f), CircleShape)
        )
        Column(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 22.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeaderPill("Logout", onClick = onLogout)
                HeaderPill(if (refreshing) "Memuat..." else "Muat Ulang", enabled = !refreshing, onClick = onRefresh)
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                ServisInLogo(54.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Text(subtitle, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                }
            }
        }
    }
}

data class NavItem(val label: String, val icon: String)

@Composable
fun BrandBottomBar(items: List<NavItem>, selected: Int, onSelect: (Int) -> Unit) {
    Surface(
        color = Color.White,
        shadowElevation = 16.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEachIndexed { i, item ->
                val active = i == selected
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (active) BrandTeal.copy(alpha = 0.12f) else Color.Transparent)
                        .clickable { onSelect(i) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(item.icon, fontSize = 20.sp)
                    Text(
                        item.label,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) BrandTeal else Color(0xFF6B7280)
                    )
                }
            }
        }
    }
}

@Composable
fun FilterPill(text: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) BrandTeal else Color.White)
            .border(1.dp, if (selected) BrandTeal else Color(0xFFCBD5E1), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text,
            color = if (selected) Color.White else Color(0xFF374151),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun InfoLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 1.dp)) {
        Text(label, color = Color(0xFF9CA3AF), fontSize = 12.sp, modifier = Modifier.width(56.dp))
        Text(value, color = Color(0xFF374151), fontSize = 13.sp, modifier = Modifier.weight(1f))
    }
}

@Composable
fun LoadingBlock() {
    Box(Modifier.fillMaxWidth().padding(48.dp), Alignment.Center) {
        CircularProgressIndicator(color = BrandTeal)
    }
}

@Composable
fun ErrorBlock(message: String, onRetry: () -> Unit) {
    Surface(shape = RoundedCornerShape(20.dp), color = Color.White, shadowElevation = 2.dp) {
        Column(
            Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(message, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onRetry) { Text("Muat ulang") }
        }
    }
}

@Composable
fun EmptyState(title: String, message: String) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 48.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF111827))
        Spacer(Modifier.height(4.dp))
        Text(message, color = Color(0xFF6B7280), fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}