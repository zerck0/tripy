package com.example.tripy.data.local.session

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Mémorise l'utilisateur connecté entre deux lancements de l'app. */
interface SessionStore {
    val userId: Flow<Long?>
    suspend fun save(userId: Long)
    suspend fun clear()
}

class DataStoreSessionStore @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SessionStore {
    override val userId: Flow<Long?> = dataStore.data.map { it[USER_ID] }

    override suspend fun save(userId: Long) {
        dataStore.edit { it[USER_ID] = userId }
    }

    override suspend fun clear() {
        dataStore.edit { it.remove(USER_ID) }
    }

    private companion object {
        val USER_ID = longPreferencesKey("user_id")
    }
}
