package com.example.mygesfethisedjai.storage

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface TokenStore {
    val tokenFlow: Flow<String?>
    suspend fun saveToken(token: String)
    suspend fun clearToken()
}

private const val DATA_STORE_NAME = "auth_prefs"
private val TOKEN_KEY = stringPreferencesKey("auth_token")

private val Context.dataStore by preferencesDataStore(name = DATA_STORE_NAME)

class DataStoreTokenStore(
    private val appContext: Context
) : TokenStore {

    override val tokenFlow: Flow<String?> =
        appContext.dataStore.data.map { prefs: Preferences ->
            prefs[TOKEN_KEY]
        }

    override suspend fun saveToken(token: String) {
        appContext.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
        }
    }

    override suspend fun clearToken() {
        appContext.dataStore.edit { prefs ->
            prefs.remove(TOKEN_KEY)
        }
    }
}

