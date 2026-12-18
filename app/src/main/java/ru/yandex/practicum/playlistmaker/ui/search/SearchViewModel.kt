package ru.yandex.practicum.playlistmaker.ui.search
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.channels.Channel
import java.io.IOException
import ru.yandex.practicum.playlistmaker.domain.SearchHistoryRepository
import ru.yandex.practicum.playlistmaker.domain.*
sealed interface SearchState {
    data object Initial : SearchState
    data object Searching : SearchState
    data class Success(val foundList: List<Track>) : SearchState
    data object Fail : SearchState
}
class SearchViewModel(private val repository: TracksRepository, private val savedState: SavedStateHandle, private val history: SearchHistoryRepository? = null) : ViewModel() {
    val historyTerms: Flow<List<String>> = history?.entries ?: flowOf(emptyList())
    private val historyActions = Channel<suspend () -> Unit>(Channel.UNLIMITED)
    fun clearHistory() { historyActions.trySend { history?.clear() } }
    val query = savedState.getStateFlow("query","")
    private val state=MutableStateFlow<SearchState>(SearchState.Initial)
    val searchScreenState=state.asStateFlow()
    private var job: Job?=null
    private var debounce: Job?=null
    init {
        viewModelScope.launch {
            for (action in historyActions) {
                try { action() } catch (e: IOException) {
                    android.util.Log.w("SearchViewModel", "Unable to write search history", e)
                }
            }
        }
        if (query.value.isNotBlank()) performSearch(recordHistory = false)
    }

    fun updateQuery(value: String) {
        job?.cancel()
        debounce?.cancel()
        savedState["query"] = value
        state.value = SearchState.Initial
        if (value.isNotBlank()) {
            debounce = viewModelScope.launch { delay(650); performSearch() }
        }
    }
    fun clearSearch() = updateQuery("")
    fun searchTracks() {
        debounce?.cancel()
        performSearch()
    }
    private fun performSearch(recordHistory: Boolean = true) {
        val expression=query.value.trim()
        job?.cancel()
        if(expression.isEmpty()) {state.value=SearchState.Initial; return}
        state.value=SearchState.Searching
        if (recordHistory) historyActions.trySend { history?.addEntry(expression) }
        job=viewModelScope.launch {
            try { val results=repository.searchTracksContains(expression); ensureActive(); state.value=SearchState.Success(results) }
            catch(e: CancellationException) {throw e}
            catch(_: Exception) {state.value=SearchState.Fail}
        }
    }
}
