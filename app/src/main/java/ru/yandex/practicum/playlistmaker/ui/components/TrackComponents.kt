package ru.yandex.practicum.playlistmaker.ui.components
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ru.yandex.practicum.playlistmaker.R
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.yandex.practicum.playlistmaker.domain.Track
private val colors=listOf(Color(0xFF8D72E1),Color(0xFF218CA6),Color(0xFFB36C42),Color(0xFF4B7C68))
@Composable
fun Cover(seed: Int, modifier: Modifier=Modifier) {
    val color=colors[Math.floorMod(seed,colors.size)]
    Box(modifier.clip(RoundedCornerShape(12.dp)).background(Brush.linearGradient(listOf(color,color.copy(alpha=.55f),Color(0xFF202534)))),contentAlignment=Alignment.Center) {
        Icon(Icons.Default.MusicNote,null,Modifier.fillMaxSize(.45f),tint=Color.White.copy(alpha=.9f))
    }
}
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TrackListItem(track: Track, click: () -> Unit, trailing: (@Composable () -> Unit)?=null, onLongClick: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().combinedClickable(onClick=click, onLongClick=onLongClick).padding(16.dp,8.dp),verticalAlignment=Alignment.CenterVertically) {
        Artwork(track,Modifier.size(52.dp)); Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(track.trackName,maxLines=1,overflow=TextOverflow.Ellipsis,style=MaterialTheme.typography.bodyLarge)
            Text(stringResource(R.string.track_subtitle,track.artistName,track.trackTime),maxLines=1,overflow=TextOverflow.Ellipsis,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if(trailing!=null) trailing() else Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight,null,tint=MaterialTheme.colorScheme.outline)
    }
}

@Composable
fun Artwork(track: Track, modifier: Modifier=Modifier) {
    Box(modifier.clip(RoundedCornerShape(8.dp))) {
        Cover(track.id.toInt(),Modifier.matchParentSize())
        if(track.artworkUrl.isNotEmpty()) coil.compose.AsyncImage(model=track.artworkUrl,
            contentDescription=null,contentScale=androidx.compose.ui.layout.ContentScale.Crop,modifier=Modifier.matchParentSize())
    }
}
@Composable
fun StoreLink(track: Track) {
    val context=androidx.compose.ui.platform.LocalContext.current
    if(track.sourceUrl.isNotEmpty()) TextButton(onClick={
        try {context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse(track.sourceUrl)))}
        catch(_: android.content.ActivityNotFoundException) {android.widget.Toast.makeText(context,"Не найден браузер",android.widget.Toast.LENGTH_SHORT).show()}
    }) {Text("Слушать в Apple Music ↗")}
}
