package ru.yandex.practicum.playlistmaker.ui.settings
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import ru.yandex.practicum.playlistmaker.R
import ru.yandex.practicum.playlistmaker.ui.components.Page
object ExternalActions {
    fun share(text: String, title: String) = Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text)
    }, title)
    fun email(address: String, subject: String, body: String) = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:" + Uri.encode(address) + "?subject=" + Uri.encode(subject) + "&body=" + Uri.encode(body))
        putExtra(Intent.EXTRA_EMAIL, arrayOf(address)); putExtra(Intent.EXTRA_SUBJECT, subject); putExtra(Intent.EXTRA_TEXT, body)
    }
    fun browser(url: String) = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    fun launch(context: Context, intent: Intent, fallback: String) {
        try { context.startActivity(intent) } catch (_: ActivityNotFoundException) { Toast.makeText(context, fallback, Toast.LENGTH_SHORT).show() }
    }
}
@Composable
fun SettingsScreen(back: () -> Unit, dark: Boolean = false, onTheme: (Boolean) -> Unit = {}) {
    val context = LocalContext.current
    val email = stringResource(R.string.support_email); val subject = stringResource(R.string.email_subject)
    val body = stringResource(R.string.email_body); val url = stringResource(R.string.agreement_url)
    val share = stringResource(R.string.share_text); val title = stringResource(R.string.share_app)
    val fallback = stringResource(R.string.no_handler)
    Page(stringResource(R.string.settings), back) { padding ->
        Column(Modifier.padding(padding)) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.dark_theme), Modifier.weight(1f)); Switch(dark, onCheckedChange = onTheme)
            }
            SettingsRow(title, Icons.Default.Share) { ExternalActions.launch(context, ExternalActions.share(share,title),fallback) }
            SettingsRow(stringResource(R.string.contact_developer), Icons.Default.Email) { ExternalActions.launch(context,ExternalActions.email(email,subject,body),fallback) }
            SettingsRow(stringResource(R.string.agreement), Icons.AutoMirrored.Filled.KeyboardArrowRight) { ExternalActions.launch(context,ExternalActions.browser(url),fallback) }
        }
    }
}
@Composable
private fun SettingsRow(title: String, icon: ImageVector, click: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = click).padding(16.dp,20.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title,Modifier.weight(1f)); Icon(icon,null,tint=MaterialTheme.colorScheme.outline)
    }
}
