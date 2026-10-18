package ru.yandex.practicum.playlistmaker.ui.navigation
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import ru.yandex.practicum.playlistmaker.R
import ru.yandex.practicum.playlistmaker.ui.components.Page
import ru.yandex.practicum.playlistmaker.ui.home.MainScreen
import ru.yandex.practicum.playlistmaker.ui.search.SearchScreen
import ru.yandex.practicum.playlistmaker.ui.settings.SettingsScreen
enum class Screen { MAIN, SEARCH, SETTINGS, PLAYLISTS, FAVORITES }
@Composable
fun PlaylistHost(navController: NavHostController) {
    fun go(screen: Screen) { navController.navigate(screen.name) { launchSingleTop = true } }
    val back: () -> Unit = { navController.popBackStack() }
    NavHost(navController, startDestination=Screen.MAIN.name) {
        composable(Screen.MAIN.name) { MainScreen({go(Screen.SEARCH)},{go(Screen.PLAYLISTS)},{go(Screen.FAVORITES)},{go(Screen.SETTINGS)}) }
        composable(Screen.SEARCH.name) { SearchScreen(back) }
        composable(Screen.SETTINGS.name) { SettingsScreen(back) }
        composable(Screen.PLAYLISTS.name) { Page(stringResource(R.string.playlists),back) { Text(stringResource(R.string.soon), Modifier.padding(it)) } }
        composable(Screen.FAVORITES.name) { Page(stringResource(R.string.favorites),back) { Text(stringResource(R.string.soon), Modifier.padding(it)) } }
    }
}
