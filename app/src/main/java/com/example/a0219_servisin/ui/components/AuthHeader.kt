package com.example.a0219_servisin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a0219_servisin.ui.theme.BrandAmber
import com.example.a0219_servisin.ui.theme.BrandTeal
import com.example.a0219_servisin.ui.theme.BrandTealDark

/** Header gradasi dengan logo dan lingkaran dekoratif untuk layar Login dan Register. */
@Composable
fun AuthHeader(title: String, subtitle: String, height: Dp = 280.dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(Brush.verticalGradient(listOf(BrandTeal, BrandTealDark))),
    ) {
        Box(
            Modifier
                .size(190.dp)
                .offset(x = (-70).dp, y = (-60).dp)
                .background(Color.White.copy(alpha = 0.07f), CircleShape)
        )
        Box(
            Modifier
                .size(150.dp)
                .align(Alignment.TopEnd)
                .offset(x = 50.dp, y = 70.dp)
                .background(Color.White.copy(alpha = 0.07f), CircleShape)
        )
        Column(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(top = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Box(
                modifier = Modifier.size(76.dp).background(Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("S", color = BrandAmber, fontSize = 42.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(12.dp))
            Text(title, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
        }
    }
}