package app.svitlograf.ui

import android.app.Application
import android.appwidget.AppWidgetManager
import androidx.lifecycle.ViewModel
import app.svitlograf.Place
import app.svitlograf.Power
import app.svitlograf.Prefs
import app.svitlograf.RegionData
import app.svitlograf.Snapshot
import app.svitlograf.Store
import app.svitlograf.Widget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ConfigItem(val place: Place, val region: RegionData?, val power: Power)

data class ConfigUiState(
    val items: List<ConfigItem> = emptyList(),
    /** The place this widget is bound to, if any. */
    val current: Int? = null,
    val canAdd: Boolean = true,
)

data class ConfigResult(val placeId: Int, val openApp: Boolean)

class WidgetConfigViewModel(private val app: Application, private val widgetId: Int) : ViewModel() {
    private val prefs = Prefs(app)
    private val _state = MutableStateFlow(ConfigUiState())
    val state: StateFlow<ConfigUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val feed = Store.load(app)
        val now = UiClock.now()
        val places = prefs.places
        _state.value = ConfigUiState(
            items = places.map { p ->
                val region = feed?.region(p.region)
                ConfigItem(p, region, Snapshot.build(region, p.group, now).power)
            },
            current = if (prefs.isBound(widgetId)) prefs.placeForWidget(widgetId)?.id else null,
            canAdd = places.size < Place.MAX,
        )
    }

    fun choose(placeId: Int): ConfigResult {
        val p = prefs.place(placeId) ?: prefs.places.first()
        return bind(p, openApp = !p.configured)
    }

    fun newAddress(): ConfigResult? {
        if (prefs.places.size >= Place.MAX) return null
        // A fresh install has one empty address: use it instead of adding a second.
        val p = prefs.places.singleOrNull()?.takeIf { !it.configured } ?: prefs.addPlace()
        return bind(p, openApp = true)
    }

    private fun bind(p: Place, openApp: Boolean): ConfigResult {
        prefs.bindWidget(widgetId, p.id)
        Widget.update(app, AppWidgetManager.getInstance(app), widgetId)
        if (openApp) prefs.selectedPlace = p.id
        return ConfigResult(p.id, openApp)
    }
}
