package app.svitlograf.sync

import android.content.Context
import app.svitlograf.model.Feed
import app.svitlograf.model.FollowedSchedule
import app.svitlograf.notification.Notifier
import app.svitlograf.schedule.ScheduleCalculator.KYIV
import app.svitlograf.schedule.ScheduleChangeDetector
import app.svitlograf.storage.PreferenceStorage
import java.time.LocalDateTime

/** Notifies about new or changed schedules and emergency mode after a fresh feed arrives. */
class ChangeAnnouncer(private val ctx: Context, private val feed: Feed) {
    fun announce() {
        FollowedSchedule.from(places).forEach(::announceChanges)
        announceEmergencies()
    }

    private val prefs = PreferenceStorage(ctx)
    private val places = prefs.places
    private val today = LocalDateTime.now(KYIV).toLocalDate()

    private fun announceChanges(schedule: FollowedSchedule) {
        val region = feed.region(schedule.region) ?: return
        val seen = prefs.seen(schedule.region, schedule.group)
        val wantsChanges = schedule.places.any { it.notifyChanges }

        if (seen != null && wantsChanges) {
            val changes = ScheduleChangeDetector.changes(seen, region, schedule.group, today)

            if (changes.isNotEmpty()) {
                Notifier.scheduleChanged(
                    ctx,
                    schedule,
                    region,
                    changes,
                    manyPlaces = places.size > 1,
                )
            }
        }

        val published = region.signaturesFrom(schedule.group, today)
        prefs.setSeen(
            schedule.region,
            schedule.group,
            seen.orEmpty().filterKeys { it >= today } + published,
        )
    }

    private fun announceEmergencies() {
        val regionIds = places
            .filter { it.configured && it.notifyChanges }
            .mapNotNull { it.region }
            .distinct()

        for (regionId in regionIds) {
            val region = feed.region(regionId) ?: continue

            if (region.emergency != prefs.emergencySeen(regionId)) {
                Notifier.emergency(ctx, region, region.emergency)
            }
            prefs.setEmergencySeen(regionId, region.emergency)
        }
    }
}
