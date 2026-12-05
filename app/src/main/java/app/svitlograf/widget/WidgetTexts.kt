package app.svitlograf.widget

import android.content.Context
import app.svitlograf.R
import app.svitlograf.model.DaySlots
import app.svitlograf.model.Power
import app.svitlograf.model.PowerSnapshot
import app.svitlograf.schedule.ScheduleCalculator.KYIV
import app.svitlograf.schedule.ScheduleFormatter
import java.time.Instant
import java.time.LocalDateTime

/** The widget's words: header, next-switch lines and interval texts, in the app's language. */
class WidgetTexts(
    private val ctx: Context,
    private val data: WidgetData,
    private val snapshot: PowerSnapshot,
) {
    companion object {
        private const val STALE_AFTER_MS = 60 * 60_000L
    }

    /** "Today: 03:30–10:30", then the same for tomorrow once its schedule is known. */
    val intervalLines: List<String> = buildList {
        snapshot.today?.let { add(ctx.getString(R.string.intervals_today, describe(it))) }
        snapshot.tomorrow?.let { add(ctx.getString(R.string.intervals_tomorrow, describe(it))) }
    }

    /** The emergency banner, or null when there's no emergency (or nothing to show it for). */
    val emergencyBanner: String? = if (snapshot.emergency && data.configured) {
        ctx.getString(R.string.emergency_banner)
    } else {
        null
    }

    /**
     * Header: with several addresses the widget says which one it shows; then when the data was
     * fetched, except in the picker's demo.
     */
    fun subtitle(): String {
        val title = title()
        if (data.fetchedAt == 0L || data.demo) return title

        val fetched = LocalDateTime.ofInstant(Instant.ofEpochMilli(data.fetchedAt), KYIV)
        val format = if (stale) R.string.updated_stale_fmt else R.string.updated_fmt
        return ctx.getString(format, title, ScheduleFormatter.time(fetched, fetched.toLocalDate()))
    }

    /** What to say when no switch time is known. */
    fun idleText(): String {
        val fresh = data.region != null && !stale
        val text = when {
            !data.configured -> R.string.setup_hint
            snapshot.power == Power.UNKNOWN && fresh -> R.string.not_published
            snapshot.power == Power.UNKNOWN -> R.string.tap_refresh
            snapshot.tomorrow == null && snapshot.power == Power.ON -> R.string.no_more_today
            snapshot.tomorrow == null -> R.string.until_eod
            else -> R.string.no_change
        }

        return ctx.getString(text)
    }

    /** The countdown pill's label: "Back at 14:30 · in ", or "until 14:30 · " when [short]. */
    fun countdownLabel(next: LocalDateTime, short: Boolean): String {
        val tomorrow = isTomorrow(next)
        val label = when {
            short -> if (tomorrow) R.string.next_until_tomorrow else R.string.next_until
            snapshot.power == Power.ON ->
                if (tomorrow) R.string.next_off_tomorrow else R.string.next_off
            else -> if (tomorrow) R.string.next_on_tomorrow else R.string.next_on
        }

        return ctx.getString(label, clockTime(next))
    }

    /** The next switch as a plain line under the status, for widgets without the pill. */
    fun nextChangeLine(next: LocalDateTime): String {
        val tomorrow = isTomorrow(next)
        val line = when {
            snapshot.power == Power.ON ->
                if (tomorrow) R.string.next_off_at_tomorrow else R.string.next_off_at
            else -> if (tomorrow) R.string.next_on_at_tomorrow else R.string.next_on_at
        }

        return ctx.getString(line, clockTime(next))
    }

    private val stale = System.currentTimeMillis() - data.fetchedAt > STALE_AFTER_MS

    private fun title(): String {
        val place = data.place
        val group = place?.group

        return when {
            place != null && data.manyPlaces && group != null ->
                ctx.getString(R.string.place_group_fmt, place.displayName(ctx), group)
            place != null && data.manyPlaces -> place.displayName(ctx)
            group != null -> ctx.getString(R.string.group_fmt, group)
            else -> ctx.getString(R.string.app_name)
        }
    }

    /**
     * The day's outages, or "no outages". Not [ScheduleFormatter.describe]: that one localizes
     * through the system language service, and [ctx] already has the widget's language.
     */
    private fun describe(day: DaySlots): String =
        ScheduleFormatter.formatDay(day) ?: ctx.getString(R.string.no_outages)

    /** "24:00" for a switch at the end of today. */
    private fun clockTime(next: LocalDateTime) =
        ScheduleFormatter.time(next, data.now.toLocalDate())

    /** A switch at midnight still belongs to today ("at 24:00"); later ones say "tomorrow". */
    private fun isTomorrow(next: LocalDateTime): Boolean {
        val otherDay = next.toLocalDate() != data.now.toLocalDate()
        val midnight = next.hour == 0 && next.minute == 0

        return otherDay && !midnight
    }
}
