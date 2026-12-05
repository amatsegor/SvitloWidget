package app.svitlograf.ui.widgetconfig

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.svitlograf.sharedui.resources.Res
import app.svitlograf.sharedui.resources.ic_add
import app.svitlograf.sharedui.resources.widget_config_new
import app.svitlograf.sharedui.resources.widget_config_title
import app.svitlograf.ui.component.WidgetPlaceCard
import app.svitlograf.ui.preview.WidgetConfigFakes
import app.svitlograf.ui.theme.SvitlografTheme
import app.svitlograf.ui.theme.segShape
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun WidgetConfigScreen(
    createViewModel: () -> WidgetConfigViewModel,
    onDone: (WidgetConfigResult) -> Unit,
) {
    val viewModel = viewModel { createViewModel() }
    val state by viewModel.state.collectAsStateWithLifecycle()

    WidgetConfigScreenContent(
        state,
        onChoose = { onDone(viewModel.choose(it)) },
        onNew = { viewModel.newAddress()?.let(onDone) },
    )
}

@Composable
private fun WidgetConfigScreenContent(
    state: WidgetConfigUiState,
    onChoose: (Int) -> Unit,
    onNew: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    Surface(color = colors.background, modifier = Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 16.dp, top = 24.dp, end = 16.dp, bottom = 24.dp),
        ) {
            Text(
                stringResource(Res.string.widget_config_title),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.onSurface,
                modifier = Modifier.padding(horizontal = 4.dp),
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.padding(top = 20.dp)
            ) {
                state.items.forEachIndexed { index, item ->
                    WidgetPlaceCard(
                        item.place,
                        item.region,
                        item.power,
                        selected = item.place.id == state.current,
                        shape = segShape(index, state.items.size),
                        onClick = { onChoose(item.place.id) },
                    )
                }
            }

            FilledTonalButton(
                onNew,
                enabled = state.canAdd,
                modifier = Modifier
                    .padding(top = 16.dp)
                    .fillMaxWidth()
                    .height(56.dp),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_add),
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize)
                )

                Spacer(Modifier.width(ButtonDefaults.IconSpacing))

                Text(stringResource(Res.string.widget_config_new))
            }
        }
    }
}

@Preview(name = "Light", heightDp = 700)
@Preview(name = "Dark", heightDp = 700, uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun WidgetConfigScreenBoundPreview() = SvitlografTheme {
    WidgetConfigScreenContent(WidgetConfigFakes.bound, onChoose = {}, onNew = {})
}
