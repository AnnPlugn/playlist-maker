package ru.yandex.practicum.playlistmaker.domain
import java.text.Normalizer
import java.util.Locale

enum class SearchScope(val label: String) {
    ALL("Всё"), TRACKS("Треки"), ARTISTS("Исполнители"), COLLECTIONS("Подборки"),
    FANS("Фан-плейлисты"), MINE("Мои плейлисты"), LIKED("Лайки / избранное")
}
data class MusicCollection(val id: Long, val title: String, val subtitle: String, val tracks: List<Track>, val artist: Boolean=false)
data class DiscoveryResults(val tracks: List<Track>, val artists: List<MusicCollection>, val collections: List<MusicCollection>, val mine: List<Playlist>) {
    val empty get()=tracks.isEmpty() && artists.isEmpty() && collections.isEmpty() && mine.isEmpty()
}
class Discovery(private val catalog: List<Track>) {
    val artists=catalog.groupBy {it.artistGroup}.entries.mapIndexed { i,entry ->
        MusicCollection(-100L-i,entry.key,"Подборка приложения · исполнитель",entry.value,true)
    }
    private fun mix(id: Long, title: String, names: List<String>)=MusicCollection(id,title,"Фан-плейлист · демо-подборка приложения",catalog.filter {it.artistGroup in names})
    val fans=listOf(
        mix(-1,"After Hours",listOf("The Weeknd","Daft Punk","Dua Lipa")),
        mix(-2,"Indie state of mind",listOf("Arctic Monkeys","Radiohead","Gorillaz")),
        mix(-3,"Soft Sunday",listOf("Adele","Lana Del Rey","Billie Eilish","SZA")),
        mix(-4,"Legends never fade",listOf("The Beatles","Queen","David Bowie","Fleetwood Mac","ABBA")),
        mix(-5,"On repeat",listOf("Taylor Swift","Bruno Mars","Ed Sheeran","Kendrick Lamar"))
    )
    val collections=artists+fans
    fun search(query: String, scope: SearchScope, state: LibraryState): DiscoveryResults {
        val words=normalize(query).split(" ").filter {it.isNotBlank()}
        fun matches(vararg values: String): Boolean {val haystack=normalize(values.joinToString(" "));return words.all {it in haystack}}
        fun trackMatches(t: Track)=matches(t.trackName,t.artistName,t.artistGroup,t.album,t.genre)
        fun collectionMatches(c: MusicCollection)=matches(c.title,c.subtitle) || c.tracks.any(::trackMatches)
        return DiscoveryResults(
            tracks=if(scope in listOf(SearchScope.ALL,SearchScope.TRACKS,SearchScope.LIKED)) catalog.filter {trackMatches(it) && (scope!=SearchScope.LIKED || it.id in state.favorites)} else emptyList(),
            artists=if(scope in listOf(SearchScope.ALL,SearchScope.ARTISTS)) artists.filter {matches(it.title)} else emptyList(),
            collections=when(scope) {SearchScope.ALL,SearchScope.COLLECTIONS -> collections.filter(::collectionMatches); SearchScope.FANS -> fans.filter(::collectionMatches);else -> emptyList()},
            mine=if(scope in listOf(SearchScope.ALL,SearchScope.MINE)) state.playlists.filter {p -> matches(p.name,p.description) || catalog.any {it.id in p.trackIds && trackMatches(it)}} else emptyList()
        )
    }
    private fun normalize(s: String)=Normalizer.normalize(s.lowercase(Locale.ROOT).replace('ё','е'),Normalizer.Form.NFD).replace(Regex("\\p{M}+"),"").trim()
}
