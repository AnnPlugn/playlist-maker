package ru.yandex.practicum.playlistmaker

import androidx.datastore.preferences.preferencesDataStoreFile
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
            val history = SearchHistoryPreferences(dataStore, scope)
            (1..12).forEach { history.addEntryAndWait("song-$it") }
            history.addEntryAndWait("song-3")
            history.addEntryAndWait("  AC/DC, track | remix  ")
            assertEquals(10, history.getEntries().size)
            assertEquals("AC/DC, track | remix", history.getEntries().first())
            assertEquals(1, history.getEntries().count { it == "song-3" })
            assertFalse("song-1" in history.getEntries())
        } finally { scope.cancel(); file.delete() }
    }
}
