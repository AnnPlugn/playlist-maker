package ru.yandex.practicum.playlistmaker.ui.navigation
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.*
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import ru.yandex.practicum.playlistmaker.R
import ru.yandex.practicum.playlistmaker.ui.discovery.*
import ru.yandex.practicum.playlistmaker.domain.Discovery
import ru.yandex.practicum.playlistmaker.ui.library.*
import ru.yandex.practicum.playlistmaker.ui.player.*
import ru.yandex.practicum.playlistmaker.ui.search.*
import ru.yandex.practicum.playlistmaker.ui.settings.SettingsScreen
enum class Screen { MAIN, DISCOVER, COLLECTION, SEARCH, SETTINGS, PLAYLISTS, FAVORITES, TRACK, PLAYLIST, EDIT }
@Composable
fun PlaylistHost(navController: NavHostController, library: LibraryViewModel) {
    val state by library.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val search: SearchViewModel=koinViewModel()
    val discovery=remember(library.catalog) {Discovery(library.catalog)}
    val entry by navController.currentBackStackEntryAsState()
    val route=entry?.destination?.route
    fun go(screen: Screen) { navController.navigate(screen.name) {launchSingleTop=true} }
    fun tab(screen: Screen) { navController.navigate(screen.name) {popUpTo(Screen.MAIN.name);launchSingleTop=true} }
    val back: () -> Unit={navController.popBackStack()}
    val openTrack: (Long) -> Unit={id -> library.opened(id);navController.navigate("${Screen.TRACK.name}/$id") {launchSingleTop=true}}
    val topRoutes=setOf(Screen.DISCOVER.name,Screen.SEARCH.name,Screen.PLAYLISTS.name,Screen.FAVORITES.name,Screen.SETTINGS.name)
    Scaffold(contentWindowInsets=WindowInsets(0),bottomBar={if(route in topRoutes) {
        NavigationBar {
            val tabs=listOf(Triple(Screen.SEARCH,R.string.search,Icons.Default.Search),Triple(Screen.PLAYLISTS,R.string.library,Icons.Default.LibraryMusic),Triple(Screen.SETTINGS,R.string.settings,Icons.Default.Settings))
            tabs.forEach { (screen,label,icon) -> NavigationBarItem(selected=route==screen.name || (screen==Screen.PLAYLISTS && route==Screen.FAVORITES.name),onClick={tab(screen)},icon={Icon(icon,null)},label={Text(stringResource(label))}) }
        }
    }}) { padding ->
        NavHost(navController,Screen.MAIN.name,Modifier.padding(padding).consumeWindowInsets(padding)) {
            composable(Screen.MAIN.name) {DiscoveryHome(library.catalog,state,{go(Screen.SEARCH)},{go(Screen.PLAYLISTS)},{go(Screen.FAVORITES)},{go(Screen.SETTINGS)},{go(Screen.SEARCH)},openTrack,{navController.navigate("COLLECTION/$it")},{go(Screen.DISCOVER)})}
            composable(Screen.DISCOVER.name) {DiscoverySearch(library.catalog,state,back,openTrack,{navController.navigate("COLLECTION/$it")},{navController.navigate("PLAYLIST/$it")},library::requestDelete)}
            composable("COLLECTION/{id}",arguments=listOf(navArgument("id") {type=NavType.LongType})) {stack ->
                CollectionScreen(discovery.collections.find {it.id==stack.arguments!!.getLong("id")},discovery.collections,back,openTrack,{navController.navigate("COLLECTION/$it")}) {c->
                    val id=library.save(null,c.title,c.subtitle);c.tracks.forEach {library.add(id,it.id)}
                }
            }
            composable(Screen.SEARCH.name) {SearchScreen(back,search,library.catalog,library.tracks(state.history),library::clearHistory,openTrack)}
            composable(Screen.SETTINGS.name) {SettingsScreen(back,state.darkTheme,library::theme)}
            listOf(Screen.PLAYLISTS,Screen.FAVORITES).forEach { screen -> composable(screen.name) {
                LibraryScreen(state,library.tracks(state.favorites),if(screen==Screen.FAVORITES) 0 else 1,
                    {tab(if(it==0) Screen.FAVORITES else Screen.PLAYLISTS)},back,
                    {navController.navigate("${Screen.EDIT.name}/0")},
                    {navController.navigate("${Screen.PLAYLIST.name}/$it")},openTrack,library.catalog,library::favorite, library::requestDelete)
            }}
            composable("${Screen.TRACK.name}/{id}",arguments=listOf(navArgument("id") {type=NavType.LongType})) {stack ->
                val id=stack.arguments!!.getLong("id")
                val player: PlayerViewModel=koinViewModel()
                TrackScreen(library.track(id),state,player,back,{library.favorite(id)},{library.add(it,id)})
            }
            composable("${Screen.PLAYLIST.name}/{id}",arguments=listOf(navArgument("id") {type=NavType.LongType})) {stack ->
                val id=stack.arguments!!.getLong("id")
                val playlistVm: PlaylistViewModel = koinViewModel(parameters = { parametersOf(id) })
                val playlist by playlistVm.playlist.collectAsStateWithLifecycle(initialValue = null)
                PlaylistScreen(playlist,library.tracks(playlist?.trackIds ?: emptyList()),back,
                    {navController.navigate("${Screen.EDIT.name}/$id")},
                    {scope.launch { library.delete(id); back() }},{library.remove(id,it)},openTrack)
            }
            composable("${Screen.EDIT.name}/{id}",arguments=listOf(navArgument("id") {type=NavType.LongType})) {stack ->
                val id=stack.arguments!!.getLong("id")
                EditPlaylistScreen(state.playlists.find {it.id==id},back) {name,description,coverUri -> val savedId=library.save(id.takeIf {it!=0L},name,description); if(coverUri!=null) library.cover(savedId,coverUri)}
            }
        }
    }
}
