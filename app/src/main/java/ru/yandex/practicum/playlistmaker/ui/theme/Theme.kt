package ru.yandex.practicum.playlistmaker.ui.theme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
val PlaylistBlue = Color(0xFF1DB954)
@Composable
fun PlaylistTheme(dark: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) darkColorScheme(
        primary=Color(0xFF1ED760),onPrimary=Color(0xFF062410),background=Color(0xFF101010),
        surface=Color(0xFF121212),surfaceContainer=Color(0xFF202020),surfaceContainerHigh=Color(0xFF292929),
        secondaryContainer=Color(0xFF244732),onSecondaryContainer=Color.White,
        onSurface=Color(0xFFF5F5F5),onSurfaceVariant=Color(0xFFB3B3B3)
    ) else lightColorScheme(primary=Color(0xFF147A37),background=Color(0xFFFAFAFA),surface=Color.White),content=content)
}
