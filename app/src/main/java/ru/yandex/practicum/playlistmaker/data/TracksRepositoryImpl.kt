package ru.yandex.practicum.playlistmaker.data
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import ru.yandex.practicum.playlistmaker.domain.Track
import ru.yandex.practicum.playlistmaker.domain.TracksRepository
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.runBlocking
import ru.yandex.practicum.playlistmaker.data.database.LibraryDao
import ru.yandex.practicum.playlistmaker.data.database.asDomain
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
class TracksRepositoryImpl(
    private val client: NetworkClient,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val dao: LibraryDao? = null
) : TracksRepository {
    private val knownTracks = ConcurrentHashMap<Long, Track>()
    private val catalog by lazy { client.catalog().map { it.toDomain() }.also { items -> items.forEach { knownTracks[it.id] = it } } }

    override suspend fun searchTracksContains(expression: String) = withContext(io) {
        client.search(expression).map { it.toDomain() }.also { result ->
            result.forEach { knownTracks[it.id] = it }
        }
    }
    override fun allTracks(): List<Track> = catalog
    override fun track(id: Long): Track? = knownTracks[id]
        ?: catalog.find { it.id == id }
        ?: Storage().legacyTracks.find { it.id == id }?.toDomain()
        ?: dao?.let { runBlocking(io) { it.track(id)?.asDomain() } }?.also { knownTracks[id] = it }
}
fun TrackDto.toDomain(): Track {
    val seconds = trackTimeMillis / 1000
    return Track(id,trackName,artistName,trackTimeMillis,String.format(Locale.ROOT,"%02d:%02d",seconds / 60,seconds % 60),album,year,genre,previewUrl,artworkUrl,sourceUrl,artistGroup)
}
