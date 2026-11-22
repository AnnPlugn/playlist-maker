package ru.yandex.practicum.playlistmaker.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Real iTunes Search API; no assumptions about optional JSON fields. */
class ITunesNetworkClient(private val storage: Storage) : NetworkClient {
    override fun catalog(): List<TrackDto> = storage.tracksDto

    override suspend fun search(expression: String): List<TrackDto> = withContext(Dispatchers.IO) {
        val query = expression.trim()
        if (query.isBlank()) return@withContext emptyList()
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = URL("https://itunes.apple.com/search?term=$encoded&media=music&entity=song&limit=50")
        val connection = (url.openConnection() as HttpURLConnection)
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Accept", "application/json")
            if (connection.responseCode !in 200..299) throw IOException("iTunes returned HTTP ${connection.responseCode}")
            val response = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            parseResults(JSONObject(response))
        } finally { connection.disconnect() }
    }

    companion object {
        internal fun parseResults(body: JSONObject): List<TrackDto> {
            val results = body.optJSONArray("results") ?: return emptyList()
            return (0 until results.length()).mapNotNull { i ->
                val json = results.optJSONObject(i) ?: return@mapNotNull null
                fun optionalString(key: String): String = if (json.isNull(key)) "" else json.optString(key, "")
                val name = optionalString("trackName").takeUnless { it.isBlank() } ?: return@mapNotNull null
                val artist = optionalString("artistName").ifBlank { "Неизвестный исполнитель" }
                val id = json.optLong("trackId", -1L).takeIf { it > 0 }
                    ?: -((name + artist + optionalString("previewUrl")).hashCode().toLong().let { if (it == 0L) 1 else kotlin.math.abs(it) })
                val releaseDate = optionalString("releaseDate")
                TrackDto(
                    id = id,
                    trackName = name,
                    artistName = artist,
                    trackTimeMillis = json.optLong("trackTimeMillis", 0L).coerceAtLeast(0),
                    album = optionalString("collectionName"),
                    year = releaseDate.take(4).takeIf { it.all(Char::isDigit) }.orEmpty(),
                    genre = optionalString("primaryGenreName"),
                    previewUrl = optionalString("previewUrl"),
                    artworkUrl = optionalString("artworkUrl100"),
                    sourceUrl = optionalString("trackViewUrl"),
                    artistGroup = artist
                )
            }.distinctBy { it.id }
        }
    }
}
