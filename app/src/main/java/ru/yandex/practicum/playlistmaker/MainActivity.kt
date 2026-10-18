package ru.yandex.practicum.playlistmaker
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import ru.yandex.practicum.playlistmaker.ui.navigation.PlaylistHost
import ru.yandex.practicum.playlistmaker.ui.theme.PlaylistTheme
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { PlaylistTheme { PlaylistHost(rememberNavController()) } }
    }
}
