package ru.yandex.practicum.playlistmaker.domain
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.Flow
interface TracksRepository {
    suspend fun searchTracksContains(expression: String): List<Track>
    fun allTracks(): List<Track>
    fun track(id: Long): Track? = allTracks().find { it.id == id }
}
interface LibraryRepository {
    val state: StateFlow<LibraryState>
    suspend fun initialize() {}
    suspend fun toggleFavorite(id: Long)
    suspend fun rememberTrack(id: Long)
    suspend fun clearHistory()
    suspend fun setDarkTheme(dark: Boolean)
    suspend fun savePlaylist(id: Long?, name: String, description: String): Long
    suspend fun deletePlaylist(id: Long)
    suspend fun addTrack(playlistId: Long, trackId: Long): Boolean
    suspend fun removeTrack(playlistId: Long, trackId: Long)
    suspend fun updatePlaylistCover(id: Long, uri: String?) {}
}

/** UI-facing playlist abstraction backed by Room through LibraryRepository. */
interface PlaylistsRepository {
    fun getPlaylist(playlistId: Long): Flow<Playlist?>
    fun getAllPlaylists(): Flow<List<Playlist>>
    suspend fun addNewPlaylist(name: String, description: String): Long
    suspend fun deletePlaylistById(id: Long)
}

interface SearchHistoryRepository {
    val entries: Flow<List<String>>
    suspend fun addEntry(word: String)
    suspend fun getEntries(): List<String>
    suspend fun clear()
}
