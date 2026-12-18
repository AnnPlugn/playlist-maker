package ru.yandex.practicum.playlistmaker
import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*
import ru.yandex.practicum.playlistmaker.domain.*
import ru.yandex.practicum.playlistmaker.ui.search.*
@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    private val dispatcher=StandardTestDispatcher()
    @Before fun setUp() {Dispatchers.setMain(dispatcher)}
    @After fun tearDown() {Dispatchers.resetMain()}
    private fun repo(search: suspend (String) -> List<Track>)=object: TracksRepository {
        override fun allTracks()=emptyList<Track>()
        override suspend fun searchTracksContains(expression: String)=search(expression)
    }
    @Test fun initialLoadingSuccessAndEmptyResults()=runTest(dispatcher) {
        val vm=SearchViewModel(repo {delay(3000);emptyList()},SavedStateHandle())
        assertEquals(SearchState.Initial,vm.searchScreenState.value)
        vm.updateQuery("  beatles  ");vm.searchTracks()
        assertEquals(SearchState.Searching,vm.searchScreenState.value)
        advanceUntilIdle()
        assertEquals(SearchState.Success(emptyList()),vm.searchScreenState.value)
    }
    @Test fun failuresAreShownAndRetryWorks()=runTest(dispatcher) {
        var fail=true
        val vm=SearchViewModel(repo {if(fail) throw java.io.IOException("offline") else emptyList()},SavedStateHandle())
        vm.updateQuery("song");vm.searchTracks();advanceUntilIdle()
        assertEquals(SearchState.Fail,vm.searchScreenState.value)
        fail=false;vm.searchTracks();advanceUntilIdle()
        assertTrue(vm.searchScreenState.value is SearchState.Success)
    }
    @Test fun clearingCancelsSearchEvenWithUncooperativeRepository()=runTest(dispatcher) {
        val vm=SearchViewModel(repo {withContext(NonCancellable) {delay(3000)};emptyList()},SavedStateHandle())
        vm.updateQuery("song");vm.searchTracks();runCurrent();vm.clearSearch();advanceUntilIdle()
        assertEquals("",vm.query.value);assertEquals(SearchState.Initial,vm.searchScreenState.value)
    }
    @Test fun restoredQueryAutomaticallyRunsSearch()=runTest(dispatcher) {
        val calls=mutableListOf<String>()
        val vm=SearchViewModel(repo {calls.add(it);emptyList()},SavedStateHandle(mapOf("query" to "Beatles")))
        assertEquals(SearchState.Searching,vm.searchScreenState.value)
        advanceUntilIdle()
        assertEquals(listOf("Beatles"),calls)
        assertEquals(SearchState.Success(emptyList()),vm.searchScreenState.value)
        vm.updateQuery("   ");vm.searchTracks();advanceUntilIdle()
        assertEquals(listOf("Beatles"),calls)
        assertEquals(SearchState.Initial,vm.searchScreenState.value)
    }

    @Test fun historyWritesAndClearAreOrdered()=runTest(dispatcher) {
        val stored=kotlinx.coroutines.flow.MutableStateFlow<List<String>>(emptyList())
        val history=object: SearchHistoryRepository {
            override val entries = stored
            override suspend fun addEntry(word: String) {
                delay(100)
                stored.value=listOf(word)+stored.value
            }
            override suspend fun clear() { stored.value=emptyList() }
            override suspend fun getEntries()=stored.value
        }
        val vm=SearchViewModel(repo {emptyList()},SavedStateHandle(),history)
        vm.updateQuery("first");vm.searchTracks()
        vm.clearHistory()
        vm.updateQuery("second");vm.searchTracks()
        advanceUntilIdle()
        assertEquals(listOf("second"),stored.value)
    }
}
