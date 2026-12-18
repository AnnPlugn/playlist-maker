package ru.yandex.practicum.playlistmaker.ui.library

import androidx.lifecycle.ViewModel
import ru.yandex.practicum.playlistmaker.domain.PlaylistsRepository

class PlaylistViewModel(private val playlistsRepository: PlaylistsRepository, playlistId: Long) : ViewModel() {
    val playlist = playlistsRepository.getPlaylist(playlistId)
}
