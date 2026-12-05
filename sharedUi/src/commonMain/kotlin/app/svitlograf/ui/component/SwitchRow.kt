package app.svitlograf.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.svitlograf.sharedui.resources.Res
import app.svitlograf.sharedui.resources.notify_before
import app.svitlograf.sharedui.resources.notify_before_sub
import app.svitlograf.sharedui.resources.notify_changes
import app.svitlograf.sharedui.resources.notify_changes_sub
import app.svitlograf.ui.theme.SvitlografTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** A title and subtitle with a switch at the end. */
@Composable
fun SwitchRow(
    title: StringResource,
    subtitle: StringResource,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Text(
                stringResource(subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Switch(checked, onCheckedChange, Modifier.padding(start = 12.dp))
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun SwitchRowCheckedPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            SwitchRow(Res.string.notify_changes, Res.string.notify_changes_sub, checked = true) {}
        }
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun SwitchRowUncheckedPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            SwitchRow(Res.string.notify_before, Res.string.notify_before_sub, checked = false) {}
        }
    }
}
