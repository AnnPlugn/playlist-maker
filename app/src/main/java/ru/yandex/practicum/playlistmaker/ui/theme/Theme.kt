package ru.yandex.practicum.playlistmaker.ui.theme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
val PlaylistBlue = Color(0xFF4772E4)
@Composable
fun PlaylistTheme(dark: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary = Color(0xFFADC6FF)) else lightColorScheme(
        primary = PlaylistBlue, background = Color.White, surface = Color.White,
        onSurface = Color(0xFF1A1B22), surfaceContainer = Color(0xFFF4F5F7)
    ), content = content)
}
