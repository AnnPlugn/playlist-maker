package ru.yandex.practicum.playlistmaker.data

import kotlinx.coroutines.flow.Flow
import ru.yandex.practicum.playlistmaker.data.preferences.SearchHistoryPreferences
import ru.yandex.practicum.playlistmaker.domain.SearchHistoryRepository

class SearchHistoryRepositoryImpl(private val preferences: SearchHistoryPreferences) : SearchHistoryRepository {
    override val entries: Flow<List<String>> = preferences.entries
    override suspend fun addEntry(word: String) = preferences.addEntry(word)
    override suspend fun getEntries(): List<String> = preferences.getEntries()
    override suspend fun clear() = preferences.clear()
}
