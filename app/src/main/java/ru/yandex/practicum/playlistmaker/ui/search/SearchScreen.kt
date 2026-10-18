package ru.yandex.practicum.playlistmaker.ui.search
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.yandex.practicum.playlistmaker.R
import ru.yandex.practicum.playlistmaker.domain.Track
import ru.yandex.practicum.playlistmaker.ui.components.*
@Composable
fun SearchScreen(back: () -> Unit, vm: SearchViewModel, catalog: List<Track>, history: List<Track>, clearHistory: () -> Unit, openTrack: (Long) -> Unit) {
    val query by vm.query.collectAsStateWithLifecycle()
    val state by vm.searchScreenState.collectAsStateWithLifecycle()
    val focus=LocalFocusManager.current
    val search={ vm.searchTracks(); focus.clearFocus() }
    Page(stringResource(R.string.search),back) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            TextField(query,vm::updateQuery,placeholder={Text(stringResource(R.string.search))},singleLine=true,
                modifier=Modifier.fillMaxWidth().padding(16.dp,8.dp).testTag("search_input"),
                leadingIcon={IconButton(onClick=search) {Icon(Icons.Default.Search,stringResource(R.string.search_action))}},
                trailingIcon={if(query.isNotEmpty()) IconButton(onClick={vm.clearSearch();focus.clearFocus()}) {Icon(Icons.Default.Clear,stringResource(R.string.clear_search))}},
                keyboardOptions=KeyboardOptions(imeAction=ImeAction.Search),keyboardActions=KeyboardActions(onSearch={search()}))
            when(val result=state) {
                SearchState.Searching -> Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center) {CircularProgressIndicator(Modifier.testTag("search_loading"))}
                SearchState.Fail -> Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center) {Column(horizontalAlignment=Alignment.CenterHorizontally) {Text(stringResource(R.string.search_error));TextButton(onClick=search) {Text(stringResource(R.string.retry))}}}
                is SearchState.Success -> if(result.foundList.isEmpty()) Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center) {Text(stringResource(R.string.search_nothing))} else LazyColumn {items(result.foundList,key={it.id}) {TrackListItem(it,{openTrack(it.id)})}}
                SearchState.Initial -> LazyColumn {
                    item {Text(stringResource(R.string.search_initial),Modifier.padding(16.dp,8.dp),style=MaterialTheme.typography.titleMedium)}
                    item {Text(stringResource(R.string.search_offline),Modifier.padding(16.dp),style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)}
                    if(history.isNotEmpty()) {
                        item {Row(Modifier.padding(horizontal=16.dp),verticalAlignment=Alignment.CenterVertically) {Text(stringResource(R.string.history),Modifier.weight(1f));TextButton(onClick=clearHistory) {Text(stringResource(R.string.clear_history))}}}
                        items(history,key={"history-${it.id}"}) {TrackListItem(it,{openTrack(it.id)})}
                    }
                    item {Text(stringResource(R.string.demo_catalog),Modifier.padding(16.dp),style=MaterialTheme.typography.titleMedium)}
                    items(catalog,key={it.id}) {TrackListItem(it,{openTrack(it.id)})}
                }
            }
        }
    }
}
