package ru.yandex.practicum.playlistmaker
import kotlinx.coroutines.test.*
import org.junit.Test
import org.junit.Assert.*
import ru.yandex.practicum.playlistmaker.data.*
import ru.yandex.practicum.playlistmaker.domain.*
class DataTest {
    @Test fun searchMatchesArtistAndTitleIgnoringCaseAndWhitespace() = runTest {
        val repo=TracksRepositoryImpl(LocalNetworkClient(Storage()),StandardTestDispatcher(testScheduler))
        assertEquals(8,repo.searchTracksContains("  BEATLES ").size)
        assertEquals("02:05",repo.searchTracksContains("yEsTeRdAy").single().trackTime)
        assertTrue(repo.searchTracksContains("not-a-song").isEmpty())
        assertTrue(repo.searchTracksContains(" ").isEmpty())
    }
    @Test fun libraryDoesNotDuplicateOrReseedDeletedPlaylists() = runTest {
        var saved: LibraryState?=null
        val disk=object: LibraryPersistence { override fun load()=saved; override fun save(state: LibraryState) {saved=state} }
        val repo=LibraryRepositoryImpl(disk)
        assertEquals(3,repo.state.value.playlists.size)
        assertFalse(repo.addTrack(1,1))
        assertTrue(repo.addTrack(1,9))
        assertFalse(repo.addTrack(1,9))
        repo.removeTrack(1,9)
        assertFalse(9L in repo.state.value.playlists.first().trackIds)
        val id=repo.savePlaylist(null,"  My music  ","test")
        repo.savePlaylist(id,"Renamed","new")
        assertEquals("Renamed",repo.state.value.playlists.last().name)
        repo.state.value.playlists.map {it.id}.forEach { repo.deletePlaylist(it) }
        assertTrue(LibraryRepositoryImpl(disk).state.value.playlists.isEmpty())
    }
    @Test fun favoritesHistoryAndThemeSurviveRepositoryRecreation() = runTest {
        var saved: LibraryState?=null
        val disk=object: LibraryPersistence { override fun load()=saved; override fun save(state: LibraryState) {saved=state} }
        val repo=LibraryRepositoryImpl(disk)
        repo.toggleFavorite(1); repo.setDarkTheme(true)
        (1L..14L).forEach { repo.rememberTrack(it) }; repo.rememberTrack(14)
        val restored=LibraryRepositoryImpl(disk).state.value
        assertTrue(1L in restored.favorites); assertTrue(restored.darkTheme)
        assertEquals(10,restored.history.size); assertEquals(14L,restored.history.first())
    }
}
