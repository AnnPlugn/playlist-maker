package ru.yandex.practicum.playlistmaker.ui.di
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import ru.yandex.practicum.playlistmaker.ui.search.SearchViewModel
import ru.yandex.practicum.playlistmaker.ui.library.LibraryViewModel
import ru.yandex.practicum.playlistmaker.ui.library.PlaylistViewModel
import ru.yandex.practicum.playlistmaker.ui.player.PlayerViewModel
val viewModelModule = module {
    viewModel { SearchViewModel(get(),get(),get()) }
    viewModel { LibraryViewModel(get(),get()) }
    viewModel { (id: Long) -> PlaylistViewModel(get(), id) }
    viewModel { PlayerViewModel(get()) }
}
