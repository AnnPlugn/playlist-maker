package ru.yandex.practicum.playlistmaker

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import ru.yandex.practicum.playlistmaker.data.database.*

class RoomPersistenceTest {
    @Test fun playlistLinksFavoritesAndCascadeSurviveReopen() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "room_regression_test.db"
        context.deleteDatabase(name)
        try {
            fun open() = Room.databaseBuilder(context, AppDatabase::class.java, name).build()
            val first = open()
            val playlistId = first.libraryDao().insertPlaylist(PlaylistEntity(name = "Road trip", description = "Test"))
            val track = TrackEntity(334L, "Sample", "QA", 65000L, "", "", "", "", "", "", "QA")
            first.libraryDao().upsertTrack(track)
            assertTrue(first.libraryDao().addLink(PlaylistTrackEntity(playlistId, track.trackId)) > 0L)
            assertEquals(-1L, first.libraryDao().addLink(PlaylistTrackEntity(playlistId, track.trackId)))
            val secondPlaylistId = first.libraryDao().insertPlaylist(PlaylistEntity(name = "Gym", description = "Other"))
            assertTrue(first.libraryDao().addLink(PlaylistTrackEntity(secondPlaylistId, track.trackId)) > 0L)
            first.libraryDao().addFavorite(FavoriteTrackEntity(track.trackId))
            first.close()

            val second = open()
            assertEquals(2, second.libraryDao().playlists().size)
            assertEquals(2, second.libraryDao().playlistTracks().size)
            assertTrue(second.libraryDao().playlists().any { it.name == "Road trip" })
            assertEquals(listOf(334L), second.libraryDao().favoriteIds())
            second.libraryDao().deletePlaylist(playlistId)
            assertEquals(listOf(PlaylistTrackEntity(secondPlaylistId, 334L)), second.libraryDao().playlistTracks())
            second.libraryDao().deletePlaylist(secondPlaylistId)
            assertTrue(second.libraryDao().playlistTracks().isEmpty())
            assertEquals(listOf(334L), second.libraryDao().favoriteIds())
            assertEquals("Sample", second.libraryDao().track(334L)?.trackName)
            second.close()
        } finally { context.deleteDatabase(name) }
    }
}
