package app.svitlograf.ui.component

import app.svitlograf.model.Place
import app.svitlograf.widget.WidgetData

/** The addresses to switch between and the selected one: its widget and its settings. */
data class PlaceEditorState(
    val places: List<Place>,
    val canAdd: Boolean,
    /** Offers to delete the selected address; false when it is the only one. */
    val showDelete: Boolean,
    /** The selected address's widget as the home screen shows it. */
    val widget: WidgetData,
    /** The selected address's settings. */
    val section: PlaceSectionState,
) {
    /** The selected address. */
    val place: Place
        get() = section.place
}
