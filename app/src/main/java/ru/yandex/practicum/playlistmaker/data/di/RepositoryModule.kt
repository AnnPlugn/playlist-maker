package ru.yandex.practicum.playlistmaker.data.di
import android.content.Context
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import ru.yandex.practicum.playlistmaker.data.*
import ru.yandex.practicum.playlistmaker.domain.*
val repositoryModule = module {
    single { Storage() }
    single<NetworkClient> { LocalNetworkClient(get()) }
    single<TracksRepository> { TracksRepositoryImpl(get()) }
    single<LibraryPersistence> { PreferencesLibraryPersistence(androidContext().getSharedPreferences("music_library",Context.MODE_PRIVATE)) }
    single<LibraryRepository> { LibraryRepositoryImpl(get()) }
    factory<PlaybackController> { PreviewPlaybackController(androidContext()) }
}
