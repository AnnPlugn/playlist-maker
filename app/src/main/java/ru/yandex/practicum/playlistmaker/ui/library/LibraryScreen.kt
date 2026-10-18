package ru.yandex.practicum.playlistmaker.ui.library
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.yandex.practicum.playlistmaker.R
import ru.yandex.practicum.playlistmaker.domain.*
import ru.yandex.practicum.playlistmaker.ui.components.*
@Composable
fun LibraryScreen(state: LibraryState, favorites: List<Track>, selected: Int, onTab: (Int) -> Unit, back: () -> Unit,
    create: () -> Unit, openPlaylist: (Long) -> Unit, openTrack: (Long) -> Unit, catalog: List<Track> = emptyList()) {
    Page(stringResource(R.string.library),back) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            TabRow(selectedTabIndex=selected) {
                Tab(selected==0,{onTab(0)},text={Text(stringResource(R.string.favorite_tracks))})
                Tab(selected==1,{onTab(1)},text={Text(stringResource(R.string.playlists))})
            }
            if(selected==0) {
                if(favorites.isEmpty()) Box(Modifier.fillMaxSize().padding(24.dp),contentAlignment=Alignment.Center) {Text(stringResource(R.string.empty_favorites))}
                else LazyColumn {items(favorites,key={it.id}) {TrackListItem(it,{openTrack(it.id)})}}
            } else {
                Button(onClick=create,modifier=Modifier.align(Alignment.CenterHorizontally).padding(16.dp)) {Text(stringResource(R.string.new_playlist))}
                if(state.playlists.isEmpty()) Text(stringResource(R.string.empty_playlists),Modifier.padding(24.dp))
                LazyVerticalGrid(modifier=Modifier.testTag("playlist_grid"),columns=GridCells.Fixed(2),contentPadding=PaddingValues(16.dp),horizontalArrangement=Arrangement.spacedBy(12.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) {
                    items(state.playlists,key={it.id}) { playlist ->
                        Column(Modifier.clickable {openPlaylist(playlist.id)}) {
                            val cover=catalog.find {it.id==playlist.trackIds.firstOrNull()}
                            if(cover!=null) Artwork(cover,Modifier.fillMaxWidth().aspectRatio(1f)) else Cover(playlist.cover,Modifier.fillMaxWidth().aspectRatio(1f))
                            Text(playlist.name,maxLines=2,overflow=TextOverflow.Ellipsis,modifier=Modifier.padding(top=8.dp),style=MaterialTheme.typography.titleSmall)
                            Text(stringResource(R.string.track_count,playlist.trackIds.size),style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
