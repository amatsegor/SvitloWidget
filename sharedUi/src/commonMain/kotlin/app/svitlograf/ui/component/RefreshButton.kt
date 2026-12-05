package app.svitlograf.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.svitlograf.sharedui.resources.Res
import app.svitlograf.sharedui.resources.ic_sync
import app.svitlograf.sharedui.resources.refresh_now
import app.svitlograf.ui.theme.SvitlografTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** The full-width "Refresh now" button with the sync icon. */
@Composable
fun RefreshButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick,
        modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Icon(
            painterResource(Res.drawable.ic_sync),
            null,
            Modifier.size(ButtonDefaults.IconSize)
        )
        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
        Text(stringResource(Res.string.refresh_now))
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun RefreshButtonDefaultPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            RefreshButton(onClick = {})
        }
    }
}
