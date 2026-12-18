package ru.yandex.practicum.playlistmaker.ui.discovery
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import ru.yandex.practicum.playlistmaker.R
import ru.yandex.practicum.playlistmaker.ui.library.PlaylistDeleteDialog
import ru.yandex.practicum.playlistmaker.domain.*
import ru.yandex.practicum.playlistmaker.ui.components.*

@Composable private fun Heading(text: String) {Text(text,Modifier.padding(20.dp,16.dp),style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)}
@Composable
private fun CollectionCard(collection: MusicCollection, open: (Long)->Unit) {
    Column(Modifier.width(156.dp).clickable {open(collection.id)}.padding(4.dp)) {
        collection.tracks.firstOrNull()?.let {Artwork(it,Modifier.size(148.dp).then(if(collection.artist) Modifier.clip(CircleShape) else Modifier))}
        Text(collection.title,Modifier.padding(top=10.dp),maxLines=1,overflow=TextOverflow.Ellipsis,fontWeight=FontWeight.Bold)
        Text(if(collection.artist) "Исполнитель" else "Фан-плейлист · демо",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
@Composable
fun DiscoveryHome(catalog: List<Track>, state: LibraryState, search: ()->Unit, playlists: ()->Unit, favorites: ()->Unit, settings: ()->Unit, course: ()->Unit, openTrack: (Long)->Unit, openCollection: (Long)->Unit, browse: () -> Unit = {}) {
    val discovery=remember(catalog) {Discovery(catalog)}
    val recent = remember(state.history, catalog) {
        state.history.mapNotNull { id -> catalog.find { it.id == id } }
            .ifEmpty { catalog.filterIndexed { i, _ -> i % 10 == 0 }.take(8) }
    }
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding().testTag("discovery_home"),contentPadding=PaddingValues(bottom=24.dp)) {
        item {Row(Modifier.fillMaxWidth().padding(20.dp,12.dp),verticalAlignment=Alignment.CenterVertically) {
            Surface(Modifier.size(40.dp),shape=CircleShape,color=MaterialTheme.colorScheme.primary) {Box(contentAlignment=Alignment.Center) {Text("P",color=MaterialTheme.colorScheme.onPrimary,fontWeight=FontWeight.Black)}}
            Text("Playlist Maker",Modifier.weight(1f).padding(start=12.dp),style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
            IconButton(settings) {Icon(Icons.Default.Settings,"Настройки")}
        }}
        item {Row(Modifier.padding(horizontal=20.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            FilterChip(true,search,{Text("Музыка")});FilterChip(false,playlists,{Text("Плейлисты")});FilterChip(false,favorites,{Text("Избранное")})
        }}
        item {Column(Modifier.padding(20.dp,12.dp).fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF245B40),Color(0xFF172B22)))).padding(20.dp)) {
            Text("ТВОЯ НОВАЯ ВОЛНА",color=Color(0xFF9CE9B8),style=MaterialTheme.typography.labelMedium)
            Text("Твоя музыка.\nТвой ритм.",Modifier.padding(vertical=12.dp),style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Black,color=Color.White)
            Text("200 треков · 21 исполнитель",color=Color(0xFFD4E3D8),style=MaterialTheme.typography.bodyMedium)
            Button(search,Modifier.padding(top=18.dp)) {Icon(Icons.Default.Search,null);Spacer(Modifier.width(8.dp));Text("Поиск")}
        }}
        item {CollectionCarousel("Собрано для тебя",discovery.fans,"fan_carousel",openCollection)}
        item {CollectionCarousel("Исполнители",discovery.artists,"artists_carousel",openCollection)}
        item {Heading(if(state.history.isEmpty()) "Начни с этих треков" else "Недавно слушали")}
        items(recent,key={it.id}) {TrackListItem(it,{openTrack(it.id)})}
        item {Row(Modifier.padding(horizontal=12.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            TextButton(browse) {Text("Подборки и фильтры")}
            TextButton(course) {Text("Учебный поиск")}
        }}
    }
}
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DiscoverySearch(catalog: List<Track>,state: LibraryState,back: ()->Unit,openTrack: (Long)->Unit,openCollection: (Long)->Unit,openOwn: (Long)->Unit, deleteOwn: (Long)->Unit) {
    var pendingDeletionId by rememberSaveable { mutableStateOf<Long?>(null) }
    val deleteLabel = stringResource(R.string.delete)
    var query by rememberSaveable {mutableStateOf("")}
    var scope by rememberSaveable {mutableStateOf(SearchScope.ALL)}
    val discovery=remember(catalog) {Discovery(catalog)}
    val results=remember(query,scope,state,catalog) {discovery.search(query,scope,state)}
    val focus=LocalFocusManager.current
    Page(stringResource(R.string.discovery_title),back) {padding -> Column(Modifier.padding(padding)) {
        OutlinedTextField(query,{query=it},Modifier.fillMaxWidth().padding(16.dp,4.dp).testTag("discovery_query"),
            placeholder={Text(stringResource(R.string.discovery_placeholder))},singleLine=true,shape=RoundedCornerShape(12.dp),
            leadingIcon={Icon(Icons.Default.Search,null)},trailingIcon={if(query.isNotEmpty()) IconButton({query=""}) {Icon(Icons.Default.Close,stringResource(R.string.clear_search))}},
            keyboardOptions=KeyboardOptions(imeAction=ImeAction.Search),keyboardActions=KeyboardActions(onSearch={focus.clearFocus()}))
        LazyRow(Modifier.testTag("discovery_scopes"),contentPadding=PaddingValues(horizontal=16.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            items(SearchScope.entries) {s->FilterChip(scope==s,{scope=s;focus.clearFocus()},{Text(s.label)},Modifier.testTag("scope_${s.name}"))}
        }
        LazyColumn(Modifier.weight(1f).testTag("discovery_results"),contentPadding=PaddingValues(bottom=20.dp)) {
            if(results.empty) item {Column(Modifier.fillMaxWidth().padding(32.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                Icon(Icons.Default.SearchOff,null,Modifier.size(48.dp));Text(stringResource(R.string.search_nothing),Modifier.padding(top=16.dp),style=MaterialTheme.typography.titleLarge)
                Text(stringResource(if(scope==SearchScope.LIKED) R.string.discovery_no_likes else R.string.discovery_try_other))
            }}
            if(results.artists.isNotEmpty()) {
                item {CollectionCarousel(stringResource(R.string.discovery_artists_count,results.artists.size),results.artists,"search_artists_carousel",openCollection)}
            }
            if(results.collections.isNotEmpty()) {
                item {Heading(stringResource(R.string.discovery_collections_count,results.collections.size))}
                items(results.collections,key={"collection${it.id}"}) {CollectionRow(it) {openCollection(it.id)}}
            }
            if(results.mine.isNotEmpty()) {
                item {Heading(stringResource(R.string.discovery_playlists_count,results.mine.size))}
                items(results.mine,key={"own${it.id}"}) {p->ListItem(headlineContent={Text(p.name)},supportingContent={Text(stringResource(R.string.discovery_own_playlist, p.trackIds.size))},leadingContent={Icon(Icons.Default.LibraryMusic,null)},modifier=Modifier.combinedClickable(onClick={openOwn(p.id)}, onLongClickLabel=deleteLabel, onLongClick={pendingDeletionId=p.id}))}
            }
            if(results.tracks.isNotEmpty()) {
                item {Heading(stringResource(if(scope==SearchScope.LIKED) R.string.discovery_liked_count else R.string.discovery_tracks_count, results.tracks.size))}
                items(results.tracks, key = { "track${it.id}" }) { t ->
                    TrackListItem(
                        track = t,
                        click = {
                            focus.clearFocus()
                            openTrack(t.id)
                        },
                        trailing = {
                            if (t.id in state.favorites) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = stringResource(R.string.discovery_is_liked),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    )
                }
            }
        }
    }}
    state.playlists.find { it.id == pendingDeletionId }?.let { playlist ->
        PlaylistDeleteDialog(playlist, { pendingDeletionId = null }, {
            pendingDeletionId = null
            deleteOwn(playlist.id)
        })
    }
}
@Composable private fun CollectionRow(c: MusicCollection,click: ()->Unit) {
    ListItem(headlineContent={Text(c.title,maxLines=1,overflow=TextOverflow.Ellipsis)},supportingContent={Text(c.subtitle,maxLines=2)},
        leadingContent={c.tracks.firstOrNull()?.let {Artwork(it,Modifier.size(56.dp))}},modifier=Modifier.clickable(onClick=click))
}
@Composable
fun CollectionScreen(collection: MusicCollection?,all: List<MusicCollection>,back: ()->Unit,openTrack: (Long)->Unit,openCollection: (Long)->Unit,save: suspend (MusicCollection)->Unit) {
    var saved by rememberSaveable(collection?.id) {mutableStateOf(false)}
    var saving by remember { mutableStateOf(false) }
    val saveScope = rememberCoroutineScope()
    Page(if(collection?.artist==true) "Исполнитель" else "Подборка",back) {padding ->
        LazyColumn(Modifier.padding(padding).testTag("collection_tracks"),contentPadding=PaddingValues(bottom=24.dp)) {
            if(collection==null) item {Text("Подборка не найдена")}
            else {
                item {Column(Modifier.fillMaxWidth().padding(20.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                    collection.tracks.firstOrNull()?.let {Artwork(it,Modifier.size(220.dp).then(if(collection.artist) Modifier.clip(CircleShape) else Modifier))}
                    Text(collection.title,Modifier.fillMaxWidth().padding(top=20.dp),style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.Black)
                    Text(collection.subtitle,Modifier.fillMaxWidth().padding(top=8.dp),color=MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${collection.tracks.size} треков",Modifier.fillMaxWidth().padding(top=8.dp))
                    Button({saving=true; saveScope.launch { try { save(collection); saved=true } finally { saving=false } }},Modifier.fillMaxWidth().padding(top=16.dp),enabled=!saved && !saving) {Icon(if(saved) Icons.Default.Check else Icons.Default.LibraryAdd,null);Spacer(Modifier.width(8.dp));Text(if(saved) "Добавлено в медиатеку" else "Сохранить плейлист")}
                }}
                items(collection.tracks,key={it.id}) {t->TrackListItem(t,{openTrack(t.id)})}
                if(collection.artist) {
                    item {Heading("В фан-плейлистах")}
                    items(all.filter {!it.artist && it.tracks.any {t->t.artistGroup==collection.title}},key={"related${it.id}"}) {CollectionRow(it) {openCollection(it.id)}}
                }
            }
        }
    }
}

/** Touch swipes remain native; explicit controls also work with an emulator mouse. */
@Composable
private fun CollectionCarousel(title: String, collections: List<MusicCollection>, tag: String, open: (Long)->Unit) {
    val list=rememberLazyListState()
    val scope=rememberCoroutineScope()
    Column(Modifier.fillMaxWidth().testTag(tag)) {
        Row(Modifier.fillMaxWidth().padding(start=20.dp,end=8.dp,top=8.dp,bottom=8.dp),verticalAlignment=Alignment.CenterVertically) {
            Text(title,Modifier.weight(1f),style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
            IconButton(onClick={scope.launch {list.animateScrollToItem((list.firstVisibleItemIndex-1).coerceAtLeast(0))}},
                enabled=list.canScrollBackward && !list.isScrollInProgress,modifier=Modifier.testTag("${tag}_previous")) {
                Icon(Icons.Default.ChevronLeft,"$title: назад")
            }
            IconButton(onClick={scope.launch {list.animateScrollToItem((list.firstVisibleItemIndex+1).coerceAtMost(collections.lastIndex))}},
                enabled=list.canScrollForward && !list.isScrollInProgress,modifier=Modifier.testTag("${tag}_next")) {
                Icon(Icons.Default.ChevronRight,"$title: вперёд")
            }
        }
        LazyRow(Modifier.fillMaxWidth().testTag("${tag}_list"),state=list,
            contentPadding=PaddingValues(horizontal=16.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            items(collections,key={it.id}) {CollectionCard(it,open)}
        }
    }
}
