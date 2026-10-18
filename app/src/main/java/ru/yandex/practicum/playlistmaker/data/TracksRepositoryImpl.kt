package ru.yandex.practicum.playlistmaker.data
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import ru.yandex.practicum.playlistmaker.domain.Track
import ru.yandex.practicum.playlistmaker.domain.TracksRepository
import java.util.Locale
interface NetworkClient {
    suspend fun search(expression: String): List<TrackDto>
    fun catalog(): List<TrackDto>
}
// The course explicitly uses an offline server emulator at this stage.
class LocalNetworkClient(private val storage: Storage, private val latencyMillis: Long = 3000) : NetworkClient {
    override fun catalog() = storage.tracksDto
    override suspend fun search(expression: String): List<TrackDto> {
        delay(latencyMillis)
        val query = expression.trim()
        if (query.isEmpty()) return emptyList()
        return storage.tracksDto.filter { it.trackName.contains(query, true) || it.artistName.contains(query, true) }
    }
}
class TracksRepositoryImpl(private val client: NetworkClient, private val io: CoroutineDispatcher = Dispatchers.IO) : TracksRepository {
    override suspend fun searchTracksContains(expression: String) = withContext(io) { client.search(expression).map { it.toDomain() } }
    override fun allTracks() = client.catalog().map { it.toDomain() }
    override fun track(id: Long) = allTracks().find { it.id == id } ?: Storage().legacyTracks.find { it.id == id }?.toDomain()
}
fun TrackDto.toDomain(): Track {
    val seconds = trackTimeMillis / 1000
    return Track(id,trackName,artistName,trackTimeMillis,String.format(Locale.ROOT,"%02d:%02d",seconds / 60,seconds % 60),album,year,genre,previewUrl,artworkUrl,sourceUrl,artistGroup)
}
