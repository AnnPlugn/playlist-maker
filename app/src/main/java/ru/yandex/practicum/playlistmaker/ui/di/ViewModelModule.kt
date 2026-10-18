package ru.yandex.practicum.playlistmaker.ui.di
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import ru.yandex.practicum.playlistmaker.ui.search.SearchViewModel
import ru.yandex.practicum.playlistmaker.ui.library.LibraryViewModel
import ru.yandex.practicum.playlistmaker.ui.player.PlayerViewModel
val viewModelModule = module {
    viewModel { SearchViewModel(get(),get()) }
    viewModel { LibraryViewModel(get(),get()) }
    viewModel { PlayerViewModel(get()) }
}
