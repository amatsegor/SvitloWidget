package app.svitlograf.ui.preview

import app.svitlograf.localization.AppLanguage
import app.svitlograf.model.Place
import app.svitlograf.ui.component.WidgetPreviewState
import app.svitlograf.ui.main.MainActions
import app.svitlograf.ui.main.MainUiState
import app.svitlograf.ui.system.AppPermission

/**
 * The main screen's preview states, all on the Odesa schedule of [PreviewFakes], and its no-op
 * actions.
 */
object MainScreenFakes {
    val actions = object : MainActions {}

    /** One unnamed address with a fresh schedule. */
    val singlePlace = MainUiState(
        places = listOf(PreviewFakes.unnamedPlace),
        place = PreviewFakes.unnamedPlace,
        regions = listOf(PreviewFakes.region),
        region = PreviewFakes.region,
        hasFeed = true,
        reminderChoices = PreviewFakes.reminderChoices,
        reminderMinutes = PreviewFakes.REMINDER_MINUTES,
        languages = PreviewFakes.languages,
        appVersion = PreviewFakes.APP_VERSION,
        fetchedAt = PreviewFakes.fetchedAt,
        widget = widget(PreviewFakes.unnamedPlace, manyPlaces = false),
    )

    /** A second address added and selected. */
    val manyPlaces = singlePlace.copy(
        places = singlePlace.places + PreviewFakes.workPlace,
        place = PreviewFakes.workPlace,
        widget = widget(PreviewFakes.workPlace, manyPlaces = true),
    )

    /** An update to install and every permission still missing. */
    val updateAndPermissions = singlePlace.copy(
        update = PreviewFakes.release,
        missingPermissions = AppPermission.entries,
        updatesEnabled = true,
    )

    /** The widget preview of [place], fetched at [PreviewFakes.now], in the preview's language. */
    private fun widget(place: Place, manyPlaces: Boolean) = WidgetPreviewState(
        place = place,
        region = PreviewFakes.region,
        manyPlaces = manyPlaces,
        fetchedAt = PreviewFakes.fetchedAtMillis,
        language = AppLanguage.SYSTEM,
        channel = null,
        now = PreviewFakes.now,
    )
}
