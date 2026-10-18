package ru.yandex.practicum.playlistmaker
import org.junit.Assert.*
import org.junit.Test
import ru.yandex.practicum.playlistmaker.data.*
import ru.yandex.practicum.playlistmaker.domain.*
class DiscoveryTest {
    private val tracks=Storage().tracksDto.map {it.toDomain()}
    private val discovery=Discovery(tracks)
    @Test fun catalogContains200UniqueRealRecordingsWithSources() {
        assertEquals(200,tracks.size);assertEquals(200,tracks.map {it.id}.toSet().size)
        assertEquals(21,tracks.map {it.artistGroup}.toSet().size)
        assertTrue(tracks.all {it.previewUrl.startsWith("https://") && it.sourceUrl.startsWith("https://") && it.artworkUrl.startsWith("https://") && it.durationMillis>0})
        assertFalse(tracks.any {it.artistName.contains("Demo")})
    }
    @Test fun searchIncludesArtistCollectionsFanListsAndUserListsByTheirTracks() {
        val state=LibraryState(listOf(Playlist(77,"My mix","Road trip",listOf(1))))
        val result=discovery.search("  bEAtles ",SearchScope.ALL,state)
        assertEquals(8,result.tracks.size);assertEquals("The Beatles",result.artists.single().title)
        assertTrue(result.collections.any {!it.artist});assertEquals(77L,result.mine.single().id)
        assertTrue(discovery.search("yesterday beatles",SearchScope.TRACKS,state).tracks.single().id==1L)
        assertEquals(77L,discovery.search("road",SearchScope.MINE,state).mine.single().id)
    }
    @Test fun filtersSeparateSourcesAndFavoritesReactToStateChanges() {
        val state=LibraryState(emptyList(),setOf(1))
        val liked=discovery.search("",SearchScope.LIKED,state)
        assertEquals(listOf(1L),liked.tracks.map {it.id});assertTrue(liked.collections.isEmpty())
        assertTrue(discovery.search("",SearchScope.LIKED,state.copy(favorites=emptySet())).empty)
        assertTrue(discovery.search("beatles",SearchScope.FANS,state).collections.all {!it.artist})
        assertTrue(discovery.search("not a real song xyz",SearchScope.ALL,state).empty)
    }
    @Test fun onlyUntouchedOldDemoPlaylistsAreMigrated() {
        val old=LibraryState(listOf(Playlist(2,"В дорогу","custom description",listOf(9,12,8,14)),Playlist(3,"My edits","",listOf(9))))
        val updated=upgradeDemoLists(old)
        assertTrue(updated.playlists.first().trackIds.all {id->tracks.any {it.id==id}})
        assertEquals("custom description",updated.playlists.first().description)
        assertEquals(old.playlists.last(),updated.playlists.last())
    }
}
