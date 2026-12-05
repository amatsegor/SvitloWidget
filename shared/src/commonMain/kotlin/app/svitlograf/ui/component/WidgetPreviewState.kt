package app.svitlograf.ui.component

import app.svitlograf.localization.AppLanguage
import app.svitlograf.model.ChannelState
import app.svitlograf.model.Place
import app.svitlograf.model.Region
import app.svitlograf.ui.UiClock
import kotlinx.datetime.LocalDateTime

/**
 * What the selected address's widget preview shows; the platform renders it. Not a data class: a
 * new instance per refresh rebuilds the preview.
 */
class WidgetPreviewState(
    val place: Place?,
    val region: Region?,
    /** With several addresses the widget names the one it shows. */
    val manyPlaces: Boolean,
    /** When the feed was last fetched, epoch ms; 0 if never. */
    val fetchedAt: Long,
    val language: AppLanguage,
    /** The address's SvitloBot channel state, shown next to the status; null: no channel. */
    val channel: ChannelState?,
    val now: LocalDateTime = UiClock.now(),
)
