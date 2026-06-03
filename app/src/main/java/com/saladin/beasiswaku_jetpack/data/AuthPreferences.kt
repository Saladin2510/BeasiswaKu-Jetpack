package com.saladin.beasiswaku_jetpack.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Membuat wujud fisik DataStore (Hanya boleh ada 1 brankas di seluruh aplikasi)
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

class AuthPreferences(private val context: Context) {

    // Kunci lemari untuk menyimpan Token Sanctum kita
    private val TOKEN_KEY = stringPreferencesKey("auth_token")

    // 1. Fungsi untuk MENYIMPAN Token (Dipanggil saat klik tombol Login)
    suspend fun saveToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = token
        }
    }

    // 2. Fungsi untuk MENGAMBIL Token (Terus memantau apakah ada Token di dalam brankas)
    val getToken: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[TOKEN_KEY]
    }

    // 3. Fungsi untuk MENGHAPUS Token (Dipanggil saat klik tombol Logout)
    suspend fun clearToken() {
        context.dataStore.edit { preferences ->
            preferences.remove(TOKEN_KEY)
        }
    }
}