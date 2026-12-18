package ru.yandex.practicum.playlistmaker.data.di
import android.content.Context
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import ru.yandex.practicum.playlistmaker.data.*
import ru.yandex.practicum.playlistmaker.domain.*
import androidx.room.Room
import ru.yandex.practicum.playlistmaker.data.database.AppDatabase
import ru.yandex.practicum.playlistmaker.data.preferences.*
val repositoryModule = module {
    single { Storage() }
    single { Room.databaseBuilder(androidContext(), AppDatabase::class.java, "playlist_maker.db").build() }
    single { get<AppDatabase>().libraryDao() }
    single { androidContext().playlistDataStore }
    single { SearchHistoryPreferences(get()) }
    single<SearchHistoryRepository> { SearchHistoryRepositoryImpl(get()) }
    single { UserPreferences(get()) }
    single<NetworkClient> { ITunesNetworkClient(get()) }
    single<TracksRepository> { TracksRepositoryImpl(get(), dao = get()) }
    single<LibraryRepository> {
        RoomLibraryRepository(get(), get(), androidContext().getSharedPreferences("music_library", Context.MODE_PRIVATE), get())
    }
    single<PlaylistsRepository> { PlaylistsRepositoryImpl(get()) }
    factory<PlaybackController> { PreviewPlaybackController(androidContext()) }
}
