package ru.yandex.practicum.playlistmaker.ui.library
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.yandex.practicum.playlistmaker.domain.*
class LibraryViewModel(private val library: LibraryRepository, private val tracks: TracksRepository) : ViewModel() {
    val state=library.state
    private val mutableReady = MutableStateFlow(false)
    val ready = mutableReady.asStateFlow()
    init {
        viewModelScope.launch {
            library.initialize()
            mutableReady.value = true
        }
    }
    val catalog=tracks.allTracks()
    fun track(id: Long)=tracks.track(id)
    fun tracks(ids: Collection<Long>)=ids.mapNotNull(::track)
    fun favorite(id: Long) { viewModelScope.launch { library.toggleFavorite(id) } }
    fun opened(id: Long) { viewModelScope.launch { library.rememberTrack(id) } }
    fun clearHistory() { viewModelScope.launch { library.clearHistory() } }
    fun theme(dark: Boolean) { viewModelScope.launch { library.setDarkTheme(dark) } }
    suspend fun save(id: Long?, name: String, description: String)=library.savePlaylist(id,name,description)
    suspend fun cover(id: Long, uri: String?)=library.updatePlaylistCover(id,uri)
    suspend fun delete(id: Long)=library.deletePlaylist(id)
    fun requestDelete(id: Long) { viewModelScope.launch { library.deletePlaylist(id) } }
    suspend fun add(playlistId: Long, trackId: Long)=library.addTrack(playlistId,trackId)
    fun remove(playlistId: Long, trackId: Long) { viewModelScope.launch { library.removeTrack(playlistId,trackId) } }
}
