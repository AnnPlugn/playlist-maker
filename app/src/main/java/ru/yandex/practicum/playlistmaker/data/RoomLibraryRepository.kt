package ru.yandex.practicum.playlistmaker.data

import android.content.SharedPreferences
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException
import ru.yandex.practicum.playlistmaker.data.database.*
import ru.yandex.practicum.playlistmaker.data.preferences.UserPreferences
import ru.yandex.practicum.playlistmaker.domain.*

/** Durable library. Room is the source of truth, DataStore contains lightweight user settings. */
class RoomLibraryRepository(
    private val database: AppDatabase,
    private val tracks: TracksRepository,
    private val legacyPrefs: SharedPreferences,
    private val preferences: UserPreferences
) : LibraryRepository {
    private val dao = database.libraryDao()
    private val mutableState = MutableStateFlow(LibraryState(emptyList()))
    override val state = mutableState.asStateFlow()

    private val mutex = Mutex()
    private var initialized = false

    override suspend fun initialize() = withContext(Dispatchers.IO) {
        mutex.withLock { ensureInitialized() }
    }

    private suspend fun ensureInitialized() {
        if (!initialized) {
            mutableState.value = bootstrap()
            initialized = true
        }
    }

    private suspend fun bootstrap(): LibraryState {
        if (!legacyPrefs.getBoolean(MIGRATED, false)) {
            val old = try { PreferencesLibraryPersistence(legacyPrefs).load() } catch (_: Exception) { null }
            val seed = old ?: demoLibrary().copy(darkTheme = false)
            val seedTracks = (seed.playlists.flatMap { it.trackIds } + seed.favorites).distinct()
                .mapNotNull { id -> tracks.track(id)?.let { id to it } }.toMap()
            database.withTransaction {
                seed.playlists.forEach { playlist ->
                    dao.seedPlaylist(PlaylistEntity(playlist.id, playlist.name, playlist.description, playlist.cover, playlist.coverImageUri))
                    playlist.trackIds.distinct().forEach { id ->
                        seedTracks[id]?.let { dao.upsertTrack(it.asEntity()); dao.addLink(PlaylistTrackEntity(playlist.id, id)) }
                    }
                }
                seed.favorites.forEach { id -> seedTracks[id]?.let { dao.upsertTrack(it.asEntity()); dao.addFavorite(FavoriteTrackEntity(id)) } }
            }
            try {
                if (preferences.getDarkTheme() == null) preferences.setDarkTheme(seed.darkTheme)
                preferences.setRecentTracks(seed.history)
            } catch (e: IOException) {
                android.util.Log.w("RoomLibraryRepository", "Unable to migrate user preferences", e)
            }
            // This marker also ensures users who delete every playlist do not get reseeded.
            check(legacyPrefs.edit().putBoolean(MIGRATED, true).commit()) { "Unable to mark library migration complete" }
        }
        return readState()
    }

    private suspend fun readState(): LibraryState {
        val links = dao.playlistTracks().groupBy { it.playlistId }
        val playlists = dao.playlists().map { p -> Playlist(p.playlistId, p.name, p.description,
            links[p.playlistId].orEmpty().map { it.trackId }, p.coverSeed, p.coverImageUri) }
        return LibraryState(playlists, dao.favoriteIds().toSet(), preferences.getRecentTracks(), preferences.getDarkTheme() ?: false)
    }

    private suspend fun <T> write(action: suspend () -> T): T = withContext(Dispatchers.IO) {
        mutex.withLock {
            ensureInitialized()
            withContext(NonCancellable) {
                val result = database.withTransaction { action() }
                mutableState.value = readState()
                result
            }
        }
    }

    override suspend fun toggleFavorite(id: Long) {
        val track = tracks.track(id)
        write {
            if (id in mutableState.value.favorites) dao.removeFavorite(id)
            else track?.let { dao.upsertTrack(it.asEntity()); dao.addFavorite(FavoriteTrackEntity(id)) }
        }
    }
    override suspend fun rememberTrack(id: Long) {
        val track = tracks.track(id)
        write {
            track?.let { dao.upsertTrack(it.asEntity()) }
            preferences.setRecentTracks((listOf(id) + mutableState.value.history.filterNot { it == id }).take(10))
        }
    }
    override suspend fun clearHistory() { write { preferences.setRecentTracks(emptyList()) } }
    override suspend fun setDarkTheme(dark: Boolean) { write { preferences.setDarkTheme(dark) } }

    override suspend fun savePlaylist(id: Long?, name: String, description: String): Long {
        require(name.isNotBlank())
        return write {
            val existing = dao.playlists().find { it.playlistId == id }
            if (existing == null) dao.insertPlaylist(PlaylistEntity(name = name.trim(), description = description.trim()))
            else { dao.updatePlaylist(existing.copy(name = name.trim(), description = description.trim())); existing.playlistId }
        }
    }
    override suspend fun deletePlaylist(id: Long) { write { dao.deletePlaylist(id) } }
    override suspend fun addTrack(playlistId: Long, trackId: Long): Boolean {
        val track = tracks.track(trackId) ?: return false
        return write {
            // Explicitly reject duplicates and missing playlists/tracks.
            if (dao.playlists().none { it.playlistId == playlistId }) false
            else {
                dao.upsertTrack(track.asEntity())
                dao.addLink(PlaylistTrackEntity(playlistId, trackId)) != -1L
            }
        }
    }
    override suspend fun removeTrack(playlistId: Long, trackId: Long) { write { dao.removeLink(playlistId, trackId) } }
    override suspend fun updatePlaylistCover(id: Long, uri: String?) { write { dao.updatePlaylistCover(id, uri) } }

    companion object { private const val MIGRATED = "library_room_migrated_v1" }
}
