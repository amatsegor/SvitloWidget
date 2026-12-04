package app.svitlograf.ui.preview

import app.svitlograf.model.Power
import app.svitlograf.ui.widgetconfig.WidgetConfigItem
import app.svitlograf.ui.widgetconfig.WidgetConfigUiState

/** The widget place picker's preview state: three addresses, the widget bound to the first. */
object WidgetConfigFakes {
    val bound = WidgetConfigUiState(
        items = listOf(
            WidgetConfigItem(PreviewFakes.homePlace, PreviewFakes.region, Power.ON),
            WidgetConfigItem(PreviewFakes.workPlace, PreviewFakes.region, Power.OFF),
            WidgetConfigItem(PreviewFakes.momPlace, region = null, power = Power.UNKNOWN),
        ),
        current = PreviewFakes.homePlace.id,
    )
}
