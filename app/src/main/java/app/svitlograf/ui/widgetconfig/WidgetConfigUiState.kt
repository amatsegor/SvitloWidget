package app.svitlograf.ui.widgetconfig

import app.svitlograf.model.Place
import app.svitlograf.model.Power
import app.svitlograf.model.Region

data class WidgetConfigItem(val place: Place, val region: Region?, val power: Power)

data class WidgetConfigUiState(
    val items: List<WidgetConfigItem> = emptyList(),
    /** The place this widget is bound to, if any. */
    val current: Int? = null,
    val canAdd: Boolean = true,
)

data class WidgetConfigResult(val placeId: Int, val openApp: Boolean)
