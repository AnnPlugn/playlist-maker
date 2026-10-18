package ru.yandex.practicum.playlistmaker.ui.library
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.yandex.practicum.playlistmaker.R
import ru.yandex.practicum.playlistmaker.domain.*
import ru.yandex.practicum.playlistmaker.ui.components.*
import ru.yandex.practicum.playlistmaker.ui.settings.ExternalActions
@Composable
fun PlaylistScreen(playlist: Playlist?, tracks: List<Track>, back: () -> Unit, edit: () -> Unit, delete: () -> Unit, remove: (Long) -> Unit, open: (Long) -> Unit) {
    var confirm by rememberSaveable {mutableStateOf(false)}
    var menu by remember {mutableStateOf(false)}
    val context=LocalContext.current
    val shareTitle=stringResource(R.string.share_playlist)
    val fallback=stringResource(R.string.no_handler)
    val share=if(playlist!=null) stringResource(R.string.playlist_shared_header,playlist.name,playlist.description,tracks.size)+"\n\n"+tracks.mapIndexed { index, track -> context.getString(R.string.shared_track_line,index+1,track.artistName,track.trackName,track.trackTime) }.joinToString("\n") else ""
    Page(stringResource(R.string.playlists),back,actions={if(playlist!=null) {
        IconButton(onClick={menu=true}) {Icon(Icons.Default.MoreVert,stringResource(R.string.more))}
        DropdownMenu(menu,{menu=false}) {
            DropdownMenuItem(text={Text(stringResource(R.string.edit))},onClick={menu=false;edit()})
            DropdownMenuItem(text={Text(stringResource(R.string.delete))},onClick={menu=false;confirm=true})
        }
    }}) { padding ->
        if(playlist==null) Text(stringResource(R.string.playlist_missing),Modifier.padding(padding).padding(24.dp))
        else LazyColumn(Modifier.padding(padding)) {
            item {Column(Modifier.fillMaxWidth().padding(16.dp)) {
                val cover=tracks.firstOrNull()
                if(cover!=null) Artwork(cover,Modifier.fillMaxWidth().height(220.dp)) else Cover(playlist.cover,Modifier.fillMaxWidth().height(220.dp))
                Text(playlist.name,Modifier.padding(top=20.dp),style=MaterialTheme.typography.headlineMedium)
                if(playlist.description.isNotBlank()) Text(playlist.description,Modifier.padding(top=8.dp),color=MaterialTheme.colorScheme.onSurfaceVariant)
                Text(stringResource(R.string.playlist_summary,stringResource(R.string.track_count,tracks.size),stringResource(R.string.duration_total,tracks.sumOf {it.durationMillis}/60000)),Modifier.padding(vertical=12.dp))
                OutlinedButton(onClick={ExternalActions.launch(context,ExternalActions.share(share,shareTitle),fallback)}) {Icon(Icons.Default.Share,null); Spacer(Modifier.width(8.dp));Text(shareTitle)}
            }}
            if(tracks.isEmpty()) item {Text(stringResource(R.string.empty_playlist),Modifier.padding(24.dp))}
            items(tracks,key={it.id}) { track -> TrackListItem(track,{open(track.id)},trailing={IconButton(onClick={remove(track.id)}) {Icon(Icons.Default.RemoveCircleOutline,stringResource(R.string.remove_track))}}) }
        }
    }
    if(confirm && playlist!=null) AlertDialog(onDismissRequest={confirm=false},title={Text(stringResource(R.string.delete_playlist))},text={Text(stringResource(R.string.delete_playlist_body,playlist.name))},
        confirmButton={TextButton(onClick={confirm=false;delete()}) {Text(stringResource(R.string.delete))}},dismissButton={TextButton(onClick={confirm=false}) {Text(stringResource(R.string.cancel))}})
}
@Composable
fun EditPlaylistScreen(playlist: Playlist?, back: () -> Unit, save: (String,String) -> Unit) {
    var name by rememberSaveable(playlist?.id) {mutableStateOf(playlist?.name ?: "")}
    var description by rememberSaveable(playlist?.id) {mutableStateOf(playlist?.description ?: "")}
    Page(stringResource(if(playlist==null) R.string.new_playlist else R.string.edit_playlist),back) { padding ->
        Column(Modifier.padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
            Cover(playlist?.cover ?: 0,Modifier.fillMaxWidth().height(160.dp))
            OutlinedTextField(name,{name=it.take(100)},label={Text(stringResource(R.string.playlist_name))},singleLine=true,modifier=Modifier.fillMaxWidth())
            OutlinedTextField(description,{description=it.take(500)},label={Text(stringResource(R.string.playlist_description))},minLines=2,maxLines=4,modifier=Modifier.fillMaxWidth())
            Button(onClick={save(name,description)},enabled=name.isNotBlank(),modifier=Modifier.fillMaxWidth()) {Text(stringResource(R.string.save))}
        }
    }
}
