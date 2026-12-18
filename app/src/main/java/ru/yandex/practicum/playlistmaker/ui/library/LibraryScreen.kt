package ru.yandex.practicum.playlistmaker.ui.library
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import ru.yandex.practicum.playlistmaker.R
import ru.yandex.practicum.playlistmaker.domain.*
import ru.yandex.practicum.playlistmaker.ui.components.*
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibraryScreen(state: LibraryState, favorites: List<Track>, selected: Int, onTab: (Int) -> Unit, back: () -> Unit,
    create: () -> Unit, openPlaylist: (Long) -> Unit, openTrack: (Long) -> Unit, catalog: List<Track> = emptyList(), removeFavorite: (Long) -> Unit = {}, deletePlaylist: (Long) -> Unit = {}) {
    var pendingDeletionId by rememberSaveable { mutableStateOf<Long?>(null) }
    val pendingDeletion = state.playlists.find { it.id == pendingDeletionId }
    val deleteLabel = stringResource(R.string.delete)
    Page(stringResource(R.string.library),back) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            TabRow(selectedTabIndex=selected) {
                Tab(selected==0,{onTab(0)},text={Text(stringResource(R.string.favorite_tracks))})
                Tab(selected==1,{onTab(1)},text={Text(stringResource(R.string.playlists))})
            }
            if(selected==0) {
                if(favorites.isEmpty()) Box(Modifier.fillMaxSize().padding(24.dp),contentAlignment=Alignment.Center) {Text(stringResource(R.string.empty_favorites))}
                else LazyColumn {items(favorites,key={it.id}) { track -> TrackListItem(track,{openTrack(track.id)}, onLongClick={removeFavorite(track.id)}); HorizontalDivider(thickness=0.5.dp)}}
            } else {
                Box(Modifier.fillMaxSize()) {
                if(state.playlists.isEmpty()) Text(stringResource(R.string.empty_playlists),Modifier.align(Alignment.Center).padding(24.dp))
                LazyVerticalGrid(modifier=Modifier.fillMaxSize().testTag("playlist_grid"),columns=GridCells.Fixed(2),contentPadding=PaddingValues(start=16.dp,end=16.dp,top=16.dp,bottom=96.dp),horizontalArrangement=Arrangement.spacedBy(12.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) {
                    items(state.playlists,key={it.id}) { playlist ->
                        Column(Modifier.testTag("playlist_${playlist.id}").combinedClickable(
                            onClick = { openPlaylist(playlist.id) },
                            onLongClickLabel = deleteLabel,
                            onLongClick = { pendingDeletionId = playlist.id }
                        )) {
                            val cover=catalog.find {it.id==playlist.trackIds.firstOrNull()}
                            if(playlist.coverImageUri != null) AsyncImage(model=playlist.coverImageUri,contentDescription=playlist.name,contentScale=ContentScale.Crop,modifier=Modifier.fillMaxWidth().aspectRatio(1f))
                            else if(cover!=null) Artwork(cover,Modifier.fillMaxWidth().aspectRatio(1f)) else Cover(playlist.cover,Modifier.fillMaxWidth().aspectRatio(1f))
                            Text(playlist.name,maxLines=2,overflow=TextOverflow.Ellipsis,modifier=Modifier.padding(top=8.dp),style=MaterialTheme.typography.titleSmall)
                            Text(stringResource(R.string.track_count,playlist.trackIds.size),style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                FloatingActionButton(onClick=create,modifier=Modifier.align(Alignment.BottomEnd).padding(24.dp),shape=CircleShape) {
                    Icon(Icons.Default.Add,stringResource(R.string.new_playlist))
                }
                }
            }
        }
    }
    if (pendingDeletion != null) {
        PlaylistDeleteDialog(pendingDeletion, onDismiss = { pendingDeletionId = null }, onConfirm = {
            pendingDeletionId = null
            deletePlaylist(pendingDeletion.id)
        })
    }
}
