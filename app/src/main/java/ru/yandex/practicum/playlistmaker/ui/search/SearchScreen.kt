package ru.yandex.practicum.playlistmaker.ui.search

import androidx.compose.foundation.clickable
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
    val queryHistory by vm.historyTerms.collectAsStateWithLifecycle(initialValue = emptyList())
    val focus = LocalFocusManager.current
    val search: () -> Unit = { vm.searchTracks(); focus.clearFocus() }
    Page(stringResource(R.string.search), back) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            TextField(query, vm::updateQuery, placeholder = { Text(stringResource(R.string.search)) }, singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).testTag("search_input"),
                leadingIcon = { IconButton(onClick = search) { Icon(Icons.Default.Search, stringResource(R.string.search_action)) } },
                trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { vm.clearSearch(); focus.clearFocus() }) {
                    Icon(Icons.Default.Clear, stringResource(R.string.clear_search))
                } },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { search() }))
            when (val result = state) {
                SearchState.Searching -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.testTag("search_loading"))
                }
                SearchState.Fail -> SearchPlaceholder(
                    message = stringResource(R.string.search_error), error = true,
                    retry = search
                )
                is SearchState.Success -> if (result.foundList.isEmpty()) {
                    SearchPlaceholder(stringResource(R.string.search_nothing), error = false)
                } else LazyColumn {
                    items(result.foundList, key = { it.id }) { TrackListItem(it, { openTrack(it.id) }) }
                }
                SearchState.Initial -> LazyColumn {
                    if (queryHistory.isNotEmpty()) {
                        item { Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.search_history), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                            TextButton(onClick = vm::clearHistory) { Text(stringResource(R.string.clear_history)) }
                        } }
                        items(queryHistory, key = { "term-$it" }) { term ->
                            Row(Modifier.fillMaxWidth().clickable { vm.updateQuery(term); search() }.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.History, null); Spacer(Modifier.width(12.dp)); Text(term)
                            }
                        }
                    }
                    if (history.isNotEmpty()) {
                        item { Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.history), Modifier.weight(1f))
                            TextButton(onClick = clearHistory) { Text(stringResource(R.string.clear_history)) }
                        } }
                        items(history, key = { "played-${it.id}" }) { TrackListItem(it, { openTrack(it.id) }) }
                    }
                    if (query.isBlank()) {
                        item { Text(stringResource(R.string.search_initial), Modifier.padding(16.dp, 8.dp), style = MaterialTheme.typography.titleMedium) }
                        item { Text(stringResource(R.string.catalog_hint), Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        item { Text(stringResource(R.string.demo_catalog), Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium) }
                        items(catalog, key = { "catalog-${it.id}" }) { TrackListItem(it, { openTrack(it.id) }) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchPlaceholder(message: String, error: Boolean, retry: (() -> Unit)? = null) {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Icon(if (error) Icons.Default.CloudOff else Icons.Default.SearchOff, null,
                Modifier.size(80.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(message, style = MaterialTheme.typography.titleMedium)
            if (error && retry != null) Button(onClick = retry) { Text(stringResource(R.string.refresh)) }
        }
    }
}
