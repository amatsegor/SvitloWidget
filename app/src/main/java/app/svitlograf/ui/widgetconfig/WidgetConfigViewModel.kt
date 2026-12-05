package app.svitlograf.ui.widgetconfig

import android.app.Application
import androidx.lifecycle.ViewModel
import app.svitlograf.model.Feed
import app.svitlograf.model.Place
import app.svitlograf.model.PowerSnapshot
import app.svitlograf.storage.FeedStorage
import app.svitlograf.storage.PreferenceStorage
import app.svitlograf.ui.UiClock
import app.svitlograf.widget.WidgetUpdater
import java.time.LocalDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class WidgetConfigViewModel(private val app: Application, private val widgetId: Int) : ViewModel() {
    val state: StateFlow<WidgetConfigUiState> by lazy { mutableState.asStateFlow() }

    fun refresh() {
        mutableState.value = loadState()
    }

    fun choose(placeId: Int): WidgetConfigResult {
        val place = prefs.place(placeId) ?: prefs.places.first()
        return bind(place, openApp = !place.configured)
    }

    fun newAddress(): WidgetConfigResult? {
        if (prefs.places.size >= Place.MAX) return null

        // A fresh install has one empty address: use it instead of adding a second.
        val place = prefs.places.singleOrNull()?.takeIf { !it.configured } ?: prefs.addPlace()
        return bind(place, openApp = true)
    }

    private val prefs = PreferenceStorage(app)
    private val mutableState by lazy { MutableStateFlow(loadState()) }

    private fun loadState(): WidgetConfigUiState {
        val feed = FeedStorage.load(app)
        val now = UiClock.now()
        val places = prefs.places

        return WidgetConfigUiState(
            items = places.map { itemFor(it, feed, now) },
            current = if (prefs.isBound(widgetId)) prefs.placeForWidget(widgetId)?.id else null,
            canAdd = places.size < Place.MAX,
        )
    }

    private fun itemFor(place: Place, feed: Feed?, now: LocalDateTime): WidgetConfigItem {
        val region = feed?.region(place.region)
        return WidgetConfigItem(place, region, PowerSnapshot.build(region, place.group, now).power)
    }

    private fun bind(place: Place, openApp: Boolean): WidgetConfigResult {
        prefs.bindWidget(widgetId, place.id)
        // On WidgetUpdater's own scope: the screen closes right away, which would cancel ours.
        WidgetUpdater.update(app, widgetId)
        if (openApp) prefs.selectedPlace = place.id

        return WidgetConfigResult(place.id, openApp)
    }
}
