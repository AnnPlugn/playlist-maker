package ru.yandex.practicum.playlistmaker.data.database

import androidx.room.*
import ru.yandex.practicum.playlistmaker.domain.Track
import java.util.Locale

@Entity(tableName = "tracks")
data class TrackEntity(
    @PrimaryKey val trackId: Long,
    val trackName: String,
    val artistName: String,
    val trackTimeMillis: Long,
    val album: String,
    val year: String,
    val genre: String,
    val previewUrl: String,
    val artworkUrl100: String,
    val sourceUrl: String,
    val artistGroup: String
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val playlistId: Long = 0,
    val name: String,
    val description: String,
    val coverSeed: Int = 0,
    val coverImageUri: String? = null
)

/** A track can belong to many playlists and each playlist can contain many tracks. */
@Entity(
    tableName = "playlist_tracks",
    primaryKeys = ["playlistId", "trackId"],
    indices = [Index("trackId")],
    foreignKeys = [
        ForeignKey(entity = PlaylistEntity::class, parentColumns = ["playlistId"], childColumns = ["playlistId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = TrackEntity::class, parentColumns = ["trackId"], childColumns = ["trackId"], onDelete = ForeignKey.CASCADE)
    ]
)
data class PlaylistTrackEntity(val playlistId: Long, val trackId: Long)

@Entity(
    tableName = "favorite_tracks",
    foreignKeys = [ForeignKey(entity = TrackEntity::class, parentColumns = ["trackId"], childColumns = ["trackId"], onDelete = ForeignKey.CASCADE)]
)
data class FavoriteTrackEntity(@PrimaryKey val trackId: Long)

@Dao
interface LibraryDao {
    @Query("SELECT * FROM playlists ORDER BY playlistId")
    suspend fun playlists(): List<PlaylistEntity>

    @Query("SELECT * FROM playlist_tracks ORDER BY playlistId, trackId")
    suspend fun playlistTracks(): List<PlaylistTrackEntity>

    @Query("SELECT trackId FROM favorite_tracks ORDER BY trackId")
    suspend fun favoriteIds(): List<Long>

    @Query("SELECT * FROM tracks WHERE trackId = :id LIMIT 1")
    suspend fun track(id: Long): TrackEntity?

    @Upsert
    suspend fun upsertTrack(entity: TrackEntity)

    @Upsert
    suspend fun seedPlaylist(entity: PlaylistEntity)

    @Insert
    suspend fun insertPlaylist(entity: PlaylistEntity): Long

    @Update
    suspend fun updatePlaylist(entity: PlaylistEntity)

    @Query("UPDATE playlists SET coverImageUri = :uri WHERE playlistId = :id")
    suspend fun updatePlaylistCover(id: Long, uri: String?)

    @Query("DELETE FROM playlists WHERE playlistId = :id")
    suspend fun deletePlaylist(id: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addLink(link: PlaylistTrackEntity): Long

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId AND trackId = :trackId")
    suspend fun removeLink(playlistId: Long, trackId: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addFavorite(entity: FavoriteTrackEntity)

    @Query("DELETE FROM favorite_tracks WHERE trackId = :id")
    suspend fun removeFavorite(id: Long)
}

@Database(entities = [TrackEntity::class, PlaylistEntity::class, PlaylistTrackEntity::class, FavoriteTrackEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun libraryDao(): LibraryDao
}

fun Track.asEntity() = TrackEntity(id, trackName, artistName, durationMillis.coerceAtLeast(0), album, year, genre, previewUrl, artworkUrl, sourceUrl, artistGroup)
fun TrackEntity.asDomain(): Track {
    val seconds = trackTimeMillis.coerceAtLeast(0) / 1000
    return Track(trackId, trackName, artistName, trackTimeMillis,
        String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60),
        album, year, genre, previewUrl, artworkUrl100, sourceUrl, artistGroup)
}
