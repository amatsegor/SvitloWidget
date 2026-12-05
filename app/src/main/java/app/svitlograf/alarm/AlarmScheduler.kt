package app.svitlograf.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import app.svitlograf.AlarmReceiver
import app.svitlograf.model.Feed
import app.svitlograf.model.FollowedSchedule
import app.svitlograf.model.Interval
import app.svitlograf.model.Place
import app.svitlograf.model.PowerSnapshot
import app.svitlograf.notification.Notifier
import app.svitlograf.schedule.ScheduleCalculator
import app.svitlograf.storage.FeedStorage
import app.svitlograf.storage.PreferenceStorage
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit
import kotlinx.datetime.toJavaLocalDateTime
import kotlinx.datetime.toJavaZoneId
import kotlinx.datetime.toKotlinLocalDateTime

/** Exact alarms: a widget tick at each on/off switch, and a reminder before each outage. */
object AlarmScheduler {
    const val ACTION_TICK = "app.svitlograf.TICK"
    const val ACTION_REMIND = "app.svitlograf.REMIND"

    fun canScheduleExact(ctx: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            ctx.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

    fun reschedule(ctx: Context) {
        val prefs = PreferenceStorage(ctx)
        val feed = FeedStorage(ctx).load()
        val now = ScheduleCalculator.now().toJavaLocalDateTime()
        val places = prefs.places

        scheduleWidgetTick(ctx, feed, places, now)
        scheduleReminders(ctx, prefs, feed, places, now)
    }

    fun onRemind(ctx: Context, intent: Intent) {
        val prefs = PreferenceStorage(ctx)
        val scheduleKey = intent.getStringExtra(EXTRA_KEY) ?: return
        val startMs = intent.getLongExtra(EXTRA_START, 0)
        if (prefs.lastReminded(scheduleKey) == startMs) return

        val places = prefs.places
        val upcoming = findOutage(ctx, places, scheduleKey, startMs) ?: return
        val millisLeft =
            ScheduleCalculator.millisBetween(ScheduleCalculator.now(), upcoming.outage.start)
        // Counts the minute in progress; capped at the lead time in case the alarm fired early.
        val minutesLeft = (TimeUnit.MILLISECONDS.toMinutes(millisLeft).coerceAtLeast(0) + 1)
            .coerceAtMost(prefs.minutesBefore.toLong())

        Notifier.reminder(
            ctx,
            upcoming.schedule,
            upcoming.outage,
            minutesLeft,
            manyPlaces = places.size > 1,
        )
        prefs.setLastReminded(scheduleKey, startMs)
    }

    private const val EXTRA_START = "start"
    private const val EXTRA_KEY = "key"
    private const val TICK_REQUEST = 1
    private const val REMIND_REQUEST_BASE = 10_000
    private const val MIDNIGHT_DELAY_S = 5L
    private const val LATE_DELAY_S = 2L

    /** An outage of a followed schedule that a reminder is about. */
    private class UpcomingOutage(val schedule: FollowedSchedule, val outage: Interval)

    /** Widget refresh at the earliest on/off switch of any place, or just after midnight. */
    private fun scheduleWidgetTick(
        ctx: Context,
        feed: Feed?,
        places: List<Place>,
        now: LocalDateTime,
    ) {
        val midnight = now
            .toLocalDate()
            .plusDays(1)
            .atStartOfDay()
            .plusSeconds(MIDNIGHT_DELAY_S)
        val switches = places.mapNotNull { place ->
            PowerSnapshot
                .build(feed?.region(place.region), place.group, now.toKotlinLocalDateTime())
                .nextChange
                ?.toJavaLocalDateTime()
                ?.plusSeconds(1)
        }

        setAlarm(ctx, (switches + midnight).min(), pendingIntent(ctx, TICK_REQUEST, ACTION_TICK))
    }

    /** One reminder alarm per followed schedule, keyed by the smallest place id that follows it. */
    private fun scheduleReminders(
        ctx: Context,
        prefs: PreferenceStorage,
        feed: Feed?,
        places: List<Place>,
        now: LocalDateTime,
    ) {
        val alarmManager = ctx.getSystemService(AlarmManager::class.java)
        val activeCodes = mutableSetOf<Int>()

        for (schedule in FollowedSchedule.from(places) { it.notifyBefore }) {
            val start = nextOutageStart(feed, schedule, now) ?: continue
            val startMs = epochMillis(start)
            if (prefs.lastReminded(schedule.key) == startMs) continue

            val requestCode = REMIND_REQUEST_BASE + schedule.firstPlaceId
            val remindAt = start.minusMinutes(prefs.minutesBefore.toLong())
            val fireAt = if (remindAt.isBefore(now)) now.plusSeconds(LATE_DELAY_S) else remindAt

            setAlarm(
                ctx,
                fireAt,
                pendingIntent(ctx, requestCode, ACTION_REMIND, schedule.key, startMs),
            )
            activeCodes += requestCode
        }

        (prefs.reminderCodes - activeCodes).forEach {
            alarmManager.cancel(pendingIntent(ctx, it, ACTION_REMIND))
        }
        prefs.reminderCodes = activeCodes
    }

    /** The next outage start to remind about; none while the region is in emergency mode. */
    private fun nextOutageStart(
        feed: Feed?,
        schedule: FollowedSchedule,
        now: LocalDateTime,
    ): LocalDateTime? {
        val region = feed?.region(schedule.region)?.takeIf { !it.emergency } ?: return null

        return ScheduleCalculator
            .intervals(region.days(schedule.group))
            .firstOrNull { it.start.toJavaLocalDateTime().isAfter(now) }
            ?.start
            ?.toJavaLocalDateTime()
    }

    /** The reminded outage, if it is still in the current schedule. */
    private fun findOutage(
        ctx: Context,
        places: List<Place>,
        scheduleKey: String,
        startMs: Long,
    ): UpcomingOutage? {
        val schedule = FollowedSchedule
            .from(places) { it.notifyBefore }
            .firstOrNull { it.key == scheduleKey }
            ?: return null
        val region = FeedStorage(ctx).load()?.region(schedule.region) ?: return null
        val outage = ScheduleCalculator
            .intervals(region.days(schedule.group))
            .firstOrNull { ScheduleCalculator.epochMillis(it.start) == startMs }

        return outage?.let { UpcomingOutage(schedule, it) }
    }

    private fun setAlarm(ctx: Context, time: LocalDateTime, operation: PendingIntent) {
        val alarmManager = ctx.getSystemService(AlarmManager::class.java)
        val timeMs = epochMillis(time)

        if (canScheduleExact(ctx)) {
            try {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeMs, operation)
                return
            } catch (_: SecurityException) {
                // Exact alarm permission revoked meanwhile: fall back to an inexact alarm.
            }
        }

        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeMs, operation)
    }

    private fun epochMillis(kyivTime: LocalDateTime): Long =
        kyivTime.atZone(ScheduleCalculator.KYIV.toJavaZoneId()).toInstant().toEpochMilli()

    private fun pendingIntent(
        ctx: Context,
        requestCode: Int,
        action: String,
        scheduleKey: String? = null,
        startMs: Long = 0,
    ) =
        PendingIntent.getBroadcast(
            ctx,
            requestCode,
            Intent(ctx, AlarmReceiver::class.java)
                .setAction(action)
                .putExtra(EXTRA_KEY, scheduleKey)
                .putExtra(EXTRA_START, startMs),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
}
