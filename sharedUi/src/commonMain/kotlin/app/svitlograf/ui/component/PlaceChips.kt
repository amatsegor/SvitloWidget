package app.svitlograf.ui.component

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.svitlograf.model.Place
import app.svitlograf.sharedui.resources.Res
import app.svitlograf.sharedui.resources.add_place
import app.svitlograf.sharedui.resources.ic_add
import app.svitlograf.sharedui.resources.ic_check
import app.svitlograf.ui.label
import app.svitlograf.ui.preview.PreviewFakes
import app.svitlograf.ui.theme.SvitlografTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * A scrollable row with a chip per place, the selected one checked, and an "Add place" chip while
 * [canAdd].
 */
@Composable
fun PlaceChips(
    places: List<Place>,
    selectedId: Int,
    canAdd: Boolean,
    onSelect: (placeId: Int) -> Unit,
    onAdd: () -> Unit,
) {
    val focusManager = LocalFocusManager.current

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .padding(top = 16.dp)
            .horizontalScroll(rememberScrollState()),
    ) {
        places.forEach { place ->
            val selected = place.id == selectedId

            FilterChip(
                selected = selected,
                onClick = {
                    if (!selected) {
                        // Saves the name field for the old address first.
                        focusManager.clearFocus()
                        onSelect(place.id)
                    }
                },
                label = { Text(place.label()) },
                leadingIcon = if (selected) {
                    {
                        Icon(
                            painterResource(Res.drawable.ic_check),
                            null,
                            Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                } else null,
            )
        }

        if (canAdd) {
            AssistChip(
                onClick = {
                    focusManager.clearFocus()
                    onAdd()
                },
                label = { Text(stringResource(Res.string.add_place)) },
                leadingIcon = {
                    Icon(
                        painterResource(Res.drawable.ic_add),
                        null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(AssistChipDefaults.IconSize),
                    )
                },
            )
        }
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun PlaceChipsCanAddPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            PlaceChips(
                PreviewFakes.places,
                selectedId = PreviewFakes.workPlace.id,
                canAdd = true,
                onSelect = {},
                onAdd = {}
            )
        }
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun PlaceChipsFullPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            PlaceChips(
                PreviewFakes.fullPlaces,
                selectedId = PreviewFakes.unnamedPlace.id,
                canAdd = false,
                onSelect = {},
                onAdd = {}
            )
        }
    }
}
