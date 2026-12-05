package app.svitlograf.sync

import android.content.Context
import app.svitlograf.alarm.AlarmScheduler
import app.svitlograf.model.Place
import app.svitlograf.schedule.ScheduleCalculator.KYIV
import app.svitlograf.storage.FeedStorage
import app.svitlograf.storage.PreferenceStorage
import app.svitlograf.widget.WidgetUpdater
import java.time.LocalDateTime
import kotlinx.coroutines.runBlocking

/** Fetches the feed, announces what changed, and refreshes widgets and alarms. */
object FeedSynchronizer {
    /** Runs on the sync worker's thread; returns once the widgets are updated too. */
    fun sync(ctx: Context): Boolean {
        val result = FeedFetcher.fetch(ctx)
        if (result is FeedFetcher.Result.Updated) ChangeAnnouncer(ctx, result.feed).announce()

        runBlocking { WidgetUpdater.updateAllNow(ctx) }
        AlarmScheduler.reschedule(ctx)

        return result !is FeedFetcher.Result.Failed
    }

    /** After a place changes region/group, treat what is already published for it as seen. */
    fun reseed(ctx: Context, place: Place) {
        val prefs = PreferenceStorage(ctx)
        val region = FeedStorage.load(ctx)?.region(place.region) ?: return
        val group = place.group ?: return
        val today = LocalDateTime.now(KYIV).toLocalDate()

        prefs.setEmergencySeen(region.id, region.emergency)
        // Always, not only on first use: a schedule picked again after a break would otherwise
        // compare against days seen back then and announce today's schedule as new.
        prefs.setSeen(region.id, group, region.signaturesFrom(group, today))
    }
}
