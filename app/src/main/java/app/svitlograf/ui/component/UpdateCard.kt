package app.svitlograf.ui.component

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.svitlograf.R
import app.svitlograf.localization.AppLanguage
import app.svitlograf.model.Release
import app.svitlograf.ui.preview.PreviewFakes
import app.svitlograf.ui.theme.SvitlografTheme

/**
 * Announces an available [update] with its release notes and an install button that shows the
 * download progress.
 */
@Composable
fun UpdateCard(update: Release, downloading: Boolean, progress: Int, onInstall: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val language = AppLanguage.ofTexts(LocalLocale.current.platformLocale).tag
    val notes = update.notes(language).orEmpty()

    SegCard(color = colors.primaryContainer, modifier = Modifier.padding(top = 16.dp)) {
        Text(
            stringResource(R.string.update_title, update.versionName),
            style = MaterialTheme.typography.titleMedium,
            color = colors.onPrimaryContainer,
        )

        if (notes.isNotBlank()) {
            Text(
                notes,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onPrimaryContainer,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        if (downloading) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            )
        }

        Button(
            onClick = onInstall,
            enabled = !downloading,
            modifier = Modifier.padding(top = 12.dp)
        ) {
            Text(
                if (downloading) stringResource(R.string.update_downloading, progress)
                else stringResource(R.string.update_install),
            )
        }
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun UpdateCardIdlePreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            UpdateCard(PreviewFakes.release, downloading = false, progress = 0) {}
        }
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun UpdateCardDownloadingPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            UpdateCard(PreviewFakes.release, downloading = true, progress = 42) {}
        }
    }
}
