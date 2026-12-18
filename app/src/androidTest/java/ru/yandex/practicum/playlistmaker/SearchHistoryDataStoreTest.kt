package ru.yandex.practicum.playlistmaker

import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.flow.flow
import java.io.IOException
import ru.yandex.practicum.playlistmaker.data.preferences.UserPreferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import ru.yandex.practicum.playlistmaker.data.preferences.SearchHistoryPreferences

class SearchHistoryDataStoreTest {
    @Test fun searchTermsAreUniqueOrderedCappedAndHandleDelimiters() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "search_history_test_${System.nanoTime()}"
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val file = context.preferencesDataStoreFile(name)
        try {
            val dataStore = PreferenceDataStoreFactory.create(scope = scope, produceFile = { file })
            val history = SearchHistoryPreferences(dataStore)
            (1..12).forEach { history.addEntry("song-$it") }
            history.addEntry("song-3")
            history.addEntry("  AC/DC, track | remix  ")
            assertEquals(10, history.getEntries().size)
            assertEquals("AC/DC, track | remix", history.getEntries().first())
            assertEquals(1, history.getEntries().count { it == "song-3" })
            assertFalse("song-1" in history.getEntries())
            history.clear()
            assertTrue(history.getEntries().isEmpty())
            history.addEntry("new")
            assertEquals(listOf("new"), history.getEntries())
        } finally { scope.cancel(); file.delete() }
    }

    @Test fun unreadablePreferencesReturnSafeDefaults() = runBlocking {
        val brokenStore = object : DataStore<Preferences> {
            override val data = flow<Preferences> { throw IOException("Read failed") }
            override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
                throw IOException("Write failed")
        }
        val preferences = UserPreferences(brokenStore)
        assertNull(preferences.getDarkTheme())
        assertTrue(preferences.getRecentTracks().isEmpty())
        assertTrue(SearchHistoryPreferences(brokenStore).getEntries().isEmpty())
    }
}
