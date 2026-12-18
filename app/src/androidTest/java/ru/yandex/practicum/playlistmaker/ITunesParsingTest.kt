package ru.yandex.practicum.playlistmaker

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import ru.yandex.practicum.playlistmaker.data.ITunesNetworkClient

class ITunesParsingTest {
    @Test fun missingOptionalApiFieldsAreSafe() {
        val response = JSONObject("""{"results":[{"trackId":41,"trackName":"Hello"},{"trackName":"Untitled","artistName":"A"},null,{}, {"trackId":41,"trackName":"Hello"}]}""")
        val tracks = ITunesNetworkClient.parseResults(response)
        assertEquals(2, tracks.size)
        assertEquals("Hello", tracks.first().trackName)
        assertEquals("Неизвестный исполнитель", tracks.first().artistName)
        assertEquals(0L, tracks.first().trackTimeMillis)
        assertEquals("", tracks.first().artworkUrl)
        assertTrue(tracks[1].id < 0)
        assertTrue(ITunesNetworkClient.parseResults(JSONObject("{}" )).isEmpty())
    }
}
