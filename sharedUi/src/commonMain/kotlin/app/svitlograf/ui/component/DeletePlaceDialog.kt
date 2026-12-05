package app.svitlograf.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.svitlograf.model.Place
import app.svitlograf.sharedui.resources.Res
import app.svitlograf.sharedui.resources.cancel
import app.svitlograf.sharedui.resources.delete
import app.svitlograf.sharedui.resources.delete_place_confirm
import app.svitlograf.ui.label
import app.svitlograf.ui.preview.PreviewFakes
import app.svitlograf.ui.theme.SvitlografTheme
import org.jetbrains.compose.resources.stringResource

/** Asks whether to delete the [place]. */
@Composable
fun DeletePlaceDialog(place: Place, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { Text(stringResource(Res.string.delete_place_confirm, place.label())) },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(Res.string.delete)) }
        },
    )
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun DeletePlaceDialogNamedPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            DeletePlaceDialog(PreviewFakes.workPlace, onDismiss = {}, onConfirm = {})
        }
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun DeletePlaceDialogUnnamedPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            DeletePlaceDialog(PreviewFakes.unnamedPlace, onDismiss = {}, onConfirm = {})
        }
    }
}
