package app.svitlograf.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.svitlograf.model.Place
import app.svitlograf.sharedui.resources.Res
import app.svitlograf.sharedui.resources.place_name
import app.svitlograf.sharedui.resources.place_name_hint
import app.svitlograf.ui.preview.PreviewFakes
import app.svitlograf.ui.theme.SvitlografTheme
import org.jetbrains.compose.resources.stringResource

/**
 * Edits the [place]'s name and saves it on Done or when the field loses focus.
 * Takes focus once when [focusRequested] (a place was just added), then calls [onFocusHandled].
 */
@Composable
fun PlaceNameField(
    place: Place,
    focusRequested: Boolean,
    onFocusHandled: () -> Unit,
    onRename: (placeId: Int, name: String) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    var text by rememberSaveable(place.id) { mutableStateOf(place.name) }
    var focused by remember { mutableStateOf(false) }

    LaunchedEffect(place.id, place.name) { if (!focused) text = place.name }
    LaunchedEffect(place.id) {
        if (focusRequested) {
            focusRequester.requestFocus()
            onFocusHandled()
        }
    }

    OutlinedTextField(
        value = text,
        onValueChange = { text = it.take(Place.MAX_NAME_LENGTH) },
        label = { Text(stringResource(Res.string.place_name)) },
        placeholder = { Text(stringResource(Res.string.place_name_hint)) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(onDone = {
            onRename(place.id, text)
            focusManager.clearFocus()
        }),
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .onFocusChanged { focusState ->
                if (focused && !focusState.isFocused) onRename(place.id, text)
                focused = focusState.isFocused
            },
    )
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun PlaceNameFieldNamedPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            PlaceNameField(
                PreviewFakes.workPlace,
                focusRequested = false,
                onFocusHandled = {}
            ) { _, _ -> }
        }
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun PlaceNameFieldEmptyPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            PlaceNameField(
                PreviewFakes.unnamedPlace,
                focusRequested = false,
                onFocusHandled = {}
            ) { _, _ -> }
        }
    }
}
