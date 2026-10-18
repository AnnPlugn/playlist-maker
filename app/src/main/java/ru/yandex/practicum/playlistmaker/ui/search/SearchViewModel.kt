package ru.yandex.practicum.playlistmaker.ui.search
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.yandex.practicum.playlistmaker.domain.*
sealed interface SearchState {
    data object Initial : SearchState
    data object Searching : SearchState
    data class Success(val foundList: List<Track>) : SearchState
    data object Fail : SearchState
}
class SearchViewModel(private val repository: TracksRepository, private val savedState: SavedStateHandle) : ViewModel() {
    val query = savedState.getStateFlow("query","")
    private val state=MutableStateFlow<SearchState>(SearchState.Initial)
    val searchScreenState=state.asStateFlow()
    private var job: Job?=null
    fun updateQuery(value: String) {
        job?.cancel(); savedState["query"]=value; state.value=SearchState.Initial
    }
    fun clearSearch() = updateQuery("")
    fun searchTracks() {
        val expression=query.value.trim()
        job?.cancel()
        if(expression.isEmpty()) {state.value=SearchState.Initial; return}
        state.value=SearchState.Searching
        job=viewModelScope.launch {
            try { val results=repository.searchTracksContains(expression); ensureActive(); state.value=SearchState.Success(results) }
            catch(e: CancellationException) {throw e}
            catch(_: Exception) {state.value=SearchState.Fail}
        }
    }
}
