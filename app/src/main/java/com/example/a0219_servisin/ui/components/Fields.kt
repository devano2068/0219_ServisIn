package com.example.a0219_servisin.ui.components

import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.a0219_servisin.ui.theme.BrandTeal

/** Warna kolom isian yang seragam di seluruh aplikasi. */
@Composable
fun appFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = BrandTeal,
    focusedLabelColor = BrandTeal,
    cursorColor = BrandTeal,
    unfocusedBorderColor = Color(0xFFCBD5E1),
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)