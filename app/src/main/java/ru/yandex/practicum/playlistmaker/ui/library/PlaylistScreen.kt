package ru.yandex.practicum.playlistmaker.ui.library
import androidx.compose.foundation.layout.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import android.net.Uri
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
                if(playlist.coverImageUri != null) AsyncImage(model=playlist.coverImageUri,contentDescription=stringResource(R.string.playlist_cover),contentScale=ContentScale.Crop,modifier=Modifier.fillMaxWidth().height(220.dp))
                else if(cover!=null) Artwork(cover,Modifier.fillMaxWidth().height(220.dp)) else Cover(playlist.cover,Modifier.fillMaxWidth().height(220.dp))
                Text(playlist.name,Modifier.padding(top=20.dp),style=MaterialTheme.typography.headlineMedium)
                if(playlist.description.isNotBlank()) Text(playlist.description,Modifier.padding(top=8.dp),color=MaterialTheme.colorScheme.onSurfaceVariant)
                Text(stringResource(R.string.playlist_summary,stringResource(R.string.track_count,tracks.size),stringResource(R.string.duration_total,tracks.sumOf {it.durationMillis}/60000)),Modifier.padding(vertical=12.dp))
                OutlinedButton(onClick={ExternalActions.launch(context,ExternalActions.share(share,shareTitle),fallback)}) {Icon(Icons.Default.Share,null); Spacer(Modifier.width(8.dp));Text(shareTitle)}
            }}
            if(tracks.isEmpty()) item {Text(stringResource(R.string.empty_playlist),Modifier.padding(24.dp))}
            items(tracks,key={it.id}) { track -> TrackListItem(track,{open(track.id)},trailing={IconButton(onClick={remove(track.id)}) {Icon(Icons.Default.RemoveCircleOutline,stringResource(R.string.remove_track))}}) }
        }
    }
    if (confirm && playlist != null) PlaylistDeleteDialog(playlist, { confirm = false }, { confirm = false; delete() })
}

@Composable
internal fun PlaylistDeleteDialog(playlist: Playlist, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.delete_playlist)) },
        text = { Text(stringResource(R.string.delete_playlist_body, playlist.name)) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.delete)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}
/** Copies the selected picture into app-private storage: URI remains valid after reboot. */
private fun copyCover(context: android.content.Context, uri: Uri): String? = try {
    val directory = File(context.filesDir, "playlist_covers").apply { mkdirs() }
    val destination = File.createTempFile("cover_", ".img", directory)
    try {
        context.contentResolver.openInputStream(uri)?.use { input ->
            destination.outputStream().use { output -> input.copyTo(output) }
        } ?: throw java.io.IOException("Image unavailable")
        Uri.fromFile(destination).toString()
    } catch (e: Exception) {
        destination.delete()
        throw e
    }
} catch (_: Exception) { null }

/** Never remove arbitrary files or the currently saved cover when discarding a draft. */
private fun deleteDraftCover(context: android.content.Context, cover: String?, savedCover: String?) {
    if (cover == null || cover == savedCover) return
    val uri = Uri.parse(cover)
    if (uri.scheme != "file") return
    val path = uri.path ?: return
    try {
        val directory = File(context.filesDir, "playlist_covers").canonicalFile
        val file = File(path).canonicalFile
        if (file.parentFile == directory && file.name.startsWith("cover_")) file.delete()
    } catch (e: java.io.IOException) {
        android.util.Log.w("PlaylistCover", "Unable to delete draft cover", e)
    }
}

@Composable
fun EditPlaylistScreen(playlist: Playlist?, back: () -> Unit, save: suspend (String, String, String?) -> Unit) {
    var name by rememberSaveable(playlist?.id) { mutableStateOf(playlist?.name ?: "") }
    var description by rememberSaveable(playlist?.id) { mutableStateOf(playlist?.description ?: "") }
    var coverUri by rememberSaveable(playlist?.id) { mutableStateOf(playlist?.coverImageUri) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    val originalCover = playlist?.coverImageUri
    val discard: () -> Unit = {
        if (!busy) {
            busy = true
            val draft = coverUri
            scope.launch {
                withContext(Dispatchers.IO + NonCancellable) { deleteDraftCover(context, draft, originalCover) }
                back()
            }
        }
    }
    BackHandler(onBack = discard)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { selected ->
            busy = true
            scope.launch {
                var imported: String? = null
                var adopted = false
                try {
                    withContext(Dispatchers.IO) { imported = copyCover(context, selected) }
                    if (imported != null) {
                        val previous = coverUri
                        coverUri = imported
                        adopted = true
                        withContext(Dispatchers.IO + NonCancellable) { deleteDraftCover(context, previous, originalCover) }
                    }
                } finally {
                    if (!adopted) withContext(Dispatchers.IO + NonCancellable) { deleteDraftCover(context, imported, originalCover) }
                    busy = false
                }
            }
        }
    }
    Page(stringResource(if (playlist == null) R.string.new_playlist else R.string.edit_playlist), discard) { padding ->
        Column(Modifier.padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(Modifier.fillMaxWidth().height(205.dp), contentAlignment = Alignment.Center) {
                if (coverUri != null) AsyncImage(model = coverUri, contentDescription = stringResource(R.string.playlist_cover),
                    modifier = Modifier.size(205.dp), contentScale = ContentScale.Crop)
                else Cover(playlist?.cover ?: 0, Modifier.size(205.dp))
            }
            OutlinedButton(onClick = { picker.launch("image/*") }, enabled = !busy, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.add_cover))
            }
            OutlinedTextField(name, { name = it.take(100) }, label = { Text(stringResource(R.string.playlist_name)) },
                singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(description, { description = it.take(500) }, label = { Text(stringResource(R.string.playlist_description)) },
                minLines = 2, maxLines = 4, modifier = Modifier.fillMaxWidth())
            Button(onClick = {
                busy = true
                scope.launch {
                    try {
                        val selectedCover = coverUri
                        withContext(NonCancellable) {
                            save(name, description, selectedCover)
                            if (selectedCover != originalCover) withContext(Dispatchers.IO) {
                                deleteDraftCover(context, originalCover, selectedCover)
                            }
                        }
                        ensureActive()
                        back()
                    } finally { busy = false }
                }
            }, enabled = name.isNotBlank() && !busy, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.save))
            }
        }
    }
}
