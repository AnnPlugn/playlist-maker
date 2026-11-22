package ru.yandex.practicum.playlistmaker.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.yandex.practicum.playlistmaker.domain.LibraryRepository
import ru.yandex.practicum.playlistmaker.domain.Playlist
import ru.yandex.practicum.playlistmaker.domain.PlaylistsRepository

/** The underlying LibraryRepository is Room-backed in production. */
class PlaylistsRepositoryImpl(private val library: LibraryRepository) : PlaylistsRepository {
    override fun getPlaylist(playlistId: Long): Flow<Playlist?> = library.state.map { state ->
        state.playlists.find { it.id == playlistId }
    }
    override fun getAllPlaylists(): Flow<List<Playlist>> = library.state.map { it.playlists }
    override suspend fun addNewPlaylist(name: String, description: String): Long = library.savePlaylist(null, name, description)
    override suspend fun deletePlaylistById(id: Long) = library.deletePlaylist(id)
}
