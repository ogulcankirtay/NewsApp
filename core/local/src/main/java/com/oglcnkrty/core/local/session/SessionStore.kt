package com.oglcnkrty.core.local.session

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class StoredUser(
    val userId: String,
    val name: String,
    val username: String,
    val email: String,
    val imageUrl: String?
)

interface SessionStore {
    val user: Flow<StoredUser?>
    suspend fun save(user: StoredUser)
    suspend fun clear()
}

class SessionStoreImpl(
    private val dataStore: DataStore<Preferences>
) : SessionStore {

    override val user: Flow<StoredUser?> = dataStore.data.map { preferences ->
        preferences[USER_KEY]?.let { Json.decodeFromString<StoredUser>(it) }
    }

    override suspend fun save(user: StoredUser) {
        dataStore.edit { it[USER_KEY] = Json.encodeToString(user) }
    }

    override suspend fun clear() {
        dataStore.edit { it.remove(USER_KEY) }
    }

    private companion object {
        val USER_KEY = stringPreferencesKey("user")
    }
}
