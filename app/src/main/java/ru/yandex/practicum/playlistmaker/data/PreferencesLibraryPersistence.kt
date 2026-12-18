package ru.yandex.practicum.playlistmaker.data
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import ru.yandex.practicum.playlistmaker.domain.*
class PreferencesLibraryPersistence(private val preferences: SharedPreferences) : LibraryPersistence {
    override fun load(): LibraryState? {
        val saved=preferences.getString("library",null) ?: return null
        val root=JSONObject(saved)
        val lists=root.getJSONArray("playlists")
        return LibraryState((0 until lists.length()).map { index ->
            val p=lists.getJSONObject(index)
            Playlist(p.getLong("id"),p.getString("name"),p.getString("description"),p.getJSONArray("tracks").longs(),p.optInt("cover"),p.optString("coverImageUri").ifBlank { null })
        }, root.getJSONArray("favorites").longs().toSet(),root.getJSONArray("history").longs(),root.optBoolean("dark"))
    }
    override fun save(state: LibraryState) {
        val root=JSONObject().put("playlists",JSONArray().apply { state.playlists.forEach { p ->
            put(JSONObject().put("id",p.id).put("name",p.name).put("description",p.description).put("cover",p.cover).put("coverImageUri",p.coverImageUri).put("tracks",JSONArray(p.trackIds)))
        } }).put("favorites",JSONArray(state.favorites.toList())).put("history",JSONArray(state.history)).put("dark",state.darkTheme)
        preferences.edit().putString("library",root.toString()).apply()
    }
    private fun JSONArray.longs()=(0 until length()).map { getLong(it) }
}
