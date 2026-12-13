package com.example.a0219_servisin.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "servisin_prefs")

class TokenManager(private val context: Context) {
    companion object {
        private val TOKEN = stringPreferencesKey("token")
        private val ROLE = stringPreferencesKey("role")
        private val NAMA = stringPreferencesKey("nama")
    }

    val token: Flow<String?> = context.dataStore.data.map { it[TOKEN] }
    val role: Flow<String?> = context.dataStore.data.map { it[ROLE] }
    val nama: Flow<String?> = context.dataStore.data.map { it[NAMA] }

    suspend fun save(token: String, role: String, nama: String) {
        context.dataStore.edit {
            it[TOKEN] = token
            it[ROLE] = role
            it[NAMA] = nama
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}