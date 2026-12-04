package app.svitlograf.widget

import android.os.SystemClock
import app.svitlograf.localization.AppLanguage
import app.svitlograf.model.Place
import app.svitlograf.model.Region
import app.svitlograf.schedule.ScheduleCalculator.KYIV
import app.svitlograf.storage.PreferenceStorage
import java.time.LocalDateTime

/**
 * What one widget render shows, apart from its size: the address, its region's schedule, the
 * language and the clocks.
 */
class WidgetData(
    val place: Place?,
    /** The region of [place] from the saved feed; null before the first fetch. */
    val region: Region?,
    /** With several addresses the header names the one shown. */
    val manyPlaces: Boolean,
    /** When the feed was last fetched, epoch ms; 0 if never. */
    val fetchedAt: Long,
    /**
     * The language picked in the app. Background code can't rely on the per-app language being
     * applied to its context, so the widget is built in this one; [AppLanguage.SYSTEM] keeps the
     * context's own.
     */
    val language: AppLanguage,
    val now: LocalDateTime = LocalDateTime.now(KYIV),
    /** [SystemClock.elapsedRealtime] at [now]; the countdown chronometer runs on it. */
    val elapsedNow: Long = SystemClock.elapsedRealtime(),
) {
    companion object {
        fun from(
            prefs: PreferenceStorage,
            place: Place?,
            region: Region?,
            language: AppLanguage,
            now: LocalDateTime = LocalDateTime.now(KYIV),
        ) = WidgetData(
            place,
            region,
            manyPlaces = prefs.places.size > 1,
            fetchedAt = prefs.fetchedAt,
            language = language,
            now = now,
        )
    }

    /** A schedule can be shown: the region is known and the address has a group. */
    val configured: Boolean
        get() = region != null && place?.group != null
}
