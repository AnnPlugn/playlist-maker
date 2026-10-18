package ru.yandex.practicum.playlistmaker.domain
import kotlinx.coroutines.flow.StateFlow
interface TracksRepository {
    suspend fun searchTracksContains(expression: String): List<Track>
    fun allTracks(): List<Track>
    fun track(id: Long): Track? = allTracks().find { it.id == id }
}
interface LibraryRepository {
    val state: StateFlow<LibraryState>
    fun toggleFavorite(id: Long)
    fun rememberTrack(id: Long)
    fun clearHistory()
    fun setDarkTheme(dark: Boolean)
    fun savePlaylist(id: Long?, name: String, description: String): Long
    fun deletePlaylist(id: Long)
    fun addTrack(playlistId: Long, trackId: Long): Boolean
    fun removeTrack(playlistId: Long, trackId: Long)
}
