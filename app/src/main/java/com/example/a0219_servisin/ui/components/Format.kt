package com.example.a0219_servisin.ui.components

import java.text.NumberFormat
import java.util.Locale

fun rupiah(harga: String): String {
    val angka = harga.toDoubleOrNull() ?: return "Rp $harga"
    return NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(angka)
        .replace(",00", "")
}