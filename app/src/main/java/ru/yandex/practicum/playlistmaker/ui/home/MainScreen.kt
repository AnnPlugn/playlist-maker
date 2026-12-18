package ru.yandex.practicum.playlistmaker.ui.home
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.yandex.practicum.playlistmaker.R
import ru.yandex.practicum.playlistmaker.ui.theme.PlaylistBlue
@Composable
fun MainScreen(search: () -> Unit, playlists: () -> Unit, favorites: () -> Unit, settings: () -> Unit) {
    Column(Modifier.fillMaxSize().background(PlaylistBlue).statusBarsPadding()) {
        Text(stringResource(R.string.app_name), color = Color.White, fontSize = 22.sp, modifier = Modifier.padding(16.dp))
        Surface(Modifier.fillMaxSize(), shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)) {
            Column(Modifier.padding(top = 8.dp).navigationBarsPadding()) {
                val rows = listOf(Triple(R.string.search, Icons.Default.Search, search),
                    Triple(R.string.playlists, Icons.Default.LibraryMusic, playlists),
                    Triple(R.string.favorites, Icons.Default.FavoriteBorder, favorites),
                    Triple(R.string.settings, Icons.Default.Settings, settings))
                rows.forEach { (title, icon, click) ->
                    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).clickable(role = Role.Button, onClick = click).padding(24.dp,16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(icon, null, Modifier.size(24.dp)); Spacer(Modifier.width(8.dp))
                        Text(stringResource(title), Modifier.weight(1f), fontSize = 22.sp)
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        }
    }
}
