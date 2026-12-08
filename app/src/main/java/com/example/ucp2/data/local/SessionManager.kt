package com.example.ucp2.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

// Satu instance DataStore untuk seluruh aplikasi (file: session.preferences_pb)
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

/**
 * Menyimpan sesi login (token JWT + username) secara persisten,
 * sehingga user tetap login walau aplikasi ditutup.
 */
class SessionManager(private val context: Context) {

    private companion object {
        val KEY_TOKEN = stringPreferencesKey("token")
        val KEY_USERNAME = stringPreferencesKey("username")
    }

    private val prefs: Flow<Preferences> = context.dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }

    /** null = belum login / sudah logout */
    val tokenFlow: Flow<String?> = prefs.map { it[KEY_TOKEN] }

    val usernameFlow: Flow<String?> = prefs.map { it[KEY_USERNAME] }

    suspend fun getToken(): String? = tokenFlow.first()

    suspend fun saveSession(token: String, username: String) {
        context.dataStore.edit {
            it[KEY_TOKEN] = token
            it[KEY_USERNAME] = username
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }
}
