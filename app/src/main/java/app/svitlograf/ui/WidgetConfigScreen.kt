package app.svitlograf.ui

import android.content.res.Configuration
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.svitlograf.Place
import app.svitlograf.Power
import app.svitlograf.R
import app.svitlograf.RegionData

@Composable
fun WidgetConfigScreen(state: ConfigUiState, onChoose: (Int) -> Unit, onNew: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val lang = appLang()
    Surface(Modifier.fillMaxSize(), color = colors.background) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 16.dp, top = 24.dp, end = 16.dp, bottom = 24.dp),
        ) {
            Text(
                stringResource(R.string.widget_config_title),
                Modifier.padding(horizontal = 4.dp),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.onSurface,
            )
            Column(Modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                val n = state.items.size
                state.items.forEachIndexed { i, item ->
                    val current = item.place.id == state.current
                    SegCard(
                        shape = segShape(i, n),
                        color = if (current) colors.secondaryContainer else colors.surfaceContainer,
                        onClick = { onChoose(item.place.id) },
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PowerBadge(item.power, item.place.configured)
                            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                                RowTitle(item.place.label())
                                val group = item.place.group
                                RowSub(
                                    if (item.region != null && group != null) {
                                        "${item.region.name(lang)} · ${stringResource(R.string.group_lower, group)}"
                                    } else stringResource(R.string.place_not_set),
                                )
                            }
                            if (current) {
                                Icon(painterResource(R.drawable.ic_check), null, tint = colors.onSecondaryContainer)
                            }
                        }
                    }
                }
            }
            FilledTonalButton(
                onNew,
                Modifier.padding(top = 16.dp).fillMaxWidth().height(56.dp),
                enabled = state.canAdd,
            ) {
                Icon(painterResource(R.drawable.ic_add), null, Modifier.size(ButtonDefaults.IconSize))
                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                Text(stringResource(R.string.widget_config_new))
            }
        }
    }
}

@Composable
fun WidgetConfigRoute(widgetId: Int, onDone: (ConfigResult) -> Unit) {
    val app = LocalActivity.current!!.application
    val vm = viewModel { WidgetConfigViewModel(app, widgetId) }
    val state by vm.state.collectAsStateWithLifecycle()
    WidgetConfigScreen(state, onChoose = { onDone(vm.choose(it)) }, onNew = { vm.newAddress()?.let(onDone) })
}

private val fakeRegion = RegionData("odeska-oblast", "Одеська область", "Odesa Region", false, emptyMap())
private val fakeState = ConfigUiState(
    items = listOf(
        ConfigItem(Place(1, "Дім", "odeska-oblast", "2.1"), fakeRegion, Power.ON),
        ConfigItem(Place(2, "Робота", "odeska-oblast", "1.1"), fakeRegion, Power.OFF),
        ConfigItem(Place(3, "Мама", null, null), null, Power.UNKNOWN),
    ),
    current = 1,
)

@Preview(showBackground = true, heightDp = 700)
@Composable
private fun ConfigLightPreview() = SvitlografTheme { WidgetConfigScreen(fakeState, {}, {}) }

@Preview(showBackground = true, heightDp = 700, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ConfigDarkPreview() = SvitlografTheme { WidgetConfigScreen(fakeState, {}, {}) }
