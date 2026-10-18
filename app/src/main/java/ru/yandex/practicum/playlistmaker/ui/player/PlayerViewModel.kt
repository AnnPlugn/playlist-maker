package ru.yandex.practicum.playlistmaker.ui.player
import androidx.lifecycle.ViewModel
import ru.yandex.practicum.playlistmaker.domain.PlaybackController
class PlayerViewModel(private val player: PlaybackController) : ViewModel() {
    val state=player.state
    fun prepare(track: ru.yandex.practicum.playlistmaker.domain.Track)=player.prepare(track)
    fun toggle()=player.toggle()
    fun pause()=player.pause()
    fun seek(position: Int)=player.seek(position)
    override fun onCleared() { player.release() }
}
