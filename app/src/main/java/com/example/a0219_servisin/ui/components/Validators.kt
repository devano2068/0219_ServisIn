package com.example.a0219_servisin.ui.components

object Validators {
    private val namaRegex = Regex("^[A-Za-z0-9 ]+$")
    private val emailRegex =
        Regex("^[A-Za-z0-9._-]+@(gmail\\.com|servisin\\.com)$", RegexOption.IGNORE_CASE)
    private val hpRegex = Regex("^[0-9]{10,15}$")
    private val passRegex = Regex("^[A-Za-z0-9]+$")

    fun nama(v: String): String? = when {
        v.isBlank() -> "Nama wajib diisi"
        !namaRegex.matches(v.trim()) -> "Nama hanya boleh berisi huruf, angka, dan spasi"
        else -> null
    }

    fun email(v: String): String? = when {
        v.isBlank() -> "Email wajib diisi"
        !emailRegex.matches(v.trim()) -> "Email harus berakhiran @gmail.com atau @servisin.com"
        else -> null
    }

    /** No. HP opsional; kalau diisi harus angka 10-15 digit. */
    fun noHp(v: String): String? = when {
        v.isBlank() -> null
        !hpRegex.matches(v.trim()) -> "No. HP hanya boleh berisi angka (10-15 digit)"
        else -> null
    }

    fun password(v: String): String? = when {
        v.isEmpty() -> "Password wajib diisi"
        !passRegex.matches(v) -> "Password hanya boleh berisi huruf dan angka"
        v.length < 6 -> "Password minimal 6 karakter"
        else -> null
    }
}