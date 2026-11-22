package ru.yandex.practicum.playlistmaker.domain

data class Track(val id: Long, val trackName: String, val artistName: String, val durationMillis: Long,
    val trackTime: String, val album: String, val year: String, val genre: String, val previewUrl: String = "", val artworkUrl: String = "",
    val sourceUrl: String = "", val artistGroup: String = artistName)
data class Playlist(val id: Long, val name: String, val description: String, val trackIds: List<Long>, val cover: Int = 0, val coverImageUri: String? = null)
data class LibraryState(val playlists: List<Playlist>, val favorites: Set<Long> = emptySet(),
    val history: List<Long> = emptyList(), val darkTheme: Boolean = false)
