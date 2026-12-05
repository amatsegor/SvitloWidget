package app.svitlograf.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.svitlograf.model.Place
import app.svitlograf.sharedui.resources.Res
import app.svitlograf.sharedui.resources.add_widget
import app.svitlograf.sharedui.resources.delete_place
import app.svitlograf.sharedui.resources.ic_add
import app.svitlograf.ui.preview.PreviewFakes
import app.svitlograf.ui.theme.SvitlografTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * "Add widget" and, when [showDelete], "Delete place" side by side at half width each.
 * Deleting asks to confirm first; [onDelete] runs only after the user agrees to delete the [place].
 */
@Composable
fun PlaceButtons(place: Place, showDelete: Boolean, onAddWidget: () -> Unit, onDelete: () -> Unit) {
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    Row(
        Modifier
            .padding(top = 8.dp)
            .fillMaxWidth()
    ) {
        FilledTonalButton(
            onAddWidget,
            Modifier
                .weight(1f)
                .height(52.dp)
                .padding(end = 6.dp)
        ) {
            Icon(
                painterResource(Res.drawable.ic_add),
                null,
                Modifier.size(ButtonDefaults.IconSize)
            )
            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
            Text(stringResource(Res.string.add_widget))
        }

        if (showDelete) {
            TextButton(
                onClick = { confirmDelete = true },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .padding(start = 6.dp),
            ) { Text(stringResource(Res.string.delete_place)) }
        } else {
            // Keeps "Add widget" at half width, as the old INVISIBLE button did.
            Spacer(Modifier.weight(1f))
        }
    }

    if (confirmDelete) {
        DeletePlaceDialog(
            place,
            onDismiss = { confirmDelete = false },
            onConfirm = {
                confirmDelete = false
                onDelete()
            },
        )
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun PlaceButtonsWithDeletePreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            PlaceButtons(
                PreviewFakes.workPlace,
                showDelete = true,
                onAddWidget = {},
                onDelete = {}
            )
        }
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun PlaceButtonsAddOnlyPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            PlaceButtons(
                PreviewFakes.workPlace,
                showDelete = false,
                onAddWidget = {},
                onDelete = {}
            )
        }
    }
}
