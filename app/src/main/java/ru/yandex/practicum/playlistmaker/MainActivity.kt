package ru.yandex.practicum.playlistmaker

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.WHITE, android.graphics.Color.WHITE)
        )
        setContent {
            PlaylistTheme {
                HomeScreen(onItemClick = { title ->
                    Toast.makeText(this, getString(R.string.button_pressed, title), Toast.LENGTH_SHORT).show()
                })
            }
        }
    }
}

val PlaylistBlue = Color(0xFF4772E4)
val PlaylistBlack = Color(0xFF1A1B22)

@Composable
fun PlaylistTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = PlaylistBlue,
            background = Color.White,
            surface = Color.White,
            onSurface = PlaylistBlack
        ),
        content = content
    )
}

@Composable
private fun HomeScreen(onItemClick: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(PlaylistBlue).statusBarsPadding()
    ) {
        Box(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 16.dp), contentAlignment = Alignment.CenterStart) {
            Text(stringResource(R.string.app_name), color = Color.White, fontSize = 22.sp)
        }
        Surface(
            modifier = Modifier.fillMaxWidth().weight(1f),
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            color = Color.White
        ) {
            Column(Modifier.navigationBarsPadding().padding(top = 8.dp)) {
                MenuRow(stringResource(R.string.search), Icons.Default.Search, onItemClick)
                MenuRow(stringResource(R.string.playlists), Icons.Default.LibraryMusic, onItemClick)
                MenuRow(stringResource(R.string.favorites), Icons.Default.FavoriteBorder, onItemClick)
                MenuRow(stringResource(R.string.settings), Icons.Default.Settings, onItemClick)
            }
        }
    }
}

@Composable
private fun MenuRow(title: String, icon: ImageVector, onClick: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp)
            .clickable(role = Role.Button) { onClick(title) }
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(8.dp))
        Text(title, modifier = Modifier.weight(1f), fontSize = 22.sp)
        Spacer(Modifier.width(8.dp))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null,
            tint = Color(0xFFAEAFB4), modifier = Modifier.size(24.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun HomePreview() {
    PlaylistTheme { HomeScreen(onItemClick = {}) }
}
