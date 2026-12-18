package ru.yandex.practicum.playlistmaker.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.catch
import java.io.IOException
import org.json.JSONArray

val Context.playlistDataStore by preferencesDataStore(name = "playlist_user_preferences")

/** Search TERMS (not a list of recently opened track IDs). Stored atomically in DataStore. */
class SearchHistoryPreferences(
    private val dataStore: androidx.datastore.core.DataStore<Preferences>
) {
    private val historyKey = stringPreferencesKey("search_terms")
    val entries: Flow<List<String>> = dataStore.safeData().map { parse(it[historyKey]) }

    suspend fun addEntry(word: String) {
        val normalized = word.trim()
        if (normalized.isEmpty()) return
        dataStore.edit { preferences ->
            val previous = parse(preferences[historyKey])
            val updated = (listOf(normalized) + previous.filterNot { it.equals(normalized, ignoreCase = true) }).take(MAX_ENTRIES)
            preferences[historyKey] = JSONArray(updated).toString()
        }
    }

    suspend fun getEntries(): List<String> = entries.first()

    suspend fun clear() {
        dataStore.edit { it.remove(historyKey) }
    }

    companion object {
        const val MAX_ENTRIES = 10
        internal fun parse(json: String?): List<String> = try {
            if (json.isNullOrEmpty()) emptyList() else JSONArray(json).let { array ->
                (0 until array.length()).map { array.optString(it).trim() }.filter { it.isNotEmpty() }.distinct().take(MAX_ENTRIES)
            }
        } catch (_: Exception) { emptyList() }
    }
}

/** Theme and recently played track IDs are separate from the search terms. */
class UserPreferences(private val dataStore: androidx.datastore.core.DataStore<Preferences>) {
    private val darkKey = booleanPreferencesKey("dark_theme")
    private val recentKey = stringPreferencesKey("recent_track_ids")
    suspend fun getDarkTheme(): Boolean? = dataStore.safeData().first()[darkKey]
    suspend fun setDarkTheme(dark: Boolean) { dataStore.edit { it[darkKey] = dark } }
    suspend fun getRecentTracks(): List<Long> = dataStore.safeData().first()[recentKey]?.split(",")?.mapNotNull { it.toLongOrNull() } ?: emptyList()
    suspend fun setRecentTracks(ids: List<Long>) { dataStore.edit { it[recentKey] = ids.distinct().take(10).joinToString(",") } }
}

private fun androidx.datastore.core.DataStore<Preferences>.safeData(): Flow<Preferences> =
    data.catch { error ->
        if (error is IOException) {
            android.util.Log.w("UserPreferences", "Unable to read preferences", error)
            emit(emptyPreferences())
        } else throw error
    }
