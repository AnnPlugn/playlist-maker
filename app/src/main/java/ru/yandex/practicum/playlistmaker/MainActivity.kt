package ru.yandex.practicum.playlistmaker
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import org.koin.androidx.viewmodel.ext.android.viewModel
import ru.yandex.practicum.playlistmaker.ui.library.LibraryViewModel
import ru.yandex.practicum.playlistmaker.ui.navigation.PlaylistHost
import ru.yandex.practicum.playlistmaker.ui.theme.PlaylistTheme
class MainActivity : ComponentActivity() {
    private val library: LibraryViewModel by viewModel()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by library.state.collectAsStateWithLifecycle()
            SideEffect { enableEdgeToEdge(
                statusBarStyle=if(state.darkTheme) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT) else SystemBarStyle.light(android.graphics.Color.TRANSPARENT,android.graphics.Color.TRANSPARENT),
                navigationBarStyle=if(state.darkTheme) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT) else SystemBarStyle.light(android.graphics.Color.TRANSPARENT,android.graphics.Color.TRANSPARENT)
            ) }
            val ready by library.ready.collectAsStateWithLifecycle()
            val navController = rememberNavController()
            PlaylistTheme(state.darkTheme) {
                if (ready) PlaylistHost(navController, library)
                else Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            }
        }
    }
}
