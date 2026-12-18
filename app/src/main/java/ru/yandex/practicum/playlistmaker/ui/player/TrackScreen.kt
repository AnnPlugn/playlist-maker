package ru.yandex.practicum.playlistmaker.ui.player
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import ru.yandex.practicum.playlistmaker.R
import ru.yandex.practicum.playlistmaker.domain.*
import ru.yandex.practicum.playlistmaker.ui.components.*
import java.util.Locale
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackScreen(track: Track?, state: LibraryState, vm: PlayerViewModel, back: () -> Unit, favorite: () -> Unit, add: suspend (Long) -> Boolean) {
    LaunchedEffect(track?.id) { track?.let(vm::prepare) }
    val player by vm.state.collectAsStateWithLifecycle()
    var choose by remember {mutableStateOf(false)}
    val snackbar=remember {SnackbarHostState()}; val scope=rememberCoroutineScope()
    val added=stringResource(R.string.added); val duplicate=stringResource(R.string.already_added)
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {vm.pause()}
    DisposableEffect(vm) {onDispose {vm.pause()}}
    Page(stringResource(R.string.track_details),back) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            if(track==null) Text(stringResource(R.string.track_missing),Modifier.padding(24.dp))
            else Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                Artwork(track,Modifier.size(200.dp))
                Text(track.trackName,Modifier.fillMaxWidth().padding(top=20.dp),style=MaterialTheme.typography.titleLarge)
                Text(track.artistName,Modifier.fillMaxWidth().padding(top=8.dp),style=MaterialTheme.typography.bodyLarge)
                Text(if(track.previewUrl.isBlank()) "Архив учебного демо · аудио отсутствует" else stringResource(if(player.failed) R.string.player_error else R.string.preview_note),Modifier.padding(vertical=16.dp),style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
                if(player.loading) CircularProgressIndicator(Modifier.size(24.dp))
                StoreLink(track)
                Row(Modifier.fillMaxWidth().padding(top=4.dp),horizontalArrangement=Arrangement.SpaceEvenly,verticalAlignment=Alignment.CenterVertically) {
                    FilledTonalIconButton(onClick={choose=true},modifier=Modifier.size(48.dp)) {Icon(Icons.Default.PlaylistAdd,stringResource(R.string.add_to_playlist))}
                    FilledIconButton(onClick=vm::toggle,enabled=track.previewUrl.isNotEmpty() && (player.ready || player.failed),modifier=Modifier.size(72.dp)) {Icon(if(player.failed) Icons.Default.Refresh else if(player.playing) Icons.Default.Pause else Icons.Default.PlayArrow,stringResource(if(player.playing) R.string.pause else R.string.play),Modifier.size(40.dp))}
                    val liked=track.id in state.favorites
                    FilledTonalIconButton(onClick=favorite,modifier=Modifier.size(48.dp)) {Icon(if(liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,stringResource(if(liked) R.string.remove_favorite else R.string.add_favorite))}
                }
                val seekLabel=stringResource(R.string.seek)
                Slider(modifier=Modifier.semantics {contentDescription=seekLabel},value=player.position.toFloat().coerceIn(0f,player.duration.toFloat()),onValueChange={vm.seek(it.toInt())},valueRange=0f..player.duration.toFloat().coerceAtLeast(1f),enabled=player.ready)
                Text(stringResource(R.string.playback_position,String.format(Locale.ROOT,"%02d:%02d",player.position/60000,player.position/1000%60),String.format(Locale.ROOT,"%02d:%02d",player.duration/60000,player.duration/1000%60)),style=MaterialTheme.typography.bodySmall)
                val rows=listOf(R.string.duration to track.trackTime,R.string.album to track.album,R.string.year to track.year,R.string.genre to track.genre)
                rows.forEach { (label,value) -> Row(Modifier.fillMaxWidth().padding(vertical=6.dp)) {Text(stringResource(label),Modifier.weight(1f),color=MaterialTheme.colorScheme.onSurfaceVariant);Text(value)} }
            }
            SnackbarHost(snackbar,Modifier.align(Alignment.BottomCenter))
        }
    }
    if (choose) {
        ModalBottomSheet(onDismissRequest = { choose = false }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
            Text(stringResource(R.string.choose_playlist), Modifier.padding(horizontal = 24.dp, vertical = 12.dp), style = MaterialTheme.typography.titleLarge)
            if (state.playlists.isEmpty()) Text(stringResource(R.string.empty_playlists), Modifier.padding(24.dp))
            state.playlists.forEach { playlist ->
                ListItem(headlineContent = { Text(playlist.name) },
                    supportingContent = { Text(stringResource(R.string.track_count, playlist.trackIds.size)) },
                    modifier = Modifier.fillMaxWidth().clickable {
                        choose = false
                        scope.launch {
                            val ok = add(playlist.id)
                            snackbar.showSnackbar(if(ok) added else duplicate)
                        }
                    })
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
