package ru.yandex.practicum.playlistmaker
import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Test
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import ru.yandex.practicum.playlistmaker.data.*
class PersistenceTest {
    @Test fun jsonStateSurvivesFreshRepositoryAndPreservesEmptyLibrary() = runBlocking {
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val prefs=context.getSharedPreferences("persistence_test",Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        try {
            val repo=LibraryRepositoryImpl(PreferencesLibraryPersistence(prefs))
            repo.setDarkTheme(true); repo.toggleFavorite(1); repo.rememberTrack(4)
            val id=repo.savePlaylist(null,"Новый плейлист","Описание \"с кавычками\"")
            repo.addTrack(id,2)
            val restored=LibraryRepositoryImpl(PreferencesLibraryPersistence(prefs)).state.value
            assertEquals(repo.state.value,restored)
            repo.state.value.playlists.forEach {repo.deletePlaylist(it.id)}
            assertTrue(LibraryRepositoryImpl(PreferencesLibraryPersistence(prefs)).state.value.playlists.isEmpty())
        } finally {prefs.edit().clear().commit()}
    }
}
