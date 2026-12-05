package app.svitlograf.sync

import android.content.Context
import app.svitlograf.alarm.AlarmScheduler
import app.svitlograf.storage.FeedStorage
import app.svitlograf.storage.PreferenceStorage
import app.svitlograf.widget.WidgetUpdater
import kotlinx.coroutines.runBlocking

/** Fetches the feed, announces what changed, and refreshes widgets and alarms. */
object FeedSynchronizer {
    /** Runs on the sync worker's thread; returns once the widgets are updated too. */
    fun sync(ctx: Context): Boolean {
        val fetcher = HttpFeedFetcher(PreferenceStorage(ctx), FeedStorage(ctx))
        val result = runBlocking { fetcher.fetch() }

        if (result is FeedFetcher.Result.Updated) ChangeAnnouncer(ctx, result.feed).announce()

        runBlocking { WidgetUpdater.updateAllNow(ctx) }
        AlarmScheduler.reschedule(ctx)

        return result !is FeedFetcher.Result.Failed
    }
}
