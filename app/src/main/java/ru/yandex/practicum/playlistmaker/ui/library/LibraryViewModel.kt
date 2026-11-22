package ru.yandex.practicum.playlistmaker.ui.library
import androidx.lifecycle.ViewModel
import ru.yandex.practicum.playlistmaker.domain.*
class LibraryViewModel(private val library: LibraryRepository, private val tracks: TracksRepository) : ViewModel() {
    val state=library.state
    val catalog=tracks.allTracks()
    fun track(id: Long)=tracks.track(id)
    fun tracks(ids: Collection<Long>)=ids.mapNotNull(::track)
    fun favorite(id: Long)=library.toggleFavorite(id)
    fun opened(id: Long)=library.rememberTrack(id)
    fun clearHistory()=library.clearHistory()
    fun theme(dark: Boolean)=library.setDarkTheme(dark)
    fun save(id: Long?, name: String, description: String)=library.savePlaylist(id,name,description)
    fun cover(id: Long, uri: String?)=library.updatePlaylistCover(id,uri)
    fun delete(id: Long)=library.deletePlaylist(id)
    fun add(playlistId: Long, trackId: Long)=library.addTrack(playlistId,trackId)
    fun remove(playlistId: Long, trackId: Long)=library.removeTrack(playlistId,trackId)
}
