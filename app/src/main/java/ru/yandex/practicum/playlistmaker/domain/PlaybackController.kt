package ru.yandex.practicum.playlistmaker.domain
import kotlinx.coroutines.flow.StateFlow
data class PlaybackState(val playing: Boolean=false,val position: Int=0,val duration: Int=30000,val failed: Boolean=false, val loading: Boolean=false, val ready: Boolean=false)
interface PlaybackController {
    val state: StateFlow<PlaybackState>
    fun prepare(track: Track)
    fun toggle()
    fun pause()
    fun seek(position: Int)
    fun release()
}
