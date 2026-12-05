package app.svitlograf.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.svitlograf.sharedui.resources.Res
import app.svitlograf.sharedui.resources.sb_check
import app.svitlograf.sharedui.resources.sb_map
import app.svitlograf.sharedui.resources.sb_remove
import app.svitlograf.ui.theme.SvitlografTheme
import org.jetbrains.compose.resources.stringResource

/**
 * "Pick on map", "Check" and, when the address has a channel ([canRemove]), "Remove" in the error
 * colour. The buttons wrap onto a second line when they don't fit, and grow with the font, so no
 * label is cut off.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChannelButtons(
    canRemove: Boolean,
    onPickOnMap: () -> Unit,
    onCheck: () -> Unit,
    onRemove: () -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .padding(top = 6.dp)
            .fillMaxWidth(),
    ) {
        FilledTonalButton(
            onClick = onPickOnMap,
            modifier = Modifier.heightIn(min = 48.dp),
        ) { Text(stringResource(Res.string.sb_map)) }

        TextButton(
            onClick = onCheck,
            modifier = Modifier.heightIn(min = 48.dp),
        ) { Text(stringResource(Res.string.sb_check)) }

        if (canRemove) {
            TextButton(
                onClick = onRemove,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
                modifier = Modifier.heightIn(min = 48.dp),
            ) { Text(stringResource(Res.string.sb_remove)) }
        }
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Preview(name = "Narrow", widthDp = 300)
@Composable
private fun ChannelButtonsWithChannelPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            ChannelButtons(canRemove = true, onPickOnMap = {}, onCheck = {}, onRemove = {})
        }
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun ChannelButtonsWithoutChannelPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            ChannelButtons(canRemove = false, onPickOnMap = {}, onCheck = {}, onRemove = {})
        }
    }
}
