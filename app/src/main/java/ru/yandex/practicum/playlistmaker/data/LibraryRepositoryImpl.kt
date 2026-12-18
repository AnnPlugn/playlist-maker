package ru.yandex.practicum.playlistmaker.data
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.yandex.practicum.playlistmaker.domain.*
interface LibraryPersistence { fun load(): LibraryState?; fun save(state: LibraryState) }
class LibraryRepositoryImpl(private val persistence: LibraryPersistence) : LibraryRepository {
    private val mutableState = MutableStateFlow((persistence.load()?.let(::upgradeDemoLists) ?: demoLibrary()).also(persistence::save))
    override val state = mutableState.asStateFlow()
    @Synchronized private fun change(transform: (LibraryState) -> LibraryState) {
        val updated = transform(mutableState.value)
        persistence.save(updated)
        mutableState.value = updated
    }
    override suspend fun toggleFavorite(id: Long) = change { it.copy(favorites=if(id in it.favorites) it.favorites-id else it.favorites+id) }
    override suspend fun rememberTrack(id: Long) = change { it.copy(history=(listOf(id)+it.history.filterNot { old -> old == id }).take(10)) }
    override suspend fun clearHistory() = change { it.copy(history=emptyList()) }
    override suspend fun setDarkTheme(dark: Boolean) = change { it.copy(darkTheme=dark) }
    override suspend fun savePlaylist(id: Long?, name: String, description: String): Long {
        require(name.isNotBlank())
        var result = 0L
        change { state ->
            result = id ?: ((state.playlists.maxOfOrNull { it.id } ?: 0) + 1)
            val existing = state.playlists.find { it.id == result }
            val playlist = Playlist(result,name.trim(),description.trim(),existing?.trackIds ?: emptyList(),existing?.cover ?: (result % 4).toInt(),existing?.coverImageUri)
            state.copy(playlists=if(existing == null) state.playlists+playlist else state.playlists.map { if(it.id == result) playlist else it })
        }
        return result
    }
    override suspend fun updatePlaylistCover(id: Long, uri: String?) = change { it.copy(playlists=it.playlists.map { p -> if(p.id==id) p.copy(coverImageUri=uri) else p }) }
    override suspend fun deletePlaylist(id: Long) = change { it.copy(playlists=it.playlists.filterNot { p -> p.id==id }) }
    override suspend fun addTrack(playlistId: Long, trackId: Long): Boolean {
        var added = false
        change { state -> state.copy(playlists=state.playlists.map { p ->
            if(p.id==playlistId && trackId !in p.trackIds) { added=true; p.copy(trackIds=p.trackIds+trackId) } else p
        }) }
        return added
    }
    override suspend fun removeTrack(playlistId: Long, trackId: Long) = change { state -> state.copy(playlists=state.playlists.map { if(it.id==playlistId) it.copy(trackIds=it.trackIds-trackId) else it }) }
}
fun demoLibrary() = LibraryState(
    playlists=listOf(
        Playlist(1,"The Beatles · Essentials","Знакомые мелодии для первого знакомства",listOf(1,2,4,6,8),0),
        Playlist(2,"В дорогу","Ритм большого города",realCatalog().filter { it.artistGroup in listOf("Daft Punk","The Weeknd") }.take(12).map { it.id },1),
        Playlist(3,"Спокойный вечер","Музыка для паузы и отдыха",realCatalog().filter { it.artistGroup in listOf("Adele","Lana Del Rey") }.take(12).map { it.id },2)
    ), favorites=setOf(2)
)

internal fun upgradeDemoLists(state: LibraryState): LibraryState {
    val seeds=demoLibrary().playlists
    return state.copy(playlists=state.playlists.map {p ->
        when {
            p.id==2L && p.name=="В дорогу" && p.trackIds==listOf(9L,12L,8L,14L) -> p.copy(trackIds=seeds[1].trackIds)
            p.id==3L && p.name=="Спокойный вечер" && p.trackIds==listOf(10L,11L,13L,5L) -> p.copy(trackIds=seeds[2].trackIds)
            else -> p
        }
    })
}
