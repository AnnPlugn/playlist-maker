package ru.yandex.practicum.playlistmaker.ui.search
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.yandex.practicum.playlistmaker.R
import ru.yandex.practicum.playlistmaker.ui.components.Page
@Composable
fun SearchScreen(back: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    Page(stringResource(R.string.search),back) { padding ->
        TextField(value=query,onValueChange={query=it},singleLine=true,
            placeholder={Text(stringResource(R.string.search))},
            leadingIcon={IconButton(onClick={}) { Icon(Icons.Default.Search,stringResource(R.string.search_action)) }},
            trailingIcon={if(query.isNotEmpty()) IconButton(onClick={query=""}) { Icon(Icons.Default.Clear,stringResource(R.string.clear_search)) }},
            modifier=Modifier.padding(padding).padding(16.dp).fillMaxWidth())
    }
}
