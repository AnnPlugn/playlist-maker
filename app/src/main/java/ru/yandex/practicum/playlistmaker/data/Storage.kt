package ru.yandex.practicum.playlistmaker.data

data class TrackDto(val id: Long, val trackName: String, val artistName: String, val trackTimeMillis: Long,
    val album: String, val year: String, val genre: String, val previewUrl: String = "",
    val artworkUrl: String = "", val sourceUrl: String = "", val artistGroup: String = artistName)
class Storage {
    val tracksDto = realCatalog()
    // Retain references in previously saved teaching playlists without mixing them into discovery.
    val legacyTracks = listOf(
        TrackDto(1,"Yesterday (Remastered 2009)","The Beatles",125000,"Help!","1965","Rock"),
        TrackDto(2,"Here Comes The Sun","The Beatles",187000,"Abbey Road","1969","Rock"),
        TrackDto(3,"No Reply","The Beatles",152000,"Beatles for Sale","1964","Rock"),
        TrackDto(4,"Let It Be","The Beatles",243000,"Let It Be","1970","Rock"),
        TrackDto(5,"Girl","The Beatles",138000,"Rubber Soul","1965","Rock"),
        TrackDto(6,"Michelle","The Beatles",167000,"Rubber Soul","1965","Rock"),
        TrackDto(7,"Eleanor Rigby","The Beatles",198000,"Revolver","1966","Rock"),
        TrackDto(8,"Come Together","The Beatles",259000,"Abbey Road","1969","Rock"),
        TrackDto(9,"Night Drive","Demo Ensemble",192000,"City Lights","2026","Electronic"),
        TrackDto(10,"Morning Coffee","Demo Ensemble",216000,"Quiet Hours","2026","Lo-fi"),
        TrackDto(11,"Ocean Breeze","Demo Ensemble",184000,"Quiet Hours","2026","Ambient"),
        TrackDto(12,"City Lights","Demo Ensemble",201000,"City Lights","2026","Electronic"),
        TrackDto(13,"Тихий вечер","Демо-квартет",176000,"Моменты","2026","Instrumental"),
        TrackDto(14,"Новый день","Демо-квартет",204000,"Моменты","2026","Instrumental")
    )
}
